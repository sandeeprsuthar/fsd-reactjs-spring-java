/**
 * P14 - Render props: share logic, let the caller decide the UI.
 * A component with a render prop receives a FUNCTION (render={...} or children as a function)
 * and calls it with its data. The component owns the logic; the caller owns the markup.
 * Real-world examples here:
 *   <DataFetcher>  loads JSON and gives { data, loading, error } -> shown as a table OR as cards
 *   <Toggle>       open/close logic -> used for an FAQ accordion and a password "show" button
 *   <Paginator>    page logic -> used for a student list
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";

function DataFetcher({ url, render }) {
  const [state, setState] = useState({ data: null, loading: true, error: null });
  useEffect(() => {
    fetch(url).then(r => (r.ok ? r.json() : Promise.reject(new Error("HTTP " + r.status))))
      .then(data => setState({ data, loading: false, error: null }))
      .catch(error => setState({ data: null, loading: false, error: error.message }));
  }, [url]);
  return render(state);
}

function Toggle({ initial = false, children }) {
  const [on, setOn] = useState(initial);
  return children({ on, toggle: () => setOn(o => !o) });      // children used as a function
}

function Paginator({ items, perPage, children }) {
  const [page, setPage] = useState(1);
  const pages = Math.ceil(items.length / perPage);
  const slice = items.slice((page - 1) * perPage, page * perPage);
  return children({ slice, page, pages, next: () => setPage(p => Math.min(pages, p + 1)), prev: () => setPage(p => Math.max(1, p - 1)) });
}

const FAQ = [
  { q: "Is the course free?", a: "Yes, for all DDU students." },
  { q: "Do I get a certificate?", a: "Yes, after the final project." }
];

export default function P14_RenderProps() {
  return (
    <>
      <h1>P14 - Render props</h1>
      <div className="card">
        <h3 style={{ marginTop: 0 }}>Same DataFetcher, two different UIs</h3>
        <DataFetcher url="/api/courses.json" render={({ data, loading }) =>
          loading ? <p>Loading...</p> : <table id="as-table"><tbody>{data.map(c => <tr key={c.id}><td>{c.title}</td><td>{c.hours} h</td></tr>)}</tbody></table>} />
        <DataFetcher url="/api/courses.json" render={({ data, loading }) =>
          loading ? <p>Loading...</p> : <div className="row" id="as-badges">{data.map(c => <span key={c.id} className="badge">{c.title} · {c.level}</span>)}</div>} />
      </div>

      <div className="card">
        <h3 style={{ marginTop: 0 }}>Toggle: FAQ and password field</h3>
        {FAQ.map((f, i) => (
          <Toggle key={f.q}>
            {({ on, toggle }) => (
              <div><button id={"faq" + i} onClick={toggle}>{on ? "▼" : "▶"} {f.q}</button>{on && <p style={{ margin: "4px 0 8px 20px" }}>{f.a}</p>}</div>
            )}
          </Toggle>
        ))}
        <Toggle>
          {({ on, toggle }) => (
            <p><input id="pwd" type={on ? "text" : "password"} defaultValue="Java@2026" readOnly /> <button id="show" onClick={toggle}>{on ? "Hide" : "Show"}</button></p>
          )}
        </Toggle>
      </div>

      <div className="card">
        <h3 style={{ marginTop: 0 }}>Paginator</h3>
        <DataFetcher url="/api/students.json" render={({ data }) => data && (
          <Paginator items={data} perPage={2}>
            {({ slice, page, pages, next, prev }) => (
              <>
                <ol start={(page - 1) * 2 + 1} id="page-list">{slice.map(s => <li key={s.id}>{s.name} ({s.branch})</li>)}</ol>
                <button onClick={prev} disabled={page === 1}>Prev</button> <span id="page">Page {page} of {pages}</span> <button id="next" onClick={next} disabled={page === pages}>Next</button>
              </>
            )}
          </Paginator>
        )} />
      </div>
      <DataFetcher url="/api/nothing.json" render={({ error, loading }) => {
        if (!loading) console.log("P14 DataFetcher for a missing file ->", error ? "error: " + error : "loaded");
        return null;
      }} />
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p14
Screenshot(s): screenshots/P14_RenderProps.png
User actions performed: clicked #faq0; clicked #show; clicked #next; clicked #next
--------------------------------------------------------------------------------
Screen text after the actions:
  P14 - Render props
  Same DataFetcher, two different UIs
  React.js	30 h
  Spring Boot	36 h
  Hibernate ORM	20 h
  React.js · Beginner
  Spring Boot · Intermediate
  Hibernate ORM · Intermediate
  Toggle: FAQ and password field
  ▼ Is the course free?
  Yes, for all DDU students.
  ▶ Do I get a certificate?
   Hide
  Paginator
  Mehul Desai (EC)
  Ananya Rao (CE)
  Prev Page 3 of 3 Next

Browser console:
  P14 DataFetcher for a missing file -> error: Unexpected token '<', "<!DOCTYPE "... is not valid JSON
*/
