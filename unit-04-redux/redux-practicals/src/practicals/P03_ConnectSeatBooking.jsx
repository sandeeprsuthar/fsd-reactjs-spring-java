/**
 * P03 - React + Redux with connect(): exam hall seat booking.
 * connect(mapStateToProps, mapDispatchToProps)(Component) is the classic react-redux API (a higher-order component):
 *   mapStateToProps(state)      -> which part of the store this component receives as props
 *   mapDispatchToProps          -> which action creators it receives as props (already wrapped in dispatch)
 *   <Provider store={store}>    -> makes the store available to every connected component below it
 * Author: sandeeprsuthar
 */
import { legacy_createStore as createStore } from "redux";
import { connect, Provider } from "react-redux";

// ----- actions
const SELECT = "seats/select";
const CONFIRM = "seats/confirm";
const RESET = "seats/reset";
const selectSeat = id => ({ type: SELECT, payload: id });
const confirmBooking = name => ({ type: CONFIRM, payload: name });
const resetSelection = () => ({ type: RESET });

// ----- reducer
const ROWS = ["A", "B", "C"];
const initial = { booked: { A2: "Priya", B3: "Rahul" }, selected: [], message: "" };

function seatReducer(state = initial, action) {
  switch (action.type) {
    case SELECT: {
      const id = action.payload;
      if (state.booked[id]) return { ...state, message: `${id} is already booked by ${state.booked[id]}` };
      const selected = state.selected.includes(id) ? state.selected.filter(s => s !== id) : [...state.selected, id];
      if (selected.length > 2) return { ...state, message: "You can select at most 2 seats" };
      return { ...state, selected, message: "" };
    }
    case CONFIRM: {
      const booked = { ...state.booked };
      state.selected.forEach(s => (booked[s] = action.payload));
      return { booked, selected: [], message: `Booked ${state.selected.join(", ")} for ${action.payload}` };
    }
    case RESET: return { ...state, selected: [], message: "Selection cleared" };
    default: return state;
  }
}

const store = createStore(seatReducer);
store.subscribe(() => console.log("P03 store:", JSON.stringify(store.getState())));

// ----- presentational components (no Redux code inside, they only use props)
function SeatGrid({ booked, selected, onSelect }) {
  return (
    <div>
      {ROWS.map(r => (
        <div key={r} className="row" style={{ marginBottom: 6 }}>
          <strong style={{ width: 20 }}>{r}</strong>
          {[1, 2, 3, 4, 5].map(n => {
            const id = r + n;
            const bg = booked[id] ? "#94a3b8" : selected.includes(id) ? "#16a34a" : "#fff";
            return <button key={id} id={"seat-" + id} style={{ background: bg, color: booked[id] || selected.includes(id) ? "#fff" : "#000", width: 50 }} onClick={() => onSelect(id)}>{id}</button>;
          })}
        </div>
      ))}
    </div>
  );
}

function Summary({ selected, bookedCount, message, confirm, reset }) {
  return (
    <div className="card">
      <p id="summary">Selected: {selected.join(", ") || "none"} | Fee: Rs. {selected.length * 150} | Booked seats: {bookedCount}</p>
      <button id="confirm" className="primary" disabled={!selected.length} onClick={() => confirm("Sandeep")}>Confirm for Sandeep</button>{" "}
      <button id="reset" onClick={reset}>Clear</button>
      <p className="muted" id="message">{message}</p>
    </div>
  );
}

// ----- connected (container) components
const ConnectedGrid = connect(
  state => ({ booked: state.booked, selected: state.selected }),        // mapStateToProps
  { onSelect: selectSeat }                                              // mapDispatchToProps (object shorthand)
)(SeatGrid);

const ConnectedSummary = connect(
  state => ({ selected: state.selected, bookedCount: Object.keys(state.booked).length, message: state.message }),
  dispatch => ({ confirm: name => dispatch(confirmBooking(name)), reset: () => dispatch(resetSelection()) })   // function form
)(Summary);

export default function P03_ConnectSeatBooking() {
  return (
    <Provider store={store}>
      <h1>P03 - connect(): exam hall seat booking</h1>
      <p className="muted">Grey = booked, green = your selection (max 2).</p>
      <ConnectedGrid />
      <ConnectedSummary />
    </Provider>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p03
Screenshot(s): screenshots/P03_ConnectSeatBooking_selected.png, screenshots/P03_ConnectSeatBooking.png
User actions performed: clicked #seat-A2; clicked #seat-A3; clicked #seat-A4; clicked #seat-A5; clicked #seat-A4; clicked #seat-C1; clicked #confirm
--------------------------------------------------------------------------------
Screen text after the actions:
  P03 - connect(): exam hall seat booking
  Grey = booked, green = your selection (max 2).
  A
  A1
  A2
  A3
  A4
  A5
  B
  B1
  B2
  B3
  B4
  B5
  C
  C1
  C2
  C3
  C4
  C5
  Selected: none | Fee: Rs. 0 | Booked seats: 4
  Confirm for Sandeep Clear
  Booked A3, C1 for Sandeep

Browser console:
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul"},"selected":[],"message":"A2 is already booked by Priya"}
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul"},"selected":["A3"],"message":""}
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul"},"selected":["A3","A4"],"message":""}
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul"},"selected":["A3","A4"],"message":"You can select at most 2 seats"}
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul"},"selected":["A3"],"message":""}
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul"},"selected":["A3","C1"],"message":""}
  P03 store: {"booked":{"A2":"Priya","B3":"Rahul","A3":"Sandeep","C1":"Sandeep"},"selected":[],"message":"Booked A3, C1 for Sandeep"}
*/
