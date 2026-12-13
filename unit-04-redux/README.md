# Unit 4 – Redux

Author: **sandeeprsuthar** · Lab experiment **6**

| # | Practical | File (`redux-practicals/`) | Real-world scenario |
|---|-----------|----------------------------|---------------------|
| P01 | Store, action, action creator, reducer, dispatch, subscribe, combineReducers (Node) | `scripts/P01_redux_core.mjs` | Bank wallet |
| P02 | Middleware from scratch: logger, analytics, error guard, thunk, then the real `redux-thunk` (Node) | `scripts/P02_middleware_from_scratch.mjs` | Order tracking |
| P03 | `connect(mapStateToProps, mapDispatchToProps)` and `Provider` | `src/practicals/P03_ConnectSeatBooking.jsx` | Exam hall seat booking |
| P04 | `useSelector`, `useDispatch`, selectors | `src/practicals/P04_HooksTaskBoard.jsx` | Sprint task board |
| P05 | **Lab 6** – redux-thunk async action creators (request/success/failure, cache, retry) | `src/practicals/P05_ThunkStudentsLab6.jsx` | Student results portal |
| P06 | Extra: Redux Toolkit – `configureStore`, `createSlice`, `createAsyncThunk` | `src/practicals/P06_ToolkitCart.jsx` | Bookstore cart |
| P07 | Real world: 4 slices, checkout thunk, persistence middleware, `createSelector` | `src/practicals/P07_RealWorldShop.jsx` | DDU Store |

Every file ends with an `OUTPUT` block. Screenshots are in `redux-practicals/screenshots/`.

## How to run (VS Code)

1. Open `unit-04-redux/redux-practicals` in VS Code and run `npm install` once.
2. Node practicals: `npm run p01` and `npm run p02`.
3. React practicals: `npm run dev`, then open http://localhost:5173 and pick P03–P07.
4. Install the **Redux DevTools** browser extension. With Redux Toolkit (P06, P07) you can watch every action and the state in it.

### Redux data flow
```
 UI event ──dispatch(action)──▶ middleware (thunk, logger) ──▶ reducer(state, action) ──▶ new state in store
    ▲                                                                                   │
    └──────────────── useSelector / connect re-renders the components that changed ◀──┘
```
Packages used: `redux`, `react-redux`, `redux-thunk`, `@reduxjs/toolkit`.
