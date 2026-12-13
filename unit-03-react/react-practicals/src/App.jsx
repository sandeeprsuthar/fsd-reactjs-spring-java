/**
 * Layout: sidebar with every practical + the selected practical on the right.
 * Author: sandeeprsuthar
 */
import { NavLink, Route, Routes } from "react-router-dom";
import { practicals } from "./practicalList.js";

function Home() {
  return (
    <section>
      <h1>React practicals</h1>
      <p>Pick a practical from the left. Each one is a small real-world screen built with one React concept.</p>
      <p>Author: sandeeprsuthar</p>
    </section>
  );
}

export default function App() {
  return (
    <div className="layout">
      <nav className="sidebar">
        <h2>Unit 3 - React</h2>
        {practicals.map(p => (
          <NavLink key={p.path} to={"/" + p.path}>{p.title}</NavLink>
        ))}
      </nav>
      <main className="content" id="practical">
        <Routes>
          <Route path="/" element={<Home />} />
          {practicals.map(p => (
            <Route key={p.path} path={"/" + p.path + "/*"} element={<p.component />} />
          ))}
          <Route path="*" element={<h2>Page not found</h2>} />
        </Routes>
      </main>
    </div>
  );
}
