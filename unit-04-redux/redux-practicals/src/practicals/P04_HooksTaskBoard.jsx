/**
 * P04 - React-Redux hooks: a sprint task board (To do / In progress / Done).
 *   useSelector(state => value)   read from the store; the component re-renders only when that value changes
 *   useDispatch()                 get dispatch to send actions
 * Also shows: combineReducers with two slices (tasks, filter), selector functions, and a derived count.
 * Author: sandeeprsuthar
 */
import { useState } from "react";
import { combineReducers, legacy_createStore as createStore } from "redux";
import { Provider, useDispatch, useSelector } from "react-redux";

// ----- action creators
const addTask = (title, owner) => ({ type: "tasks/add", payload: { title, owner } });
const moveTask = (id, status) => ({ type: "tasks/move", payload: { id, status } });
const deleteTask = id => ({ type: "tasks/delete", payload: id });
const setOwnerFilter = owner => ({ type: "filter/owner", payload: owner });

// ----- reducers
let nextId = 4;
const firstTasks = [
  { id: 1, title: "Design login page", owner: "Priya", status: "todo" },
  { id: 2, title: "Create Student entity", owner: "Sandeep", status: "doing" },
  { id: 3, title: "Setup MySQL database", owner: "Rahul", status: "done" }
];
function tasks(state = firstTasks, action) {
  switch (action.type) {
    case "tasks/add": return [...state, { id: nextId++, ...action.payload, status: "todo" }];
    case "tasks/move": return state.map(t => (t.id === action.payload.id ? { ...t, status: action.payload.status } : t));
    case "tasks/delete": return state.filter(t => t.id !== action.payload);
    default: return state;
  }
}
function filter(state = "All", action) {
  return action.type === "filter/owner" ? action.payload : state;
}
const store = createStore(combineReducers({ tasks, filter }));

// ----- selectors (keep "how to read the state" in one place)
const selectVisible = s => s.tasks.filter(t => s.filter === "All" || t.owner === s.filter);
const selectProgress = s => Math.round((s.tasks.filter(t => t.status === "done").length / (s.tasks.length || 1)) * 100);

const COLUMNS = [["todo", "To do"], ["doing", "In progress"], ["done", "Done"]];
const NEXT = { todo: "doing", doing: "done" };

function AddTask() {
  const dispatch = useDispatch();
  const [title, setTitle] = useState("");
  const [owner, setOwner] = useState("Sandeep");
  return (
    <form className="row" onSubmit={e => { e.preventDefault(); if (title.trim()) { dispatch(addTask(title.trim(), owner)); setTitle(""); } }}>
      <input id="title" placeholder="New task" value={title} onChange={e => setTitle(e.target.value)} />
      <select id="owner" value={owner} onChange={e => setOwner(e.target.value)}>{["Sandeep", "Priya", "Rahul"].map(o => <option key={o}>{o}</option>)}</select>
      <button className="primary" id="add">Add</button>
    </form>
  );
}

function Filter() {
  const current = useSelector(s => s.filter);
  const dispatch = useDispatch();
  return (
    <div className="row" style={{ marginTop: 8 }}>
      Owner: {["All", "Sandeep", "Priya", "Rahul"].map(o => <button key={o} id={"f-" + o} className={o === current ? "primary" : ""} onClick={() => dispatch(setOwnerFilter(o))}>{o}</button>)}
    </div>
  );
}

function Board() {
  const visible = useSelector(selectVisible);
  const dispatch = useDispatch();
  return (
    <div className="grid" style={{ gridTemplateColumns: "repeat(3, 1fr)" }}>
      {COLUMNS.map(([key, label]) => (
        <div key={key} className="card" id={"col-" + key}>
          <h3 style={{ marginTop: 0 }}>{label}</h3>
          {visible.filter(t => t.status === key).map(t => (
            <div key={t.id} className="card" style={{ margin: "6px 0" }}>
              {t.title} <span className="badge">{t.owner}</span><br />
              {NEXT[key] && <button id={"move-" + t.id} onClick={() => dispatch(moveTask(t.id, NEXT[key]))}>Move ➜</button>}{" "}
              <button id={"del-" + t.id} onClick={() => dispatch(deleteTask(t.id))}>🗑</button>
            </div>
          ))}
        </div>
      ))}
    </div>
  );
}

function Progress() {
  const pct = useSelector(selectProgress);
  console.log("P04 Progress re-rendered:", pct + "%");
  return <p id="progress">Sprint progress: <strong>{pct}%</strong> done</p>;
}

export default function P04_HooksTaskBoard() {
  return (
    <Provider store={store}>
      <h1>P04 - useSelector / useDispatch: sprint board</h1>
      <AddTask />
      <Filter />
      <Progress />
      <Board />
    </Provider>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p04
Screenshot(s): screenshots/P04_HooksTaskBoard_sandeep.png, screenshots/P04_HooksTaskBoard.png
User actions performed: typed "Build REST controller" in #title; selected "Sandeep" in #owner; clicked #add; clicked #move-1; clicked #move-2; clicked #move-4; clicked #f-Sandeep; clicked #f-All; clicked #del-3
--------------------------------------------------------------------------------
Screen text after the actions:
  P04 - useSelector / useDispatch: sprint board
  Sandeep
  Priya
  Rahul
  Add
  Owner:
  All
  Sandeep
  Priya
  Rahul
  Sprint progress: 33% done
  To do
  In progress
  Design login page Priya
  Move ➜ 🗑
  Build REST controller Sandeep
  Move ➜ 🗑
  Done
  Create Student entity Sandeep
  🗑

Browser console:
  P04 Progress re-rendered: 33%
  P04 Progress re-rendered: 25%
  P04 Progress re-rendered: 50%
  P04 Progress re-rendered: 33%
*/
