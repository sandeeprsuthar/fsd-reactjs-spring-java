/**
 * P02 - Middleware: what happens between dispatch() and the reducer (an order-tracking example, runs in Node).
 * A middleware has the shape  store => next => action => { ... next(action) ... }
 * Built here by hand, so you can see that redux-thunk is only a few lines:
 *   logger     prints the action and the state before/after (like redux-logger)
 *   analytics  counts actions by type
 *   crashGuard catches reducer errors so the app keeps running
 *   thunk      if the action is a FUNCTION, call it with (dispatch, getState) - enables async action creators
 * Then the real "redux-thunk" package is used in the same way.
 *
 * Run: node scripts/P02_middleware_from_scratch.mjs   (or npm run p02)
 * Author: sandeeprsuthar
 */
import { legacy_createStore as createStore, applyMiddleware } from "redux";
import { thunk as realThunk } from "redux-thunk";

const logger = store => next => action => {
  if (typeof action === "function") return next(action);
  console.log(`  [logger] prev status=${store.getState().status} | action ${action.type}`);
  const result = next(action);
  console.log(`  [logger] next status=${store.getState().status}`);
  return result;
};

const counts = {};
const analytics = () => next => action => {
  if (typeof action === "object") counts[action.type] = (counts[action.type] || 0) + 1;
  return next(action);
};

const crashGuard = () => next => action => {
  try { return next(action); } catch (e) { console.log(`  [crashGuard] reducer failed for ${action.type}: ${e.message}`); return undefined; }
};

const myThunk = ({ dispatch, getState }) => next => action =>
  typeof action === "function" ? action(dispatch, getState) : next(action);

function orderReducer(state = { status: "idle", order: null, error: null }, action) {
  switch (action.type) {
    case "order/placing": return { ...state, status: "placing", error: null };
    case "order/placed": return { status: "placed", order: action.payload, error: null };
    case "order/failed": return { ...state, status: "failed", error: action.payload };
    case "order/explode": throw new Error("bad data in reducer");
    default: return state;
  }
}

// fake API: card ending 0000 is declined
const api = { placeOrder: (item, card) => new Promise((ok, fail) => setTimeout(() => (card.endsWith("0000") ? fail(new Error("Card declined")) : ok({ id: 9001, item })), 50)) };

// async action creator: returns a function instead of an object
const placeOrder = (item, card) => async (dispatch, getState) => {
  dispatch({ type: "order/placing" });
  try {
    const order = await api.placeOrder(item, card);
    dispatch({ type: "order/placed", payload: order });
    return "ok";
  } catch (e) {
    dispatch({ type: "order/failed", payload: e.message });
    return "failed (state status = " + getState().status + ")";
  }
};

console.log("1) Hand-written middleware chain: crashGuard -> myThunk -> analytics -> logger");
const store = createStore(orderReducer, applyMiddleware(crashGuard, myThunk, analytics, logger));
console.log("placeOrder(Laptop) ->", await store.dispatch(placeOrder("Laptop", "4111-1111")));
console.log("placeOrder(Phone, bad card) ->", await store.dispatch(placeOrder("Phone", "5555-0000")));
store.dispatch({ type: "order/explode" });
console.log("state after crash is still:", JSON.stringify(store.getState()));
console.log("analytics counts:", JSON.stringify(counts));

console.log("\n2) Same async action creator with the real redux-thunk package");
const store2 = createStore(orderReducer, applyMiddleware(realThunk));
store2.subscribe(() => console.log("  status ->", store2.getState().status));
await store2.dispatch(placeOrder("Headphones", "4111-2222"));
console.log("order:", JSON.stringify(store2.getState().order));

console.log("\n3) Without thunk middleware a function action is rejected:");
try {
  createStore(orderReducer).dispatch(placeOrder("Book", "1"));
} catch (e) {
  console.log("  Error:", e.message.split(".")[0]);
}

/*
=================================== OUTPUT ===================================
Command: node scripts/P02_middleware_from_scratch.mjs
--------------------------------------------------------------------------------
1) Hand-written middleware chain: crashGuard -> myThunk -> analytics -> logger
  [logger] prev status=idle | action order/placing
  [logger] next status=placing
  [logger] prev status=placing | action order/placed
  [logger] next status=placed
placeOrder(Laptop) -> ok
  [logger] prev status=placed | action order/placing
  [logger] next status=placing
  [logger] prev status=placing | action order/failed
  [logger] next status=failed
placeOrder(Phone, bad card) -> failed (state status = failed)
  [logger] prev status=failed | action order/explode
  [crashGuard] reducer failed for order/explode: bad data in reducer
state after crash is still: {"status":"failed","order":{"id":9001,"item":"Laptop"},"error":"Card declined"}
analytics counts: {"order/placing":2,"order/placed":1,"order/failed":1,"order/explode":1}

2) Same async action creator with the real redux-thunk package
  status -> placing
  status -> placed
order: {"id":9001,"item":"Headphones"}

3) Without thunk middleware a function action is rejected:
  Error: Actions must be plain objects
*/
