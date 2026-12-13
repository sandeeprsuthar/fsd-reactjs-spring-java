/**
 * Auth slice: who is logged in + the JWT. Saved in localStorage so a page refresh keeps the user logged in.
 * Author: sandeeprsuthar
 */
import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import client, { apiError } from "../api/client.js";

const KEY = "eventhub-auth";
const saved = (() => { try { return JSON.parse(localStorage.getItem(KEY)) || {}; } catch { return {}; } })();

export const login = createAsyncThunk("auth/login", async (form, { rejectWithValue }) => {
  try { return (await client.post("/auth/login", form)).data; } catch (e) { return rejectWithValue(apiError(e)); }
});

export const signup = createAsyncThunk("auth/signup", async (form, { rejectWithValue }) => {
  try { return (await client.post("/auth/register", form)).data; } catch (e) { return rejectWithValue(apiError(e)); }
});

const authSlice = createSlice({
  name: "auth",
  initialState: { token: saved.token || null, user: saved.user || null, status: "idle", error: null },
  reducers: {
    logout(state) {
      state.token = null;
      state.user = null;
      try { localStorage.removeItem(KEY); } catch { /* ignore */ }
    },
    clearError(state) { state.error = null; }
  },
  extraReducers: builder => {
    const ok = (state, { payload }) => {
      state.status = "idle";
      state.token = payload.token;
      state.user = { username: payload.username, fullName: payload.fullName, role: payload.role };
      try { localStorage.setItem(KEY, JSON.stringify({ token: state.token, user: state.user })); } catch { /* ignore */ }
    };
    const pending = state => { state.status = "loading"; state.error = null; };
    const failed = (state, { payload }) => { state.status = "idle"; state.error = payload; };
    builder.addCase(login.pending, pending).addCase(login.fulfilled, ok).addCase(login.rejected, failed)
      .addCase(signup.pending, pending).addCase(signup.fulfilled, ok).addCase(signup.rejected, failed);
  }
});

export const { logout, clearError } = authSlice.actions;
export default authSlice.reducer;
