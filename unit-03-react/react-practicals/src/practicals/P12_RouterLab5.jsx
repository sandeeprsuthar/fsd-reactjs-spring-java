/**
 * P12 (Lab 5) - React Router: an online course portal with several pages.
 * Router API used:
 *   <Routes>/<Route>         map URL paths to components (nested routes + <Outlet/> for a shared layout)
 *   <Link>/<NavLink>         change the URL without reloading the page (NavLink adds an "active" class)
 *   useParams()              read a dynamic segment, e.g. /courses/:courseId
 *   useNavigate()            go to another page from code (after a form submit, a Back button, a redirect)
 *   useSearchParams()        read/write the ?query=string (filters)
 *   useLocation()            the current URL + state passed with navigate(path, { state })
 *   <Navigate>               redirect (protected route); path="*" for a 404 page
 * This practical lives under /p12, so its routes are relative ("courses" = /p12/courses).
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";
import { Link, Navigate, NavLink, Outlet, Route, Routes, useLocation, useNavigate, useParams, useSearchParams } from "react-router-dom";

function useCourses() {
  const [courses, setCourses] = useState(null);
  useEffect(() => { fetch("/api/courses.json").then(r => r.json()).then(setCourses); }, []);
  return courses;
}

function Layout({ user }) {
  const location = useLocation();
  console.log("P12 location:", location.pathname + location.search);
  return (
    <>
      <h1>P12 - Course portal with React Router (Lab 5)</h1>
      <nav className="row card" id="portal-nav">
        <NavLink to="" end>Home</NavLink> | <NavLink to="courses">Courses</NavLink> | <NavLink to="dashboard">My dashboard</NavLink>
        <span className="muted" style={{ marginLeft: "auto" }}>{user ? "Logged in: " + user : "Not logged in"} | URL: <code id="url">{location.pathname + location.search}</code></span>
      </nav>
      <Outlet />                                               {/* child route renders here */}
    </>
  );
}

function Home() {
  return <div className="card">Welcome to DDU Learn. Browse <Link to="courses">all courses</Link>.</div>;
}

function Courses() {
  const courses = useCourses();
  const [params, setParams] = useSearchParams();
  const level = params.get("level") || "All";
  if (!courses) return <p>Loading courses...</p>;
  const list = courses.filter(c => level === "All" || c.level === level);
  return (
    <div className="card">
      <div className="row">
        {["All", "Beginner", "Intermediate"].map(l => (
          <button key={l} id={"lvl-" + l} className={l === level ? "primary" : ""} onClick={() => setParams(l === "All" ? {} : { level: l })}>{l}</button>
        ))}
      </div>
      <ul>{list.map(c => <li key={c.id}><Link to={c.id}>{c.title}</Link> - {c.hours} h ({c.level})</li>)}</ul>
    </div>
  );
}

function CourseDetail() {
  const { courseId } = useParams();                             // from the URL /courses/:courseId
  const courses = useCourses();
  const navigate = useNavigate();
  if (!courses) return <p>Loading...</p>;
  const course = courses.find(c => c.id === courseId);
  if (!course) return <div className="card error">No course with id "{courseId}". <button onClick={() => navigate("..", { relative: "path" })}>Back to courses</button></div>;
  return (
    <div className="card">
      <h2 style={{ marginTop: 0 }}>{course.title}</h2>
      <p>Mentor: {course.mentor} | {course.hours} hours | Topics: {course.topics.join(", ")}</p>
      <div className="row">
        <button id="back" onClick={() => navigate(-1)}>⬅ Back</button>
        <button id="enroll" className="primary" onClick={() => navigate("enroll")}>Enroll now</button>
      </div>
    </div>
  );
}

function Enroll({ user }) {
  const { courseId } = useParams();
  const navigate = useNavigate();
  const [batch, setBatch] = useState("Weekend");
  if (!user) return <Navigate to="../../../login" relative="path" state={{ from: `courses/${courseId}/enroll` }} replace />;
  const submit = e => {
    e.preventDefault();
    navigate("../../../dashboard", { relative: "path", state: { message: `Enrolled in ${courseId} (${batch} batch)` } });
  };
  return (
    <form className="card" onSubmit={submit}>
      <h3 style={{ marginTop: 0 }}>Enroll in {courseId}</h3>
      <select id="batch" value={batch} onChange={e => setBatch(e.target.value)}><option>Weekend</option><option>Evening</option></select>{" "}
      <button id="confirm" className="primary">Confirm</button>
    </form>
  );
}

function Login({ onLogin }) {
  const navigate = useNavigate();
  const { state } = useLocation();
  return (
    <div className="card">
      <p>Please login to continue{state?.from ? ` (you wanted: ${state.from})` : ""}.</p>
      <button id="do-login" className="primary" onClick={() => { onLogin("Sandeep"); navigate("../" + (state?.from || "dashboard"), { relative: "path", replace: true }); }}>Login as Sandeep</button>
    </div>
  );
}

function Dashboard({ user }) {
  const { state } = useLocation();
  if (!user) return <Navigate to="../login" relative="path" state={{ from: "dashboard" }} replace />;   // protected route
  return <div className="card"><h3 style={{ marginTop: 0 }}>Dashboard of {user}</h3><p className="ok" id="dash-msg">{state?.message || "No new messages"}</p></div>;
}

function NotFound() {
  const location = useLocation();
  return <div className="card error">404 - no page at {location.pathname}. <Link to="">Go home</Link></div>;
}

export default function P12_RouterLab5() {
  const [user, setUser] = useState(null);
  return (
    <Routes>
      <Route element={<Layout user={user} />}>
        <Route index element={<Home />} />
        <Route path="courses" element={<Courses />} />
        <Route path="courses/:courseId" element={<CourseDetail />} />
        <Route path="courses/:courseId/enroll" element={<Enroll user={user} />} />
        <Route path="login" element={<Login onLogin={setUser} />} />
        <Route path="dashboard" element={<Dashboard user={user} />} />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p12
Screenshot(s): screenshots/P12_RouterLab5_detail.png, screenshots/P12_RouterLab5_dashboard.png, screenshots/P12_RouterLab5.png
User actions performed: clicked #portal-nav >> text=Courses; clicked #lvl-Intermediate; clicked text=Spring Boot; clicked #enroll; clicked #do-login; selected "Evening" in #batch; clicked #confirm; opened /p12/courses/python; opened /p12/abc
--------------------------------------------------------------------------------
Screen text after the actions:
  P12 - Course portal with React Router (Lab 5)
  Home
  |
  Courses
  |
  My dashboard
  Not logged in | URL: /p12/abc
  404 - no page at /p12/abc. Go home

Browser console:
  P12 location: /p12
  P12 location: /p12/courses
  P12 location: /p12/courses?level=Intermediate
  P12 location: /p12/courses/spring-boot
  P12 location: /p12/courses/spring-boot/enroll
  P12 location: /p12/login
  P12 location: /p12/login
  P12 location: /p12/courses/spring-boot/enroll
  P12 location: /p12/dashboard
  P12 location: /p12/courses/python
  P12 location: /p12/abc
*/
