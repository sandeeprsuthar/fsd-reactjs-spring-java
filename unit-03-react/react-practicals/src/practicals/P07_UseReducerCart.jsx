/**
 * P07 - useReducer: a grocery cart with coupons.
 * When state has many related fields and many ways to change, move the update rules into a pure
 * reducer(state, action) -> newState and call dispatch({ type, payload }). This is the same idea Redux uses (unit 4).
 * Author: sandeeprsuthar
 */
import { useReducer } from "react";

const PRODUCTS = [
  { id: 1, name: "Basmati Rice 5kg", price: 540 },
  { id: 2, name: "Toor Dal 1kg", price: 165 },
  { id: 3, name: "Amul Butter 500g", price: 285 }
];
const COUPONS = { SAVE10: { type: "percent", value: 10, min: 0 }, FLAT100: { type: "flat", value: 100, min: 800 } };

const initialState = { items: {}, coupon: null, message: "" };

export function cartReducer(state, action) {
  switch (action.type) {
    case "ADD": {
      const qty = (state.items[action.id] || 0) + 1;
      return { ...state, items: { ...state.items, [action.id]: qty }, message: "" };
    }
    case "REMOVE": {
      const items = { ...state.items };
      if (items[action.id] > 1) items[action.id] -= 1; else delete items[action.id];
      return { ...state, items };
    }
    case "APPLY_COUPON": {
      const c = COUPONS[action.code];
      if (!c) return { ...state, message: `Coupon ${action.code} is invalid` };
      if (subtotal(state.items) < c.min) return { ...state, message: `${action.code} needs a subtotal of Rs. ${c.min}` };
      return { ...state, coupon: action.code, message: `${action.code} applied` };
    }
    case "CLEAR":
      return initialState;
    default:
      throw new Error("Unknown action " + action.type);
  }
}

function subtotal(items) {
  return Object.entries(items).reduce((s, [id, q]) => s + PRODUCTS.find(p => p.id === Number(id)).price * q, 0);
}

function discount(state) {
  const c = COUPONS[state.coupon];
  if (!c) return 0;
  return c.type === "percent" ? Math.round((subtotal(state.items) * c.value) / 100) : c.value;
}

export default function P07_UseReducerCart() {
  const [state, rawDispatch] = useReducer(cartReducer, initialState);
  const dispatch = action => { console.log("P07 dispatch", JSON.stringify(action)); rawDispatch(action); };
  const sub = subtotal(state.items);
  const off = discount(state);
  return (
    <>
      <h1>P07 - useReducer cart</h1>
      <div className="row" style={{ alignItems: "flex-start" }}>
        <div className="card" style={{ minWidth: 300 }}>
          {PRODUCTS.map(p => (
            <div key={p.id} className="row" style={{ justifyContent: "space-between" }}>
              <span>{p.name} - Rs. {p.price}</span>
              <button id={"add" + p.id} onClick={() => dispatch({ type: "ADD", id: p.id })}>Add</button>
            </div>
          ))}
        </div>
        <div className="card" style={{ minWidth: 300 }} id="cart">
          <h3 style={{ marginTop: 0 }}>Cart</h3>
          {Object.keys(state.items).length === 0 && <p className="muted">Empty</p>}
          {Object.entries(state.items).map(([id, q]) => {
            const p = PRODUCTS.find(x => x.id === Number(id));
            return (
              <div key={id} className="row" style={{ justifyContent: "space-between" }}>
                <span>{p.name} x {q}</span>
                <button id={"rem" + id} onClick={() => dispatch({ type: "REMOVE", id: p.id })}>-</button>
              </div>
            );
          })}
          <p>Subtotal: Rs. {sub}<br />Discount: Rs. {off}<br /><strong>Total: Rs. {sub - off}</strong></p>
          <div className="row">
            <button id="c1" onClick={() => dispatch({ type: "APPLY_COUPON", code: "FLAT100" })}>Apply FLAT100</button>
            <button id="c2" onClick={() => dispatch({ type: "APPLY_COUPON", code: "SAVE10" })}>Apply SAVE10</button>
            <button id="clear" className="danger" onClick={() => dispatch({ type: "CLEAR" })}>Clear</button>
          </div>
          <p className="muted" id="msg">{state.message}</p>
        </div>
      </div>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p07
Screenshot(s): screenshots/P07_UseReducerCart.png
User actions performed: clicked #c1; clicked #add1; clicked #add1; clicked #add2; clicked #add3; clicked #rem1; clicked #c1; clicked #c2
--------------------------------------------------------------------------------
Screen text after the actions:
  P07 - useReducer cart
  Basmati Rice 5kg - Rs. 540
  Add
  Toor Dal 1kg - Rs. 165
  Add
  Amul Butter 500g - Rs. 285
  Add
  Cart
  Basmati Rice 5kg x 1
  -
  Toor Dal 1kg x 1
  -
  Amul Butter 500g x 1
  -
  Subtotal: Rs. 990
  Discount: Rs. 99
  Total: Rs. 891
  Apply FLAT100
  Apply SAVE10
  Clear
  SAVE10 applied

Browser console:
  P07 dispatch {"type":"APPLY_COUPON","code":"FLAT100"}
  P07 dispatch {"type":"ADD","id":1}
  P07 dispatch {"type":"ADD","id":1}
  P07 dispatch {"type":"ADD","id":2}
  P07 dispatch {"type":"ADD","id":3}
  P07 dispatch {"type":"REMOVE","id":1}
  P07 dispatch {"type":"APPLY_COUPON","code":"FLAT100"}
  P07 dispatch {"type":"APPLY_COUPON","code":"SAVE10"}
*/
