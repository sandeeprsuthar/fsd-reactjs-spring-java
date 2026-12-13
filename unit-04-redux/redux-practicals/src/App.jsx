/**
 * Layout: sidebar with every practical + the selected practical on the right.
 * Author: sandeeprsuthar
 */
import { NavLink, Route, Routes } from "react-router-dom";
import { practicals } from "./practicalList.js";

function Home() {
  return (
    <section>
      <h1>Redux practicals</h1>
      <p>Pick a practical from the left. P01 and P02 are Node scripts (npm run p01, npm run p02). P03-P07 run here.</p>
      <p>Author: sandeeprsuthar</p>
    </section>
  );
}

export default function App() {
  return (
    <div className="layout">
      <nav className="sidebar">
        <h2>Unit 4 - Redux</h2>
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
