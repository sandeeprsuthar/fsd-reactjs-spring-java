/**
 * P01 - A complete (mini) full stack application with NO frameworks, to see every layer clearly:
 *
 *   Browser (front-end)          Back-end server (Node.js http)            "Database"
 *   public/index.html + app.js --> REST API /api/courses (GET, POST) --> data/db.json (file)
 *        HTML/CSS/JS    <-- JSON --       routing, validation, logic   <--  read / write
 *
 * In units 3-8 each layer is replaced by a real framework:
 *   front-end -> React + Redux,  back-end -> Spring Boot (+ Spring Security),  database -> MySQL via Hibernate/JPA
 *
 * Run:  node server.js        then open http://localhost:3000   (stop with Ctrl+C)
 * Sample args : 3000
 * Author: sandeeprsuthar
 */
const http = require("http");
const fs = require("fs");
const path = require("path");

const PORT = Number(process.argv[2]) || 3000;
const DB = path.join(__dirname, "data", "db.json");
const PUBLIC = path.join(__dirname, "public");
const TYPES = { ".html": "text/html", ".js": "text/javascript", ".css": "text/css" };

const readDb = () => JSON.parse(fs.readFileSync(DB, "utf8"));           // data-access layer
const writeDb = db => fs.writeFileSync(DB, JSON.stringify(db, null, 2));

function sendJson(res, status, body) {
  res.writeHead(status, { "Content-Type": "application/json" });
  res.end(JSON.stringify(body));
}

const server = http.createServer((req, res) => {
  const started = Date.now();
  res.on("finish", () => console.log(`[server] ${req.method} ${req.url} -> ${res.statusCode} (${Date.now() - started} ms)`));

  // ---- API layer (what Spring Boot @RestController does in unit 7)
  if (req.url === "/api/courses" && req.method === "GET") {
    return sendJson(res, 200, readDb().courses);
  }
  if (req.url === "/api/courses" && req.method === "POST") {
    let body = "";
    req.on("data", chunk => (body += chunk));
    req.on("end", () => {
      let c;
      try { c = JSON.parse(body); } catch { return sendJson(res, 400, { error: "Body must be JSON" }); }
      if (!/^IT\d{3}$/.test(c.code || "") || !c.title || !(c.credits >= 1 && c.credits <= 6))     // validation (service layer)
        return sendJson(res, 400, { error: "code (ITnnn), title and credits 1-6 are required" });
      const db = readDb();
      if (db.courses.some(x => x.code === c.code)) return sendJson(res, 409, { error: c.code + " already exists" });
      const course = { id: Math.max(...db.courses.map(x => x.id)) + 1, code: c.code, title: c.title, credits: c.credits, seats: c.seats || 60, enrolled: 0 };
      db.courses.push(course);
      writeDb(db);
      sendJson(res, 201, course);
    });
    return;
  }
  if (req.url.startsWith("/api/")) return sendJson(res, 404, { error: "No such API: " + req.url });

  // ---- static files (what a web server like Nginx, or Vite in development, does)
  const file = path.join(PUBLIC, req.url === "/" ? "index.html" : path.normalize(req.url).replace(/^([/\\])+/, ""));
  if (!file.startsWith(PUBLIC) || !fs.existsSync(file)) { res.writeHead(404); return res.end("Not found"); }
  res.writeHead(200, { "Content-Type": TYPES[path.extname(file)] || "application/octet-stream" });
  fs.createReadStream(file).pipe(res);
});

server.listen(PORT, () => console.log(`[server] Full stack demo running at http://localhost:${PORT}`));
module.exports = server;

/* =================================== OUTPUT ===================================
Command: node server.js   then open http://localhost:3000
Screenshot: ../screenshots/P01_mini_fullstack.png
User actions: added IT604 Data Mining; added IT601 again (duplicate); added code XYZ (invalid)
--------------------------------------------------------------------------------
Server terminal:
  [server] Full stack demo running at http://localhost:3000
  [server] GET / -> 200 (8 ms)
  [server] GET /app.js -> 200 (1 ms)
  [server] GET /api/courses -> 200 (1 ms)
  [server] POST /api/courses -> 201 (1 ms)
  [server] GET /api/courses -> 200 (0 ms)
  [server] POST /api/courses -> 409 (1 ms)
  [server] POST /api/courses -> 400 (0 ms)

Browser console (F12):
  GET /api/courses -> 200, 3 courses
  POST /api/courses {"code":"IT604","title":"Data Mining","credits":4} -> 201 {"id":4,"code":"IT604","title":"Data Mining","credits":4,"seats":60,"enrolled":0}
  GET /api/courses -> 200, 4 courses
  POST /api/courses {"code":"IT601","title":"Duplicate course","credits":5} -> 409 {"error":"IT601 already exists"}
  POST /api/courses {"code":"XYZ","title":"Bad code","credits":4} -> 400 {"error":"code (ITnnn), title and credits 1-6 are required"}
*/
