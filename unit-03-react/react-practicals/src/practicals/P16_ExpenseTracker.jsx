/**
 * P16 - Real-world mini project: hostel expense tracker (uses everything from this unit).
 *   components + props, useState forms, useReducer for the expense list, useMemo for totals,
 *   useEffect + localStorage persistence, useRef focus, conditional rendering, lists with keys,
 *   a monthly budget bar, category summary and per-person split.
 * Author: sandeeprsuthar
 */
import { useEffect, useMemo, useReducer, useRef, useState } from "react";

const CATEGORIES = ["Food", "Travel", "Books", "Rent", "Other"];
const KEY = "p16-expenses";

function reducer(list, action) {
  switch (action.type) {
    case "add": return [...list, { ...action.expense, id: Date.now() + Math.random() }];
    case "delete": return list.filter(e => e.id !== action.id);
    case "reset": return [];
    default: return list;
  }
}

function load() {
  try { return JSON.parse(localStorage.getItem(KEY)) || []; } catch { return []; }
}

function BudgetBar({ spent, budget }) {
  const pct = Math.min(100, Math.round((spent / budget) * 100));
  const color = pct < 70 ? "#16a34a" : pct < 100 ? "#f59e0b" : "#dc2626";
  return (
    <div>
      <div style={{ background: "#e2e8f0", borderRadius: 8, height: 14 }}><div style={{ width: pct + "%", background: color, height: 14, borderRadius: 8 }} /></div>
      <p className="muted" id="budget">Rs. {spent} of Rs. {budget} used ({pct}%) {pct >= 100 ? "- over budget!" : pct >= 70 ? "- careful" : ""}</p>
    </div>
  );
}

function ExpenseForm({ onAdd }) {
  const [form, setForm] = useState({ title: "", amount: "", category: "Food", paidBy: "Sandeep", date: "2026-12-13" });
  const [error, setError] = useState("");
  const titleRef = useRef(null);
  const set = e => setForm(f => ({ ...f, [e.target.name]: e.target.value }));
  const submit = e => {
    e.preventDefault();
    if (!form.title.trim() || !(Number(form.amount) > 0)) { setError("Enter a title and an amount greater than 0"); return; }
    onAdd({ ...form, amount: Number(form.amount) });
    setForm(f => ({ ...f, title: "", amount: "" }));
    setError("");
    titleRef.current.focus();
  };
  return (
    <form className="row card" onSubmit={submit}>
      <input ref={titleRef} name="title" id="title" placeholder="What for?" value={form.title} onChange={set} />
      <input name="amount" id="amount" type="number" placeholder="Amount" value={form.amount} onChange={set} style={{ width: 100 }} />
      <select name="category" id="category" value={form.category} onChange={set}>{CATEGORIES.map(c => <option key={c}>{c}</option>)}</select>
      <select name="paidBy" id="paidBy" value={form.paidBy} onChange={set}>{["Sandeep", "Rahul", "Mehul"].map(p => <option key={p}>{p}</option>)}</select>
      <input name="date" type="date" value={form.date} onChange={set} />
      <button className="primary" id="add">Add expense</button>
      {error && <span className="error" id="form-error">{error}</span>}
    </form>
  );
}

export default function P16_ExpenseTracker() {
  const [expenses, dispatch] = useReducer(reducer, [], load);
  const [filter, setFilter] = useState("All");
  const budget = 6000;

  useEffect(() => { try { localStorage.setItem(KEY, JSON.stringify(expenses)); } catch { /* ignore */ } }, [expenses]);

  const stats = useMemo(() => {
    const total = expenses.reduce((s, e) => s + e.amount, 0);
    const byCategory = CATEGORIES.map(c => [c, expenses.filter(e => e.category === c).reduce((s, e) => s + e.amount, 0)]).filter(([, v]) => v > 0);
    const people = ["Sandeep", "Rahul", "Mehul"];
    const share = total / people.length;
    const balance = people.map(p => [p, Math.round(expenses.filter(e => e.paidBy === p).reduce((s, e) => s + e.amount, 0) - share)]);
    return { total, byCategory, balance };
  }, [expenses]);

  useEffect(() => {
    console.log(`P16 ${expenses.length} expenses, total Rs. ${stats.total} | ${stats.byCategory.map(([c, v]) => c + "=" + v).join(" ")} | balance ${stats.balance.map(([p, v]) => p + (v >= 0 ? " gets " : " owes ") + Math.abs(v)).join(", ")}`);
  }, [expenses, stats]);

  const shown = expenses.filter(e => filter === "All" || e.category === filter);

  return (
    <>
      <h1>P16 - Hostel expense tracker</h1>
      <BudgetBar spent={stats.total} budget={budget} />
      <ExpenseForm onAdd={expense => dispatch({ type: "add", expense })} />
      <div className="row">
        {["All", ...CATEGORIES].map(c => <button key={c} id={"f-" + c} className={filter === c ? "primary" : ""} onClick={() => setFilter(c)}>{c}</button>)}
        <button className="danger" id="reset" onClick={() => dispatch({ type: "reset" })}>Reset month</button>
      </div>
      {shown.length === 0 ? <p className="card muted">No expenses yet.</p> : (
        <table style={{ marginTop: 10 }} id="list">
          <thead><tr><th>Date</th><th>Title</th><th>Category</th><th>Paid by</th><th>Amount</th><th></th></tr></thead>
          <tbody>{shown.map(e => <tr key={e.id}><td>{e.date}</td><td>{e.title}</td><td>{e.category}</td><td>{e.paidBy}</td><td>Rs. {e.amount}</td><td><button onClick={() => dispatch({ type: "delete", id: e.id })}>🗑</button></td></tr>)}</tbody>
        </table>
      )}
      <div className="row" style={{ alignItems: "flex-start" }}>
        <div className="card"><strong>By category</strong><ul id="cats">{stats.byCategory.map(([c, v]) => <li key={c}>{c}: Rs. {v}</li>)}</ul></div>
        <div className="card"><strong>Split between 3 roommates</strong><ul id="split">{stats.balance.map(([p, v]) => <li key={p}>{p} {v >= 0 ? `gets back Rs. ${v}` : `owes Rs. ${-v}`}</li>)}</ul></div>
      </div>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p16
Screenshot(s): screenshots/P16_ExpenseTracker_all.png, screenshots/P16_ExpenseTracker.png
User actions performed: clicked #add; typed "Mess fees" in #title; typed "3600" in #amount; selected "Rent" in #category; clicked #add; typed "Bus pass" in #title; typed "450" in #amount; selected "Travel" in #category; selected "Rahul" in #paidBy; clicked #add; typed "Spring in Action book" in #title; typed "890" in #amount; selected "Books" in #category; selected "Mehul" in #paidBy; clicked #add; typed "Pizza night" in #title; typed "660" in #amount; selected "Food" in #category; selected "Rahul" in #paidBy; clicked #add; clicked #f-Food
--------------------------------------------------------------------------------
Screen text after the actions:
  P16 - Hostel expense tracker
  Rs. 5600 of Rs. 6000 used (93%) - careful
  Food
  Travel
  Books
  Rent
  Other
  Sandeep
  Rahul
  Mehul
  Add expense
  All
  Food
  Travel
  Books
  Rent
  Other
  Reset month
  Date	Title	Category	Paid by	Amount	
  2026-12-13	Pizza night	Food	Rahul	Rs. 660	🗑
  By category
  Food: Rs. 660
  Travel: Rs. 450
  Books: Rs. 890
  Rent: Rs. 3600
  Split between 3 roommates
  Sandeep gets back Rs. 1733
  Rahul owes Rs. 757
  Mehul owes Rs. 977

Browser console:
  P16 0 expenses, total Rs. 0 |  | balance Sandeep gets 0, Rahul gets 0, Mehul gets 0
  P16 1 expenses, total Rs. 3600 | Rent=3600 | balance Sandeep gets 2400, Rahul owes 1200, Mehul owes 1200
  P16 2 expenses, total Rs. 4050 | Travel=450 Rent=3600 | balance Sandeep gets 2250, Rahul owes 900, Mehul owes 1350
  P16 3 expenses, total Rs. 4940 | Travel=450 Books=890 Rent=3600 | balance Sandeep gets 1953, Rahul owes 1197, Mehul owes 757
  P16 4 expenses, total Rs. 5600 | Food=660 Travel=450 Books=890 Rent=3600 | balance Sandeep gets 1733, Rahul owes 757, Mehul owes 977
*/
