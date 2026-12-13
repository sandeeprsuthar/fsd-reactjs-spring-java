/**
 * P13 - Higher-order components (HoC): reusable "wrappers" for an admin panel.
 * A HoC is a function that takes a component and returns a NEW component with extra behaviour:
 *   const Enhanced = withSomething(Original)
 * Real-world uses: show a spinner while loading, block pages for users without a role, log analytics.
 * (Hooks have replaced many HoCs, but they are still common in older code and libraries, e.g. Redux connect().)
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";

// HoC 1: shows "Loading..." until the isLoading prop becomes false
function withLoading(Component) {
  function WithLoading({ isLoading, ...rest }) {
    return isLoading ? <p className="muted">⏳ Loading {Component.name}...</p> : <Component {...rest} />;
  }
  WithLoading.displayName = `withLoading(${Component.name})`;
  return WithLoading;
}

// HoC 2: only users having the given role may see the component
function withRole(role) {
  return function (Component) {
    return function WithRole({ user, ...rest }) {
      if (!user) return <p className="error">🔒 Please login to view {Component.name}</p>;
      if (!user.roles.includes(role)) return <p className="error">⛔ {user.name} needs role {role} to view {Component.name}</p>;
      return <Component user={user} {...rest} />;
    };
  };
}

// HoC 3: logs when the wrapped component is shown (like page-view analytics)
function withAnalytics(Component) {
  return function WithAnalytics(props) {
    useEffect(() => { console.log(`P13 analytics: ${Component.displayName || Component.name} viewed`); }, []);
    return <Component {...props} />;
  };
}

// ----- plain components, unaware of loading / security / analytics
function SalesReport({ sales }) {
  return <ul>{sales.map(s => <li key={s.month}>{s.month}: Rs. {s.amount.toLocaleString("en-IN")}</li>)}</ul>;
}
function UserManagement({ user }) {
  return <p className="ok">Welcome {user.name}: you can add, block and delete users.</p>;
}

const SalesReportWithLoading = withAnalytics(withLoading(SalesReport));      // HoCs can be stacked
const AdminOnlyUsers = withRole("ADMIN")(UserManagement);

const USERS = { none: null, priya: { name: "Priya", roles: ["USER"] }, sandeep: { name: "Sandeep", roles: ["USER", "ADMIN"] } };

export default function P13_HigherOrderComponent() {
  const [loading, setLoading] = useState(true);
  const [who, setWho] = useState("none");
  useEffect(() => { const t = setTimeout(() => setLoading(false), 600); return () => clearTimeout(t); }, []);
  const sales = [{ month: "Oct", amount: 125000 }, { month: "Nov", amount: 182500 }, { month: "Dec", amount: 240000 }];
  console.log(`P13 render: loading=${loading} user=${who} | wrapper name: ${SalesReportWithLoading.name}`);
  return (
    <>
      <h1>P13 - Higher-order components</h1>
      <div className="card"><h3 style={{ marginTop: 0 }}>Sales report</h3><SalesReportWithLoading isLoading={loading} sales={sales} /></div>
      <div className="card">
        <h3 style={{ marginTop: 0 }}>User management</h3>
        <div className="row">
          {Object.keys(USERS).map(k => <button key={k} id={"as-" + k} className={who === k ? "primary" : ""} onClick={() => setWho(k)}>{k === "none" ? "Logged out" : "Login as " + USERS[k].name}</button>)}
        </div>
        <div id="admin"><AdminOnlyUsers user={USERS[who]} /></div>
      </div>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p13
Screenshot(s): screenshots/P13_HigherOrderComponent_loading.png, screenshots/P13_HigherOrderComponent.png
User actions performed: clicked #as-priya; clicked #as-sandeep
--------------------------------------------------------------------------------
Screen text after the actions:
  P13 - Higher-order components
  Sales report
  Oct: Rs. 1,25,000
  Nov: Rs. 1,82,500
  Dec: Rs. 2,40,000
  User management
  Logged out
  Login as Priya
  Login as Sandeep
  Welcome Sandeep: you can add, block and delete users.

Browser console:
  P13 render: loading=true user=none | wrapper name: WithAnalytics
  P13 analytics: withLoading(SalesReport) viewed
  P13 render: loading=false user=none | wrapper name: WithAnalytics
  P13 render: loading=false user=priya | wrapper name: WithAnalytics
  P13 render: loading=false user=sandeep | wrapper name: WithAnalytics
*/
