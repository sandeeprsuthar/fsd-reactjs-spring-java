# Unit 3 – React.js

Author: **sandeeprsuthar** · Lab experiments **3**, **4** and **5**

All practicals are in one Vite + React app (`react-practicals/`). The sidebar opens each one at its own URL (`/p01` … `/p16`).

| # | Practical | File (`react-practicals/src/practicals/`) | Real-world scenario |
|---|-----------|-------------------------------------------|---------------------|
| P01 | JSX and rendering | `P01_JsxRendering.jsx` | Student ID card |
| P02 | Functional components, props, children | `P02_ComponentsProps.jsx` | Product cards |
| P03 | Class components and lifecycle methods | `P03_ClassLifecycle.jsx` | Exam countdown |
| P04 | State and events (`useState`, updater function) | `P04_StateEvents.jsx` | Cafe order counter |
| P05 | **Lab 3** – forms and form events with `useState` | `P05_FormsLab3.jsx` | Hackathon registration |
| P06 | **Lab 3** – conditional rendering, lists and keys | `P06_ConditionalListsLab3.jsx` | Placement drive dashboard |
| P07 | `useReducer` | `P07_UseReducerCart.jsx` | Grocery cart with coupons |
| P08 | **Lab 4** – `useEffect` with axios (loading/error, cleanup, debounce) | `P08_UseEffectAxiosLab4.jsx` | Student directory |
| P09 | **Lab 4** – Context API with a reducer | `P09_ContextReducerLab4.jsx` | Food delivery app (login, theme, cart) |
| P10 | `useRef` | `P10_UseRef.jsx` | Online test with timer |
| P11 | `useMemo`, `useCallback`, `React.memo` | `P11_UseMemoUseCallback.jsx` | Search over 20,000 products |
| P12 | **Lab 5** – React Router: nested routes, `useParams`, `useNavigate`, protected route, 404 | `P12_RouterLab5.jsx` | Course portal |
| P13 | Higher-order components | `P13_HigherOrderComponent.jsx` | Admin panel (loading, roles, analytics) |
| P14 | Render props | `P14_RenderProps.jsx` | Data fetcher, FAQ toggle, paginator |
| P15 | Custom hooks | `P15_CustomHooks.jsx` | Job portal (saved jobs, offline status) |
| P16 | Real world: everything together | `P16_ExpenseTracker.jsx` | Hostel expense tracker |

Each component ends with an `OUTPUT` block. It lists the user actions performed, the text on the screen and the browser console. Screenshots are in `react-practicals/screenshots/`. Sample API data is in `react-practicals/public/api/`.

## How to run (VS Code)

1. Install **Node.js LTS** (v20 or newer), then check it with `node -v` and `npm -v`.
2. Recommended VS Code extensions: **ES7+ React/Redux/React-Native snippets**, **Prettier**, **ESLint**. Also add the **React Developer Tools** browser extension.
3. *File > Open Folder…* → open `unit-03-react/react-practicals`.
4. Open a terminal (*Ctrl+`*) and run:
   ```bash
   npm install      # first time only: downloads react, react-router-dom, axios, vite into node_modules
   npm run dev      # starts http://localhost:5173 and opens the browser
   ```
5. Click a practical in the sidebar and press **F12** to see the console. Edit a file, save it, and the page updates instantly.
6. For a production build, run `npm run build` (output goes to `dist/`) and then `npm run preview`.

> In development mode, `<StrictMode>` runs effects twice to catch bugs. Some console lines can therefore appear twice with `npm run dev`. The OUTPUT blocks were recorded from the production build.

### How this project was created (to start your own)
```bash
npm create vite@latest react-practicals -- --template react
cd react-practicals
npm install react-router-dom axios
npm run dev
```
