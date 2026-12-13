/**
 * P05 (Lab 6) - Redux with redux-thunk for async actions: a student results portal that loads data from an API.
 * An async action creator returns a function (thunk). The thunk middleware calls it with dispatch/getState,
 * so it can dispatch several plain actions over time:
 *     FETCH_REQUEST  -> loading = true
 *     FETCH_SUCCESS  -> data saved, loading = false
 *     FETCH_FAILURE  -> error saved, loading = false
 * Also: caching (skip the request if data is already loaded) and a dependent second request.
 * Author: sandeeprsuthar
 */
import { useEffect } from "react";
import { applyMiddleware, combineReducers, legacy_createStore as createStore } from "redux";
import { thunk } from "redux-thunk";
import { Provider, useDispatch, useSelector } from "react-redux";

// ----- action types
const FETCH_REQUEST = "students/fetchRequest";
const FETCH_SUCCESS = "students/fetchSuccess";
const FETCH_FAILURE = "students/fetchFailure";
const SELECT_STUDENT = "students/select";
const COURSES_LOADED = "courses/loaded";

// ----- reducers
function students(state = { list: [], loading: false, error: null, selected: null }, action) {
  switch (action.type) {
    case FETCH_REQUEST: return { ...state, loading: true, error: null };
    case FETCH_SUCCESS: return { ...state, loading: false, list: action.payload };
    case FETCH_FAILURE: return { ...state, loading: false, error: action.payload, list: [] };
    case SELECT_STUDENT: return { ...state, selected: action.payload };
    default: return state;
  }
}
function courses(state = [], action) {
  return action.type === COURSES_LOADED ? action.payload : state;
}

// ----- a small logger middleware so every action is visible in the console
const logger = store => next => action => {
  if (typeof action === "function") { console.log("P05 thunk function dispatched"); return next(action); }
  const result = next(action);
  const s = store.getState().students;
  console.log(`P05 action ${action.type} -> loading=${s.loading} students=${s.list.length} error=${s.error}`);
  return result;
};

const store = createStore(combineReducers({ students, courses }), applyMiddleware(thunk, logger));

// ----- async action creators (thunks)
const sleep = ms => new Promise(r => setTimeout(r, ms));

export const fetchStudents = (url = "/api/students.json", force = false) => async (dispatch, getState) => {
  if (!force && getState().students.list.length) { console.log("P05 cache hit: students already loaded, no request"); return; }
  dispatch({ type: FETCH_REQUEST });
  try {
    await sleep(400);                                            // simulate network delay so "Loading..." is visible
    const res = await fetch(url);
    const type = res.headers.get("content-type") || "";
    if (!res.ok || !type.includes("json")) throw new Error(`Server returned ${res.status} ${type.split(";")[0]} for ${url}`);
    dispatch({ type: FETCH_SUCCESS, payload: await res.json() });
  } catch (e) {
    dispatch({ type: FETCH_FAILURE, payload: e.message });
  }
};

const selectStudent = id => async (dispatch, getState) => {
  dispatch({ type: SELECT_STUDENT, payload: id });
  if (!getState().courses.length) {                              // dependent request, only once
    const res = await fetch("/api/courses.json");
    dispatch({ type: COURSES_LOADED, payload: await res.json() });
  }
};

function StudentTable() {
  const { list, loading, error, selected } = useSelector(s => s.students);
  const courseList = useSelector(s => s.courses);
  const dispatch = useDispatch();
  useEffect(() => { dispatch(fetchStudents()); }, [dispatch]);

  if (loading) return <p className="card" id="status">⏳ Loading students...</p>;
  if (error) return <p className="card error" id="status">❌ {error} <button id="retry" onClick={() => dispatch(fetchStudents(undefined, true))}>Retry</button></p>;
  const student = list.find(s => s.id === selected);
  return (
    <>
      <table id="table">
        <thead><tr><th>Enrollment</th><th>Name</th><th>CGPA</th><th></th></tr></thead>
        <tbody>{list.map(s => <tr key={s.id}><td>{s.enrollment}</td><td>{s.name}</td><td>{s.cgpa.toFixed(2)}</td><td><button id={"view-" + s.id} onClick={() => dispatch(selectStudent(s.id))}>View</button></td></tr>)}</tbody>
      </table>
      {student && <div className="card" id="detail"><strong>{student.name}</strong> ({student.branch}, {student.city}) - eligible electives: {courseList.filter(c => student.cgpa >= 7 || c.level === "Beginner").map(c => c.title).join(", ") || "loading..."}</div>}
    </>
  );
}

export default function P05_ThunkStudentsLab6() {
  return (
    <Provider store={store}>
      <h1>P05 - redux-thunk async actions (Lab 6)</h1>
      <div className="row" style={{ marginBottom: 10 }}>
        <button id="load" onClick={() => store.dispatch(fetchStudents())}>Load (uses cache)</button>
        <button id="force" onClick={() => store.dispatch(fetchStudents(undefined, true))}>Force reload</button>
        <button id="broken" onClick={() => store.dispatch(fetchStudents("/api/no-such-file.json", true))}>Load from a wrong URL</button>
      </div>
      <StudentTable />
    </Provider>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p05
Screenshot(s): screenshots/P05_ThunkStudentsLab6_error.png, screenshots/P05_ThunkStudentsLab6.png
User actions performed: clicked #view-1; clicked #load; clicked #broken; clicked #retry; clicked #view-3
--------------------------------------------------------------------------------
Screen text after the actions:
  P05 - redux-thunk async actions (Lab 6)
  Load (uses cache)
  Force reload
  Load from a wrong URL
  Enrollment	Name	CGPA	
  22IT001	Sandeep Suthar	8.75	View
  22IT002	Priya Shah	9.10	View
  22CE003	Rahul Patel	6.40	View
  22IT004	Kavya Joshi	8.05	View
  22EC005	Mehul Desai	7.20	View
  22CE006	Ananya Rao	9.45	View
  Rahul Patel (CE, Vadodara) - eligible electives: React.js

Browser console:
  P05 action students/fetchRequest -> loading=true students=0 error=null
  P05 action students/fetchSuccess -> loading=false students=6 error=null
  P05 action students/select -> loading=false students=6 error=null
  P05 action courses/loaded -> loading=false students=6 error=null
  P05 cache hit: students already loaded, no request
  P05 action students/fetchRequest -> loading=true students=6 error=null
  P05 action students/fetchFailure -> loading=false students=0 error=Server returned 200 text/html for /api/no-such-file.json
  P05 action students/fetchRequest -> loading=true students=0 error=null
  P05 action students/fetchSuccess -> loading=false students=6 error=null
  P05 action students/select -> loading=false students=6 error=null
*/
