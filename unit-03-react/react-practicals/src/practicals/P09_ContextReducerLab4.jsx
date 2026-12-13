/**
 * P09 (Lab 4) - Context API with a reducer: a food delivery app's global store (user, theme, cart).
 * Problem: "prop drilling" (passing props through components that don't use them).
 * Solution: createContext -> <Provider value> high in the tree -> useContext anywhere below.
 * Combining useReducer + Context gives a small Redux-like global store without any library.
 * Author: sandeeprsuthar
 */
import { createContext, useContext, useReducer } from "react";

const AppContext = createContext(null);

const initial = { user: null, theme: "light", cart: [] };

function appReducer(state, action) {
  switch (action.type) {
    case "LOGIN": return { ...state, user: action.name };
    case "LOGOUT": return { ...state, user: null, cart: [] };
    case "TOGGLE_THEME": return { ...state, theme: state.theme === "light" ? "dark" : "light" };
    case "ADD_ITEM": return { ...state, cart: [...state.cart, action.item] };
    default: return state;
  }
}

function AppProvider({ children }) {
  const [state, dispatch] = useReducer(appReducer, initial);
  return <AppContext.Provider value={{ state, dispatch }}>{children}</AppContext.Provider>;
}

function useApp() {                                             // custom hook: nicer than useContext(AppContext) everywhere
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error("useApp must be used inside <AppProvider>");
  return ctx;
}

// ----- components deep in the tree read and update the store directly (no props passed down)
function Navbar() {
  const { state, dispatch } = useApp();
  return (
    <div className="row card" style={{ justifyContent: "space-between" }}>
      <strong>🍔 QuickBite</strong>
      <span id="nav">{state.user ? `Hi, ${state.user}` : "Guest"} | 🛒 {state.cart.length}</span>
      <span className="row">
        <button id="theme" onClick={() => dispatch({ type: "TOGGLE_THEME" })}>{state.theme === "light" ? "🌙 Dark" : "☀️ Light"}</button>
        {state.user
          ? <button id="logout" onClick={() => dispatch({ type: "LOGOUT" })}>Logout</button>
          : <button id="login" className="primary" onClick={() => dispatch({ type: "LOGIN", name: "Sandeep" })}>Login</button>}
      </span>
    </div>
  );
}

function MenuItem({ name, price }) {
  const { state, dispatch } = useApp();
  return (
    <div className="card">
      {name} - Rs. {price}{" "}
      <button disabled={!state.user} onClick={() => dispatch({ type: "ADD_ITEM", item: { name, price } })}>{state.user ? "Add" : "Login to order"}</button>
    </div>
  );
}

function Restaurant() {                                         // does not use the context itself: no drilling needed
  return (
    <div className="grid">
      <MenuItem name="Paneer Tikka" price={220} />
      <MenuItem name="Veg Biryani" price={180} />
      <MenuItem name="Masala Dosa" price={120} />
    </div>
  );
}

function CartSummary() {
  const { state } = useApp();
  const total = state.cart.reduce((s, i) => s + i.price, 0);
  console.log(`P09 CartSummary sees user=${state.user} theme=${state.theme} items=${state.cart.length} total=${total}`);
  return <p className="card" id="summary">{state.cart.length ? `${state.cart.map(i => i.name).join(", ")} -> Rs. ${total}` : "Your cart is empty"}</p>;
}

function Themed({ children }) {
  const { state } = useApp();
  return <div className={state.theme === "dark" ? "dark" : ""} style={{ padding: 12, borderRadius: 10 }}>{children}</div>;
}

export default function P09_ContextReducerLab4() {
  return (
    <>
      <h1>P09 - Context + useReducer store (Lab 4)</h1>
      <AppProvider>
        <Themed>
          <Navbar />
          <Restaurant />
          <CartSummary />
        </Themed>
      </AppProvider>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p09
Screenshot(s): screenshots/P09_ContextReducerLab4.png
User actions performed: clicked #login; clicked text=Add >> nth=0; clicked text=Add >> nth=2; clicked #theme
--------------------------------------------------------------------------------
Screen text after the actions:
  P09 - Context + useReducer store (Lab 4)
  🍔 QuickBite
  Hi, Sandeep | 🛒 2
  ☀️ Light
  Logout
  Paneer Tikka - Rs. 220 Add
  Veg Biryani - Rs. 180 Add
  Masala Dosa - Rs. 120 Add
  Paneer Tikka, Masala Dosa -> Rs. 340

Browser console:
  P09 CartSummary sees user=null theme=light items=0 total=0
  P09 CartSummary sees user=Sandeep theme=light items=0 total=0
  P09 CartSummary sees user=Sandeep theme=light items=1 total=220
  P09 CartSummary sees user=Sandeep theme=light items=2 total=340
  P09 CartSummary sees user=Sandeep theme=dark items=2 total=340
*/
