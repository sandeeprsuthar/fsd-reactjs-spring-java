/**
 * P08 (Lab 4) - useEffect with axios: a student directory that loads data from a REST API.
 * The API here is the static file public/api/students.json; in the capstone (unit 9) the same code calls Spring Boot.
 * Concepts:
 *   useEffect(fn, [])      -> run once after the first render (load data)
 *   useEffect(fn, [dep])   -> run again when dep changes (search, branch filter)
 *   cleanup function       -> cancel the old request (AbortController) / clear timers
 *   loading / error / data states, axios GET with params, axios error handling, document.title side effect
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";
import axios from "axios";

const api = axios.create({ baseURL: "/api", timeout: 5000 });

export default function P08_UseEffectAxiosLab4() {
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [branch, setBranch] = useState("ALL");
  const [url, setUrl] = useState("/students.json");
  const [query, setQuery] = useState("");
  const [debounced, setDebounced] = useState("");

  useEffect(() => {                                            // load data whenever the URL changes
    const controller = new AbortController();
    setLoading(true);
    setError("");
    api.get(url, { signal: controller.signal })
      .then(res => {
        // a dev server may answer an unknown URL with index.html (status 200), so check the data type too
        if (!Array.isArray(res.data)) throw new Error(`Expected a JSON array from /api${url} but got ${typeof res.data}`);
        console.log(`P08 GET /api${url} -> ${res.status}, ${res.data.length} students`);
        setStudents(res.data);
      })
      .catch(err => {
        if (axios.isCancel(err)) return;
        const msg = err.response ? `Server answered ${err.response.status} for /api${url}` : err.message;
        console.log("P08 axios error:", msg);
        setError(msg);
        setStudents([]);
      })
      .finally(() => setLoading(false));
    return () => controller.abort();                           // cleanup: cancel if url changes quickly / unmount
  }, [url]);

  useEffect(() => {                                            // debounce: wait 300 ms after typing stops
    const t = setTimeout(() => setDebounced(query), 300);
    return () => clearTimeout(t);
  }, [query]);

  const visible = students
    .filter(s => branch === "ALL" || s.branch === branch)
    .filter(s => s.name.toLowerCase().includes(debounced.toLowerCase()));

  useEffect(() => {                                            // side effect on the browser tab title
    document.title = `${visible.length} students | P08`;
    if (!loading) console.log(`P08 effect [branch=${branch}, search="${debounced}"] -> ${visible.length} shown`);
  }, [branch, debounced, loading, visible.length]);

  return (
    <>
      <h1>P08 - Student directory with useEffect + axios (Lab 4)</h1>
      <div className="row">
        <input id="search" placeholder="Search name" value={query} onChange={e => setQuery(e.target.value)} />
        <select id="branch" value={branch} onChange={e => setBranch(e.target.value)}>
          <option>ALL</option><option>IT</option><option>CE</option><option>EC</option>
        </select>
        <button id="broken" onClick={() => setUrl("/missing.json")}>Call a wrong URL</button>
        <button id="reload" onClick={() => setUrl("/students.json")}>Reload</button>
      </div>
      {loading && <p id="status">Loading...</p>}
      {error && <p className="error" id="status">Could not load students: {error}</p>}
      {!loading && !error && (
        <table style={{ marginTop: 10 }} id="table">
          <thead><tr><th>Enrollment</th><th>Name</th><th>Branch</th><th>CGPA</th><th>City</th></tr></thead>
          <tbody>
            {visible.map(s => <tr key={s.id}><td>{s.enrollment}</td><td>{s.name}</td><td>{s.branch}</td><td>{s.cgpa.toFixed(2)}</td><td>{s.city}</td></tr>)}
          </tbody>
        </table>
      )}
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p08
Screenshot(s): screenshots/P08_UseEffectAxiosLab4_loaded.png, screenshots/P08_UseEffectAxiosLab4_error.png, screenshots/P08_UseEffectAxiosLab4.png
User actions performed: selected "IT" in #branch; typed "ka" in #search; clicked #broken; clicked #reload
--------------------------------------------------------------------------------
Screen text after the actions:
  P08 - Student directory with useEffect + axios (Lab 4)
  ALL
  IT
  CE
  EC
  Call a wrong URL
  Reload
  Enrollment	Name	Branch	CGPA	City
  22IT004	Kavya Joshi	IT	8.05	Ahmedabad

Browser console:
  P08 GET /api/students.json -> 200, 6 students
  P08 effect [branch=ALL, search=""] -> 6 shown
  P08 effect [branch=IT, search=""] -> 3 shown
  P08 effect [branch=IT, search="ka"] -> 1 shown
  P08 axios error: Expected a JSON array from /api/missing.json but got string
  P08 effect [branch=IT, search="ka"] -> 0 shown
  P08 GET /api/students.json -> 200, 6 students
  P08 effect [branch=IT, search="ka"] -> 1 shown
*/
