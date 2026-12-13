/**
 * Events slice: event list, booking / cancelling seats, admin create/delete, my registrations.
 * Every async call is a createAsyncThunk -> pending / fulfilled / rejected actions.
 * Author: sandeeprsuthar
 */
import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import client, { apiError } from "../api/client.js";

const wrap = fn => async (arg, { rejectWithValue }) => {
  try { return await fn(arg); } catch (e) { return rejectWithValue(apiError(e)); }
};

export const fetchEvents = createAsyncThunk("events/fetch", wrap(async () => (await client.get("/events")).data));
export const bookSeat = createAsyncThunk("events/book", wrap(async id => (await client.post(`/events/${id}/registration`)).data));
export const cancelSeat = createAsyncThunk("events/cancel", wrap(async id => (await client.delete(`/events/${id}/registration`)).data));
export const createEvent = createAsyncThunk("events/create", wrap(async form => (await client.post("/events", form)).data));
export const deleteEvent = createAsyncThunk("events/delete", wrap(async id => { await client.delete(`/events/${id}`); return id; }));
export const fetchMine = createAsyncThunk("events/mine", wrap(async () => (await client.get("/my/registrations")).data));

const replace = (state, { payload }) => {
  state.list = state.list.map(e => (e.id === payload.id ? payload : e));
  state.message = { type: "ok", text: payload.registeredByMe ? `Seat booked for ${payload.title}` : `Registration cancelled for ${payload.title}` };
};

const eventsSlice = createSlice({
  name: "events",
  initialState: { list: [], mine: [], status: "idle", message: null, category: "ALL" },
  reducers: {
    setCategory(state, { payload }) { state.category = payload; },
    clearMessage(state) { state.message = null; }
  },
  extraReducers: b => {
    b.addCase(fetchEvents.pending, s => { s.status = "loading"; })
      .addCase(fetchEvents.fulfilled, (s, { payload }) => { s.status = "ready"; s.list = payload; })
      .addCase(fetchEvents.rejected, (s, { payload }) => { s.status = "error"; s.message = { type: "error", text: payload.message }; })
      .addCase(bookSeat.fulfilled, replace)
      .addCase(cancelSeat.fulfilled, replace)
      .addCase(createEvent.fulfilled, (s, { payload }) => {
        s.list = [...s.list, payload].sort((a, b) => a.startsAt.localeCompare(b.startsAt));
        s.message = { type: "ok", text: `Event "${payload.title}" created` };
      })
      .addCase(deleteEvent.fulfilled, (s, { payload }) => { s.list = s.list.filter(e => e.id !== payload); s.message = { type: "ok", text: "Event deleted" }; })
      .addCase(fetchMine.fulfilled, (s, { payload }) => { s.mine = payload; })
      .addMatcher(a => a.type.startsWith("events/") && a.type.endsWith("/rejected") && a.type !== "events/fetch/rejected",
        (s, { payload }) => { s.message = { type: "error", text: payload?.message || "Request failed" }; });
  }
});

export const { setCategory, clearMessage } = eventsSlice.actions;
export default eventsSlice.reducer;
