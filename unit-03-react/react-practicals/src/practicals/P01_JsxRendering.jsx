/**
 * P01 - JSX and rendering: a student ID card.
 * Concepts: JSX is JavaScript (compiled to React.createElement / jsx() calls), {expressions},
 * attributes (className, htmlFor, style objects), fragments <>...</>, arrays rendered as children,
 * and that React re-renders only what changed.
 * Author: sandeeprsuthar
 */
const student = { name: "Sandeep Suthar", enrollment: "22IT001", branch: "Information Technology", semester: 6, cgpa: 8.756, skills: ["Java", "React", "Spring Boot"] };

function initials(name) {
  return name.split(" ").map(w => w[0]).join("");
}

export default function P01_JsxRendering() {
  const today = new Date(2026, 11, 13);                       // fixed date so the output is repeatable
  const validTill = new Date(today.getFullYear() + 1, 5, 30);
  const avatarStyle = { width: 64, height: 64, borderRadius: "50%", background: "#2563eb", color: "#fff", display: "grid", placeItems: "center", fontSize: 24 };

  console.log("P01 render: JSX element type =", typeof (<p />), "| props of <p className='x'/> =", JSON.stringify((<p className="x" />).props));

  return (
    <>
      <h1>P01 - JSX and rendering</h1>
      <div className="card" style={{ maxWidth: 420 }}>
        <div className="row">
          <div style={avatarStyle}>{initials(student.name)}</div>
          <div>
            <h2 style={{ margin: 0 }}>{student.name}</h2>
            <span className="badge">{student.enrollment}</span>
          </div>
        </div>
        <p>{student.branch} - Semester {student.semester}</p>
        <p>CGPA: <strong>{student.cgpa.toFixed(2)}</strong> {student.cgpa >= 8 ? "(Distinction)" : ""}</p>
        <p>Skills: {student.skills.join(", ")} ({student.skills.length} skills)</p>
        <p className="muted">Issued {today.toDateString()} - valid till {validTill.toLocaleDateString("en-IN")}</p>
        <label htmlFor="sign">Signature</label>
        <input id="sign" defaultValue="sandeeprsuthar" readOnly />
      </div>
      <p className="muted">{/* comments in JSX go inside braces */}2 + 3 = {2 + 3} | Boolean/null/undefined render nothing: [{true}{null}{undefined}]</p>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p01
Screenshot(s): screenshots/P01_JsxRendering.png
--------------------------------------------------------------------------------
Screen text after the actions:
  P01 - JSX and rendering
  SS
  Sandeep Suthar
  22IT001
  Information Technology - Semester 6
  CGPA: 8.76 (Distinction)
  Skills: Java, React, Spring Boot (3 skills)
  Issued Sun Dec 13 2026 - valid till 30/6/2027
  Signature
  2 + 3 = 5 | Boolean/null/undefined render nothing: []

Browser console:
  P01 render: JSX element type = object | props of <p className='x'/> = {"className":"x"}
*/
