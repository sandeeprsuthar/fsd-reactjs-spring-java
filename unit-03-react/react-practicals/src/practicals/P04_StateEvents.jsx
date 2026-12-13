/**
 * P04 - State and events: a cafe order counter.
 * Concepts: useState with numbers/booleans/objects/arrays, updater function (prev => next),
 * immutability (copy, never mutate), event handlers (onClick, onChange, onKeyDown), the event object,
 * why state updates are batched and asynchronous.
 * Author: sandeeprsuthar
 */
import { useState } from "react";

const MENU = [
  { id: "tea", name: "Masala Tea", price: 20 },
  { id: "coffee", name: "Cold Coffee", price: 60 },
  { id: "sandwich", name: "Veg Sandwich", price: 80 }
];

export default function P04_StateEvents() {
  const [qty, setQty] = useState({ tea: 0, coffee: 0, sandwich: 0 });   // object state
  const [takeaway, setTakeaway] = useState(false);                      // boolean state
  const [note, setNote] = useState("");
  const [history, setHistory] = useState([]);                           // array state

  const change = (id, delta) => {
    setQty(prev => ({ ...prev, [id]: Math.max(0, prev[id] + delta) }));  // copy object, update one key
  };

  const addThreeWrong = () => { setQty({ ...qty, tea: qty.tea + 1 }); setQty({ ...qty, tea: qty.tea + 1 }); setQty({ ...qty, tea: qty.tea + 1 }); };
  const addThreeRight = () => { change("tea", 1); change("tea", 1); change("tea", 1); };

  const total = MENU.reduce((sum, m) => sum + m.price * qty[m.id], 0) + (takeaway ? 10 : 0);

  const placeOrder = e => {
    console.log("P04 event:", e.type, "on", e.target.tagName, "| total Rs.", total);
    setHistory(h => [...h, `Order ${h.length + 1}: Rs. ${total}${takeaway ? " (takeaway)" : ""}${note ? " - " + note : ""}`]);
    setQty({ tea: 0, coffee: 0, sandwich: 0 });
    setNote("");
  };

  return (
    <>
      <h1>P04 - State and events</h1>
      <div className="card" style={{ maxWidth: 480 }}>
        {MENU.map(m => (
          <div className="row" key={m.id} style={{ justifyContent: "space-between" }}>
            <span>{m.name} (Rs. {m.price})</span>
            <span>
              <button id={m.id + "-minus"} onClick={() => change(m.id, -1)}>-</button>
              <strong style={{ margin: "0 10px" }} id={m.id + "-qty"}>{qty[m.id]}</strong>
              <button id={m.id + "-plus"} onClick={() => change(m.id, 1)}>+</button>
            </span>
          </div>
        ))}
        <label><input type="checkbox" id="takeaway" checked={takeaway} onChange={e => setTakeaway(e.target.checked)} /> Takeaway (+Rs. 10 packing)</label>
        <input id="note" placeholder="Note e.g. less sugar (press Enter to place order)" value={note} style={{ width: "100%", marginTop: 6 }}
          onChange={e => setNote(e.target.value)} onKeyDown={e => e.key === "Enter" && placeOrder(e)} />
        <h3 id="total">Total: Rs. {total}</h3>
        <div className="row">
          <button id="wrong" onClick={addThreeWrong}>+3 tea (wrong way)</button>
          <button id="right" onClick={addThreeRight}>+3 tea (updater function)</button>
          <button id="order" className="primary" disabled={total === 0} onClick={placeOrder}>Place order</button>
        </div>
      </div>
      <ul id="history">{history.map(h => <li key={h}>{h}</li>)}</ul>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p04
Screenshot(s): screenshots/P04_StateEvents_before_order.png, screenshots/P04_StateEvents.png
User actions performed: clicked #wrong; clicked #right; clicked #coffee-plus; clicked #coffee-plus; clicked #sandwich-plus; clicked #tea-minus; clicked #takeaway; typed "less sugar" in #note; clicked #order; clicked #coffee-plus; typed "table 4" in #note; clicked #note; pressed Enter
--------------------------------------------------------------------------------
Screen text after the actions:
  P04 - State and events
  Masala Tea (Rs. 20)
  -0+
  Cold Coffee (Rs. 60)
  -0+
  Veg Sandwich (Rs. 80)
  -0+
   Takeaway (+Rs. 10 packing)
  Total: Rs. 10
  +3 tea (wrong way)
  +3 tea (updater function)
  Place order
  Order 1: Rs. 270 (takeaway) - less sugar
  Order 2: Rs. 70 (takeaway) - table 4

Browser console:
  P04 event: click on BUTTON | total Rs. 270
  P04 event: keydown on INPUT | total Rs. 70
*/
