/**
 * P15 - Custom hooks: reusable stateful logic for a job portal.
 * A custom hook is a normal function whose name starts with "use" and which calls other hooks.
 *   useLocalStorage(key, initial)  state that survives a page refresh (saved jobs)
 *   useFetch(url)                  { data, loading, error } for any URL
 *   useDebounce(value, ms)         wait until the user stops typing
 *   useOnlineStatus()              listens to browser online/offline events
 *   useToggle(initial)             tiny on/off helper
 * Author: sandeeprsuthar
 */
import { useCallback, useEffect, useState } from "react";

export function useLocalStorage(key, initial) {
  const [value, setValue] = useState(() => {
    try { const saved = localStorage.getItem(key); return saved !== null ? JSON.parse(saved) : initial; } catch { return initial; }
  });
  useEffect(() => { try { localStorage.setItem(key, JSON.stringify(value)); } catch { /* storage may be blocked */ } }, [key, value]);
  return [value, setValue];
}

export function useFetch(url) {
  const [state, setState] = useState({ data: null, loading: true, error: null });
  useEffect(() => {
    let cancelled = false;
    setState(s => ({ ...s, loading: true }));
    fetch(url).then(r => (r.ok ? r.json() : Promise.reject(new Error("HTTP " + r.status))))
      .then(data => !cancelled && setState({ data, loading: false, error: null }))
      .catch(e => !cancelled && setState({ data: null, loading: false, error: e.message }));
    return () => { cancelled = true; };
  }, [url]);
  return state;
}

export function useDebounce(value, ms = 300) {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => { const t = setTimeout(() => setDebounced(value), ms); return () => clearTimeout(t); }, [value, ms]);
  return debounced;
}

export function useOnlineStatus() {
  const [online, setOnline] = useState(navigator.onLine);
  useEffect(() => {
    const up = () => setOnline(true), down = () => setOnline(false);
    window.addEventListener("online", up); window.addEventListener("offline", down);
    return () => { window.removeEventListener("online", up); window.removeEventListener("offline", down); };
  }, []);
  return online;
}

export function useToggle(initial = false) {
  const [on, setOn] = useState(initial);
  return [on, useCallback(() => setOn(o => !o), [])];
}

const JOBS = [
  { id: "J1", title: "React Developer Intern", company: "Infocus Tech", city: "Ahmedabad" },
  { id: "J2", title: "Java Spring Boot Trainee", company: "TCS", city: "Gandhinagar" },
  { id: "J3", title: "Full Stack Developer", company: "Crest Data", city: "Ahmedabad" },
  { id: "J4", title: "QA Engineer", company: "Zydus", city: "Vadodara" }
];

export default function P15_CustomHooks() {
  const [saved, setSaved] = useLocalStorage("p15-saved-jobs", []);
  const [search, setSearch] = useState("");
  const q = useDebounce(search, 300);
  const online = useOnlineStatus();
  const [compact, toggleCompact] = useToggle(false);
  const { data: students, loading } = useFetch("/api/students.json");

  const jobs = JOBS.filter(j => (j.title + j.company + j.city).toLowerCase().includes(q.toLowerCase()));
  useEffect(() => { console.log(`P15 useDebounce -> search for "${q}" gives ${jobs.length} job(s)`); }, [q, jobs.length]);
  useEffect(() => { console.log("P15 useLocalStorage saved jobs:", JSON.stringify(saved)); }, [saved]);
  useEffect(() => { console.log("P15 useOnlineStatus:", online ? "online" : "OFFLINE"); }, [online]);

  return (
    <>
      <h1>P15 - Custom hooks: job portal</h1>
      <p id="online" className={online ? "ok" : "error"}>{online ? "● Online" : "● Offline - showing saved jobs only"}</p>
      <div className="row">
        <input id="search" placeholder="Search jobs" value={search} onChange={e => setSearch(e.target.value)} />
        <button id="compact" onClick={toggleCompact}>{compact ? "Detailed view" : "Compact view"}</button>
        <span className="badge" id="saved">Saved: {saved.length}</span>
      </div>
      {jobs.map(j => (
        <div className="card" key={j.id}>
          <strong>{j.title}</strong>{!compact && <span className="muted"> - {j.company}, {j.city}</span>}{" "}
          <button id={"save-" + j.id} onClick={() => setSaved(s => (s.includes(j.id) ? s.filter(x => x !== j.id) : [...s, j.id]))}>{saved.includes(j.id) ? "★ Saved" : "☆ Save"}</button>
        </div>
      ))}
      <p className="muted" id="applicants">{loading ? "Loading applicants..." : `${students.length} students from DDU have viewed these jobs (useFetch)`}</p>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p15
Screenshot(s): screenshots/P15_CustomHooks.png
User actions performed: clicked #save-J2; clicked #save-J3; typed "ahmedabad" in #search; clicked #compact; refreshed the page; switched the browser offline
--------------------------------------------------------------------------------
Screen text after the actions:
  P15 - Custom hooks: job portal
  ● Offline - showing saved jobs only
  Compact view
  Saved: 2
  React Developer Intern - Infocus Tech, Ahmedabad ☆ Save
  Java Spring Boot Trainee - TCS, Gandhinagar ★ Saved
  Full Stack Developer - Crest Data, Ahmedabad ★ Saved
  QA Engineer - Zydus, Vadodara ☆ Save
  6 students from DDU have viewed these jobs (useFetch)

Browser console:
  P15 useDebounce -> search for "" gives 4 job(s)
  P15 useLocalStorage saved jobs: []
  P15 useOnlineStatus: online
  P15 useLocalStorage saved jobs: ["J2"]
  P15 useLocalStorage saved jobs: ["J2","J3"]
  P15 useDebounce -> search for "ahmedabad" gives 2 job(s)
  P15 useDebounce -> search for "" gives 4 job(s)
  P15 useLocalStorage saved jobs: ["J2","J3"]
  P15 useOnlineStatus: online
  P15 useOnlineStatus: OFFLINE
*/
