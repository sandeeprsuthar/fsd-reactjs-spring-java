/**
 * P06 (Lab 3) - Conditional rendering and lists with keys: a campus placement drive dashboard.
 * Conditional rendering: if/early return, ternary ? :, logical &&, object lookup (instead of switch), null to hide.
 * Lists: map() to elements, a stable unique "key" (id, never the array index for editable lists),
 * filter + sort before map, empty-state message, grouping.
 * Author: sandeeprsuthar
 */
import { useState } from "react";

const CANDIDATES = [
  { id: 101, name: "Sandeep Suthar", branch: "IT", cgpa: 8.75, status: "selected", company: "TCS Digital", pkg: 7.0 },
  { id: 102, name: "Priya Shah", branch: "IT", cgpa: 9.10, status: "selected", company: "Infosys SP", pkg: 9.5 },
  { id: 103, name: "Rahul Patel", branch: "CE", cgpa: 6.40, status: "rejected" },
  { id: 104, name: "Kavya Joshi", branch: "IT", cgpa: 8.05, status: "interview" },
  { id: 105, name: "Mehul Desai", branch: "EC", cgpa: 7.20, status: "aptitude" },
  { id: 106, name: "Ananya Rao", branch: "CE", cgpa: 9.45, status: "selected", company: "Amazon", pkg: 28.0 }
];

const STATUS_UI = {                                             // lookup table instead of a long if/else
  selected: { text: "Selected", color: "#16a34a" },
  interview: { text: "Interview round", color: "#2563eb" },
  aptitude: { text: "Aptitude cleared", color: "#9333ea" },
  rejected: { text: "Not selected", color: "#dc2626" }
};

function StatusBadge({ status }) {
  const ui = STATUS_UI[status];
  if (!ui) return null;                                        // early return: render nothing
  return <span className="badge" style={{ background: ui.color, color: "#fff" }}>{ui.text}</span>;
}

function Offer({ c }) {
  return c.status === "selected"                               // ternary
    ? <span>{c.company} - {c.pkg} LPA {c.pkg >= 20 && <strong>🏆 Dream offer</strong>}</span>  // &&
    : <span className="muted">-</span>;
}

export default function P06_ConditionalListsLab3() {
  const [branch, setBranch] = useState("ALL");
  const [onlySelected, setOnlySelected] = useState(false);
  const [sortBy, setSortBy] = useState("cgpa");
  const [loggedIn, setLoggedIn] = useState(false);

  if (!loggedIn) {                                             // if statement before return
    return (
      <>
        <h1>P06 - Placement drive (Lab 3)</h1>
        <div className="card">Placement data is visible to the T&P cell only. <button id="login" className="primary" onClick={() => setLoggedIn(true)}>Login as T&P officer</button></div>
      </>
    );
  }

  const rows = CANDIDATES
    .filter(c => branch === "ALL" || c.branch === branch)
    .filter(c => !onlySelected || c.status === "selected")
    .sort((a, b) => (sortBy === "name" ? a.name.localeCompare(b.name) : b[sortBy] - a[sortBy]));

  const byBranch = CANDIDATES.reduce((g, c) => ({ ...g, [c.branch]: [...(g[c.branch] || []), c.name.split(" ")[0]] }), {});
  const selected = CANDIDATES.filter(c => c.status === "selected");
  console.log(`P06 render: branch=${branch} onlySelected=${onlySelected} sort=${sortBy} -> ${rows.map(r => r.id).join(",") || "none"}`);

  return (
    <>
      <h1>P06 - Placement drive (Lab 3)</h1>
      <div className="row">
        <select id="branch" value={branch} onChange={e => setBranch(e.target.value)}>
          {["ALL", "IT", "CE", "EC", "ME"].map(b => <option key={b}>{b}</option>)}
        </select>
        <select id="sort" value={sortBy} onChange={e => setSortBy(e.target.value)}>
          <option value="cgpa">Sort by CGPA</option><option value="name">Sort by name</option>
        </select>
        <label style={{ fontWeight: 400 }}><input id="only" type="checkbox" checked={onlySelected} onChange={e => setOnlySelected(e.target.checked)} /> Selected only</label>
        <span className="badge">{selected.length} offers, highest {Math.max(...selected.map(s => s.pkg))} LPA</span>
      </div>
      {rows.length === 0 ? (
        <p className="card" id="empty">No candidates match these filters.</p>
      ) : (
        <table style={{ marginTop: 10 }}>
          <thead><tr><th>#</th><th>Name</th><th>Branch</th><th>CGPA</th><th>Status</th><th>Offer</th></tr></thead>
          <tbody>
            {rows.map((c, i) => (
              <tr key={c.id}>
                <td>{i + 1}</td><td>{c.name}</td><td>{c.branch}</td><td>{c.cgpa.toFixed(2)}</td>
                <td><StatusBadge status={c.status} /></td><td><Offer c={c} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <h3>Grouped by branch</h3>
      <ul>{Object.entries(byBranch).map(([b, names]) => <li key={b}><strong>{b}</strong>: {names.join(", ")}</li>)}</ul>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p06
Screenshot(s): screenshots/P06_ConditionalListsLab3_all.png, screenshots/P06_ConditionalListsLab3.png
User actions performed: clicked #login; selected "IT" in #branch; clicked #only; selected "name" in #sort; selected "EC" in #branch
--------------------------------------------------------------------------------
Screen text after the actions:
  P06 - Placement drive (Lab 3)
  ALL
  IT
  CE
  EC
  ME
  Sort by CGPA
  Sort by name
   Selected only
  3 offers, highest 28 LPA
  No candidates match these filters.
  Grouped by branch
  IT: Sandeep, Priya, Kavya
  CE: Rahul, Ananya
  EC: Mehul

Browser console:
  P06 render: branch=ALL onlySelected=false sort=cgpa -> 106,102,101,104,105,103
  P06 render: branch=IT onlySelected=false sort=cgpa -> 102,101,104
  P06 render: branch=IT onlySelected=true sort=cgpa -> 102,101
  P06 render: branch=IT onlySelected=true sort=name -> 102,101
  P06 render: branch=EC onlySelected=true sort=name -> none
*/
