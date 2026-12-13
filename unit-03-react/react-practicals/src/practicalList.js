/**
 * The list of practicals shown in the sidebar. Each entry maps a route to a component.
 * Author: sandeeprsuthar
 */
import P01 from "./practicals/P01_JsxRendering.jsx";
import P02 from "./practicals/P02_ComponentsProps.jsx";
import P03 from "./practicals/P03_ClassLifecycle.jsx";
import P04 from "./practicals/P04_StateEvents.jsx";
import P05 from "./practicals/P05_FormsLab3.jsx";
import P06 from "./practicals/P06_ConditionalListsLab3.jsx";
import P07 from "./practicals/P07_UseReducerCart.jsx";
import P08 from "./practicals/P08_UseEffectAxiosLab4.jsx";
import P09 from "./practicals/P09_ContextReducerLab4.jsx";
import P10 from "./practicals/P10_UseRef.jsx";
import P11 from "./practicals/P11_UseMemoUseCallback.jsx";
import P12 from "./practicals/P12_RouterLab5.jsx";
import P13 from "./practicals/P13_HigherOrderComponent.jsx";
import P14 from "./practicals/P14_RenderProps.jsx";
import P15 from "./practicals/P15_CustomHooks.jsx";
import P16 from "./practicals/P16_ExpenseTracker.jsx";

export const practicals = [
  { path: "p01", title: "P01 JSX and rendering", component: P01 },
  { path: "p02", title: "P02 Components and props", component: P02 },
  { path: "p03", title: "P03 Class component lifecycle", component: P03 },
  { path: "p04", title: "P04 State and events", component: P04 },
  { path: "p05", title: "P05 Forms with useState (Lab 3)", component: P05 },
  { path: "p06", title: "P06 Conditional rendering and lists (Lab 3)", component: P06 },
  { path: "p07", title: "P07 useReducer cart", component: P07 },
  { path: "p08", title: "P08 useEffect + axios (Lab 4)", component: P08 },
  { path: "p09", title: "P09 Context + reducer (Lab 4)", component: P09 },
  { path: "p10", title: "P10 useRef", component: P10 },
  { path: "p11", title: "P11 useMemo and useCallback", component: P11 },
  { path: "p12", title: "P12 React Router (Lab 5)", component: P12 },
  { path: "p13", title: "P13 Higher-order component", component: P13 },
  { path: "p14", title: "P14 Render props", component: P14 },
  { path: "p15", title: "P15 Custom hooks", component: P15 },
  { path: "p16", title: "P16 Real world: expense tracker", component: P16 }
];
