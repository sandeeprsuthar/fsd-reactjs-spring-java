/**
 * P01 front-end logic: calls the back-end API with fetch and updates the page (the same job React does in unit 3).
 * Author: sandeeprsuthar
 */
async function loadCourses() {
  const res = await fetch("/api/courses");
  const courses = await res.json();
  console.log(`GET /api/courses -> ${res.status}, ${courses.length} courses`);
  document.getElementById("rows").innerHTML = courses.map(c =>
    `<tr><td>${c.code}</td><td>${c.title}</td><td>${c.credits}</td>
     <td class="${c.enrolled >= c.seats ? "full" : ""}">${c.enrolled}/${c.seats}${c.enrolled >= c.seats ? " FULL" : ""}</td></tr>`).join("");
}

document.getElementById("form").addEventListener("submit", async e => {
  e.preventDefault();
  const course = { code: code.value.trim().toUpperCase(), title: title.value.trim(), credits: Number(credits.value) };
  const res = await fetch("/api/courses", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(course) });
  const data = await res.json();
  console.log(`POST /api/courses ${JSON.stringify(course)} -> ${res.status} ${JSON.stringify(data)}`);
  document.getElementById("msg").textContent = res.ok ? `Saved ${data.code} with id ${data.id}` : "Error: " + data.error;
  document.getElementById("msg").style.color = res.ok ? "green" : "crimson";
  if (res.ok) { e.target.reset(); loadCourses(); }
});

loadCourses();
