/**
 * P06 (extra) - Redux Toolkit (RTK), the officially recommended way to write Redux today: a bookstore cart.
 *   configureStore   = createStore + combineReducers + thunk + DevTools, in one call
 *   createSlice      = action types + action creators + reducer generated together;
 *                      you may "mutate" state inside reducers because RTK uses Immer to make a safe copy
 *   createAsyncThunk = generates pending / fulfilled / rejected actions for an async request (no manual FETCH_* types)
 * Compare the size of this file with P05 to see how much code RTK removes.
 * Author: sandeeprsuthar
 */
import { configureStore, createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import { Provider, useDispatch, useSelector } from "react-redux";
import { useEffect } from "react";

const BOOKS = [
  { id: "b1", title: "Head First Java", price: 750 },
  { id: "b2", title: "Spring Boot in Action", price: 890 },
  { id: "b3", title: "Learning React", price: 799 }
];

const fetchCourses = createAsyncThunk("courses/fetch", async () => {
  const res = await fetch("/api/courses.json");
  return res.json();
});

const cartSlice = createSlice({
  name: "cart",
  initialState: { items: [], courses: [], status: "idle" },
  reducers: {
    added(state, action) {                                   // looks like mutation, Immer makes it immutable
      const item = state.items.find(i => i.id === action.payload.id);
      if (item) item.qty += 1; else state.items.push({ ...action.payload, qty: 1 });
    },
    removed(state, action) {
      state.items = state.items.filter(i => i.id !== action.payload);
    },
    cleared(state) { state.items = []; }
  },
  extraReducers: builder => {
    builder
      .addCase(fetchCourses.pending, state => { state.status = "loading"; })
      .addCase(fetchCourses.fulfilled, (state, action) => { state.status = "done"; state.courses = action.payload; })
      .addCase(fetchCourses.rejected, state => { state.status = "error"; });
  }
});

const { added, removed, cleared } = cartSlice.actions;
const store = configureStore({ reducer: { cart: cartSlice.reducer } });
store.subscribe(() => {
  const { items, status } = store.getState().cart;
  console.log(`P06 cart=${items.map(i => i.id + "x" + i.qty).join(",") || "empty"} courses=${status}`);
});

function Shop() {
  const dispatch = useDispatch();
  const { items, courses, status } = useSelector(s => s.cart);
  useEffect(() => { console.log("P06 generated action:", JSON.stringify(added({ id: "b1" })), "| type string:", added.type); }, []);
  useEffect(() => { if (status === "idle") dispatch(fetchCourses()); }, [status, dispatch]);
  const total = items.reduce((s, i) => s + i.price * i.qty, 0);
  return (
    <div className="row" style={{ alignItems: "flex-start" }}>
      <div className="card">
        <h3 style={{ marginTop: 0 }}>Books</h3>
        {BOOKS.map(b => <p key={b.id}>{b.title} - Rs. {b.price} <button id={"add-" + b.id} onClick={() => dispatch(added(b))}>Add</button></p>)}
        <h3>Free courses with any book ({status})</h3>
        <ul>{courses.map(c => <li key={c.id}>{c.title}</li>)}</ul>
      </div>
      <div className="card" id="cart" style={{ minWidth: 280 }}>
        <h3 style={{ marginTop: 0 }}>Cart</h3>
        {items.length === 0 && <p className="muted">Empty</p>}
        {items.map(i => <p key={i.id}>{i.title} x {i.qty} = Rs. {i.price * i.qty} <button id={"rm-" + i.id} onClick={() => dispatch(removed(i.id))}>✕</button></p>)}
        <p><strong id="total">Total: Rs. {total}</strong></p>
        <button id="clear" className="danger" onClick={() => dispatch(cleared())}>Clear</button>
      </div>
    </div>
  );
}

export default function P06_ToolkitCart() {
  return (
    <Provider store={store}>
      <h1>P06 - Redux Toolkit: bookstore cart</h1>
      <Shop />
    </Provider>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p06
Screenshot(s): screenshots/P06_ToolkitCart.png
User actions performed: clicked #add-b1; clicked #add-b2; clicked #add-b1; clicked #add-b3; clicked #rm-b3
--------------------------------------------------------------------------------
Screen text after the actions:
  P06 - Redux Toolkit: bookstore cart
  Books
  Head First Java - Rs. 750 Add
  Spring Boot in Action - Rs. 890 Add
  Learning React - Rs. 799 Add
  Free courses with any book (done)
  React.js
  Spring Boot
  Hibernate ORM
  Cart
  Head First Java x 2 = Rs. 1500 ✕
  Spring Boot in Action x 1 = Rs. 890 ✕
  Total: Rs. 2390
  Clear

Browser console:
  P06 generated action: {"type":"cart/added","payload":{"id":"b1"}} | type string: cart/added
  P06 cart=empty courses=loading
  P06 cart=empty courses=done
  P06 cart=b1x1 courses=done
  P06 cart=b1x1,b2x1 courses=done
  P06 cart=b1x2,b2x1 courses=done
  P06 cart=b1x2,b2x1,b3x1 courses=done
  P06 cart=b1x2,b2x1 courses=done
*/
