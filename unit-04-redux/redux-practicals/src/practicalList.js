/**
 * Redux practicals shown in the sidebar (P01 and P02 are Node scripts in /scripts).
 * Author: sandeeprsuthar
 */
import P03 from "./practicals/P03_ConnectSeatBooking.jsx";
import P04 from "./practicals/P04_HooksTaskBoard.jsx";
import P05 from "./practicals/P05_ThunkStudentsLab6.jsx";
import P06 from "./practicals/P06_ToolkitCart.jsx";
import P07 from "./practicals/P07_RealWorldShop.jsx";

export const practicals = [
  { path: "p03", title: "P03 connect(): seat booking", component: P03 },
  { path: "p04", title: "P04 useSelector/useDispatch: task board", component: P04 },
  { path: "p05", title: "P05 redux-thunk async (Lab 6)", component: P05 },
  { path: "p06", title: "P06 Redux Toolkit cart", component: P06 },
  { path: "p07", title: "P07 Real world: mini shop", component: P07 }
];
