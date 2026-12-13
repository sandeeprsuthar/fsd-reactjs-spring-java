/**
 * P01 - Redux core without React: a bank account wallet (runs in Node, prints every step).
 *   store            : the single object tree that holds the whole app state
 *   action           : a plain object describing what happened  { type: "wallet/deposit", payload: 500 }
 *   action creator   : a function that RETURNS an action        deposit(500)
 *   reducer          : a pure function (state, action) => newState, never mutates, no side effects
 *   dispatch         : the ONLY way to change state             store.dispatch(deposit(500))
 *   subscribe        : run a listener after every dispatch (react-redux uses this to re-render)
 *   combineReducers  : split the state into slices, each with its own reducer
 * Note: Redux 5 names the classic function legacy_createStore (Redux Toolkit's configureStore is the modern way - P06).
 *
 * Run: node scripts/P01_redux_core.mjs   (or npm run p01)
 * Author: sandeeprsuthar
 */
import { legacy_createStore as createStore, combineReducers } from "redux";

// ----- action types (constants avoid typos)
const DEPOSIT = "wallet/deposit";
const WITHDRAW = "wallet/withdraw";
const ADD_TXN = "history/add";

// ----- action creators
const deposit = amount => ({ type: DEPOSIT, payload: amount });
const withdraw = amount => ({ type: WITHDRAW, payload: amount });
const addTxn = text => ({ type: ADD_TXN, payload: text });

// ----- reducers (pure functions)
function walletReducer(state = { balance: 1000, error: null }, action) {
  switch (action.type) {
    case DEPOSIT:
      if (action.payload <= 0) return { ...state, error: "Deposit must be positive" };
      return { balance: state.balance + action.payload, error: null };
    case WITHDRAW:
      if (action.payload > state.balance) return { ...state, error: `Insufficient balance for Rs. ${action.payload}` };
      return { balance: state.balance - action.payload, error: null };
    default:
      return state;                       // unknown actions must return the SAME state
  }
}

function historyReducer(state = [], action) {
  return action.type === ADD_TXN ? [...state, action.payload] : state;
}

const rootReducer = combineReducers({ wallet: walletReducer, history: historyReducer });
const store = createStore(rootReducer);

console.log("Initial state:", JSON.stringify(store.getState()));

let calls = 0;
const unsubscribe = store.subscribe(() => {
  calls++;
  const { wallet } = store.getState();
  console.log(`  listener #${calls}: balance = Rs. ${wallet.balance}${wallet.error ? " | error: " + wallet.error : ""}`);
});

function run(action) {
  console.log("dispatch", JSON.stringify(action));
  store.dispatch(action);
}

run(deposit(500));
run(addTxn("Salary credit 500"));
run(withdraw(200));
run(addTxn("Mobile recharge 200"));
run(withdraw(5000));
run(deposit(-50));
run({ type: "something/unknown" });

const before = store.getState();
run(addTxn("Check immutability"));
console.log("Old wallet slice reused (unchanged slice keeps the same reference):", before.wallet === store.getState().wallet);
console.log("History array replaced (new reference):", before.history !== store.getState().history);

unsubscribe();
run(deposit(100));
console.log("(no listener output above: unsubscribed)");
console.log("Final state:", JSON.stringify(store.getState(), null, 2));

/*
=================================== OUTPUT ===================================
Command: node scripts/P01_redux_core.mjs
--------------------------------------------------------------------------------
Initial state: {"wallet":{"balance":1000,"error":null},"history":[]}
dispatch {"type":"wallet/deposit","payload":500}
  listener #1: balance = Rs. 1500
dispatch {"type":"history/add","payload":"Salary credit 500"}
  listener #2: balance = Rs. 1500
dispatch {"type":"wallet/withdraw","payload":200}
  listener #3: balance = Rs. 1300
dispatch {"type":"history/add","payload":"Mobile recharge 200"}
  listener #4: balance = Rs. 1300
dispatch {"type":"wallet/withdraw","payload":5000}
  listener #5: balance = Rs. 1300 | error: Insufficient balance for Rs. 5000
dispatch {"type":"wallet/deposit","payload":-50}
  listener #6: balance = Rs. 1300 | error: Deposit must be positive
dispatch {"type":"something/unknown"}
  listener #7: balance = Rs. 1300 | error: Deposit must be positive
dispatch {"type":"history/add","payload":"Check immutability"}
  listener #8: balance = Rs. 1300 | error: Deposit must be positive
Old wallet slice reused (unchanged slice keeps the same reference): true
History array replaced (new reference): true
dispatch {"type":"wallet/deposit","payload":100}
(no listener output above: unsubscribed)
Final state: {
  "wallet": {
    "balance": 1400,
    "error": null
  },
  "history": [
    "Salary credit 500",
    "Mobile recharge 200",
    "Check immutability"
  ]
}
*/
