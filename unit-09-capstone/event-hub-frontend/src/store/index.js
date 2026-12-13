/**
 * Redux store = auth slice + events slice. Also connects axios to the store (token + auto logout on 401).
 * Author: sandeeprsuthar
 */
import { configureStore } from "@reduxjs/toolkit";
import auth, { logout } from "./authSlice.js";
import events from "./eventsSlice.js";
import { connectStore } from "../api/client.js";

export const store = configureStore({ reducer: { auth, events } });
connectStore(store, logout);
