/**
 * P07 - Real-world Redux app: "DDU Store" with products, cart, login and checkout.
 * Puts everything from the unit together:
 *   4 slices (products, cart, auth, orders) with Redux Toolkit
 *   createAsyncThunk for loading products and for a checkout that can fail (stock check on a fake server)
 *   a custom middleware that saves the cart to localStorage (state survives a page refresh)
 *   memoised selector with createSelector (cart total, item count)
 *   thunk that reads other slices with getState (must be logged in, cart must not be empty)
 * Author: sandeeprsuthar
 */
import { configureStore, createAsyncThunk, createSelector, createSlice } from "@reduxjs/toolkit";
import { Provider, useDispatch, useSelector } from "react-redux";
import { useEffect } from "react";

const CART_KEY = "p07-cart";
const loadCart = () => { try { return JSON.parse(localStorage.getItem(CART_KEY)) || {}; } catch { return {}; } };

// ----- async thunks
export const loadProducts = createAsyncThunk("products/load", async () => (await fetch("/api/products.json")).json());

export const checkout = createAsyncThunk("orders/checkout", async (_, { getState, rejectWithValue }) => {
  const { auth, cart, products } = getState();
  if (!auth.user) return rejectWithValue("Please login before checkout");
  const lines = Object.entries(cart).map(([id, qty]) => ({ product: products.list.find(p => p.id === Number(id)), qty }));
  if (!lines.length) return rejectWithValue("Cart is empty");
  await new Promise(r => setTimeout(r, 300));                    // fake server call
  const short = lines.find(l => l.qty > l.product.stock);
  if (short) return rejectWithValue(`Only ${short.product.stock} "${short.product.name}" left in stock`);
  return { id: "ORD-" + (1000 + getState().orders.list.length + 1), user: auth.user, amount: lines.reduce((s, l) => s + l.qty * l.product.price, 0), items: lines.length, qtyById: cart };
});

// ----- slices
const products = createSlice({
  name: "products", initialState: { list: [], status: "idle" }, reducers: {},
  extraReducers: b => b
    .addCase(loadProducts.pending, s => { s.status = "loading"; })
    .addCase(loadProducts.fulfilled, (s, a) => { s.status = "ready"; s.list = a.payload; })
    .addCase(checkout.fulfilled, (s, a) => {                    // reduce stock after a successful order
      Object.entries(a.payload.qtyById).forEach(([id, qty]) => { s.list.find(p => p.id === Number(id)).stock -= qty; });
    })
});

const cart = createSlice({
  name: "cart", initialState: loadCart(),
  reducers: {
    add(state, a) { state[a.payload] = (state[a.payload] || 0) + 1; },
    setQty(state, a) { if (a.payload.qty <= 0) delete state[a.payload.id]; else state[a.payload.id] = a.payload.qty; }
  },
  extraReducers: b => b.addCase(checkout.fulfilled, () => ({}))   // empty the cart after ordering
});

const auth = createSlice({
  name: "auth", initialState: { user: null },
  reducers: { login: (s, a) => { s.user = a.payload; }, logout: s => { s.user = null; } }
});

const orders = createSlice({
  name: "orders", initialState: { list: [], status: "idle", error: null },
  reducers: {},
  extraReducers: b => b
    .addCase(checkout.pending, s => { s.status = "placing"; s.error = null; })
    .addCase(checkout.fulfilled, (s, a) => { s.status = "idle"; s.list.push(a.payload); })
    .addCase(checkout.rejected, (s, a) => { s.status = "idle"; s.error = a.payload; })
});

// ----- middleware: persist cart + log
const persistCart = store => next => action => {
  const result = next(action);
  if (action.type.startsWith("cart/") || action.type === checkout.fulfilled.type) {
    try { localStorage.setItem(CART_KEY, JSON.stringify(store.getState().cart)); } catch { /* ignore */ }
  }
  console.log("P07", action.type, action.type.endsWith("rejected") ? "-> " + action.payload : "");
  return result;
};

const store = configureStore({
  reducer: { products: products.reducer, cart: cart.reducer, auth: auth.reducer, orders: orders.reducer },
  middleware: getDefault => getDefault().concat(persistCart)
});

// ----- memoised selectors
const selectCartLines = createSelector([s => s.cart, s => s.products.list], (c, list) =>
  Object.entries(c).map(([id, qty]) => ({ ...list.find(p => p.id === Number(id)), qty })).filter(l => l.name));
const selectTotals = createSelector([selectCartLines], lines => ({
  count: lines.reduce((s, l) => s + l.qty, 0),
  amount: lines.reduce((s, l) => s + l.qty * l.price, 0)
}));

function Header() {
  const user = useSelector(s => s.auth.user);
  const { count, amount } = useSelector(selectTotals);
  const dispatch = useDispatch();
  return (
    <div className="card row" style={{ justifyContent: "space-between" }}>
      <strong>🛍 DDU Store</strong>
      <span id="header">🛒 {count} item(s) - Rs. {amount.toLocaleString("en-IN")}</span>
      {user ? <span>{user} <button id="logout" onClick={() => dispatch(auth.actions.logout())}>Logout</button></span>
        : <button id="login" className="primary" onClick={() => dispatch(auth.actions.login("Sandeep"))}>Login</button>}
    </div>
  );
}

function ProductList() {
  const { list, status } = useSelector(s => s.products);
  const dispatch = useDispatch();
  useEffect(() => { if (status === "idle") dispatch(loadProducts()); }, [status, dispatch]);
  if (status !== "ready") return <p>Loading products...</p>;
  return (
    <div className="grid">
      {list.slice(0, 6).map(p => (
        <div key={p.id} className="card">
          <strong>{p.name}</strong><br />Rs. {p.price} <span className="muted">({p.stock} in stock)</span><br />
          <button id={"add-" + p.id} disabled={!p.stock} onClick={() => dispatch(cart.actions.add(p.id))}>{p.stock ? "Add" : "Sold out"}</button>
        </div>
      ))}
    </div>
  );
}

function CartPanel() {
  const lines = useSelector(selectCartLines);
  const { amount } = useSelector(selectTotals);
  const { list, status, error } = useSelector(s => s.orders);
  const dispatch = useDispatch();
  return (
    <div className="card" id="cart">
      <h3 style={{ marginTop: 0 }}>Cart</h3>
      {lines.map(l => (
        <p key={l.id}>{l.name} <input id={"qty-" + l.id} type="number" value={l.qty} style={{ width: 60 }} onChange={e => dispatch(cart.actions.setQty({ id: l.id, qty: Number(e.target.value) }))} /> Rs. {l.qty * l.price}</p>
      ))}
      <p><strong>Total Rs. {amount.toLocaleString("en-IN")}</strong></p>
      <button id="checkout" className="primary" disabled={status === "placing"} onClick={() => dispatch(checkout())}>{status === "placing" ? "Placing order..." : "Checkout"}</button>
      {error && <p className="error" id="error">{error}</p>}
      <h4>My orders</h4>
      <ul id="orders">{list.map(o => <li key={o.id}>{o.id} - {o.items} product(s) - Rs. {o.amount.toLocaleString("en-IN")} ({o.user})</li>)}</ul>
    </div>
  );
}

export default function P07_RealWorldShop() {
  return (
    <Provider store={store}>
      <h1>P07 - Real world Redux: DDU Store</h1>
      <Header />
      <div className="row" style={{ alignItems: "flex-start" }}>
        <div style={{ flex: 2 }}><ProductList /></div>
        <div style={{ flex: 1 }}><CartPanel /></div>
      </div>
    </Provider>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p07
Screenshot(s): screenshots/P07_RealWorldShop_stock_error.png, screenshots/P07_RealWorldShop.png
User actions performed: clicked #add-101; clicked #add-102; clicked #add-102; clicked #checkout; clicked #login; typed "9" in #qty-102; clicked #checkout; typed "2" in #qty-102; refreshed the page; clicked #login; clicked #checkout
--------------------------------------------------------------------------------
Screen text after the actions:
  P07 - Real world Redux: DDU Store
  🛍 DDU Store
  🛒 0 item(s) - Rs. 0
  Sandeep Logout
  Wireless Mouse
  Rs. 899 (24 in stock)
  Add
  Mechanical Keyboard
  Rs. 3499 (6 in stock)
  Add
  A4 Notebook (pack of 5)
  Rs. 300 (120 in stock)
  Add
  Java: The Complete Reference
  Rs. 650 (12 in stock)
  Add
  USB-C Cable
  Rs. 349 (0 in stock)
  Sold out
  Learning React
  Rs. 799 (5 in stock)
  Add
  Cart
  Total Rs. 0
  Checkout
  My orders
  ORD-1001 - 2 product(s) - Rs. 7,897 (Sandeep)

Browser console:
  P07 products/load/pending 
  P07 products/load/fulfilled 
  P07 cart/add 
  P07 cart/add 
  P07 cart/add 
  P07 orders/checkout/pending 
  P07 orders/checkout/rejected -> Please login before checkout
  P07 auth/login 
  P07 cart/setQty 
  P07 orders/checkout/pending 
  P07 orders/checkout/rejected -> Only 8 "Mechanical Keyboard" left in stock
  P07 cart/setQty 
  P07 products/load/pending 
  P07 products/load/fulfilled 
  P07 auth/login 
  P07 orders/checkout/pending 
  P07 orders/checkout/fulfilled 
*/
