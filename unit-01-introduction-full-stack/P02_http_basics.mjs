/**
 * P02 - How the front-end and back-end talk: HTTP requests and responses.
 * Starts a tiny local API server, then calls it like a browser/React app would, printing:
 *   - HTTP methods: GET (read), POST (create), PUT (replace), PATCH (update part), DELETE (remove)
 *   - status codes: 200 OK, 201 Created, 204 No Content, 400 Bad Request, 401 Unauthorized, 404 Not Found, 500 Server Error
 *   - headers: Content-Type, Authorization, custom headers; request and response bodies in JSON
 * These are exactly the requests you will later send to Spring Boot with Postman and axios.
 *
 * Run: node P02_http_basics.mjs
 * Author: sandeeprsuthar
 */
import http from "node:http";

const users = new Map([[1, { id: 1, name: "Sandeep", role: "ADMIN" }], [2, { id: 2, name: "Priya", role: "USER" }]]);

const server = http.createServer(async (req, res) => {
  const body = await new Promise(r => { let b = ""; req.on("data", c => (b += c)); req.on("end", () => r(b)); });
  const send = (status, data, headers = {}) => {
    res.writeHead(status, { "Content-Type": "application/json", "X-Powered-By": "sandeeprsuthar-demo", ...headers });
    res.end(data === undefined ? "" : JSON.stringify(data));
  };
  const id = Number(req.url.split("/")[3]);
  if (req.url.startsWith("/api/admin")) return req.headers.authorization === "Bearer secret-token" ? send(200, { secret: "server stats" }) : send(401, { error: "Login required" }, { "WWW-Authenticate": "Bearer" });
  if (req.url === "/api/crash") return send(500, { error: "Something broke on the server" });
  if (!req.url.startsWith("/api/users")) return send(404, { error: "Not found" });
  switch (req.method) {
    case "GET": return id ? (users.has(id) ? send(200, users.get(id)) : send(404, { error: `User ${id} not found` })) : send(200, [...users.values()]);
    case "POST": {
      const u = JSON.parse(body || "{}");
      if (!u.name) return send(400, { error: "name is required" });
      const created = { id: users.size + 1, name: u.name, role: u.role || "USER" };
      users.set(created.id, created);
      return send(201, created, { Location: `/api/users/${created.id}` });
    }
    case "PUT": users.set(id, { id, ...JSON.parse(body) }); return send(200, users.get(id));
    case "PATCH": users.set(id, { ...users.get(id), ...JSON.parse(body) }); return send(200, users.get(id));
    case "DELETE": return users.delete(id) ? send(204) : send(404, { error: `User ${id} not found` });
    default: return send(405, { error: "Method not allowed" });
  }
});

await new Promise(r => server.listen(0, "127.0.0.1", r));
const base = `http://127.0.0.1:${server.address().port}`;

async function call(method, path, data, headers = {}) {
  const res = await fetch(base + path, {
    method,
    headers: { ...(data ? { "Content-Type": "application/json" } : {}), ...headers },
    body: data ? JSON.stringify(data) : undefined
  });
  const text = await res.text();
  const extra = ["location", "www-authenticate"].filter(h => res.headers.get(h)).map(h => ` ${h}: ${res.headers.get(h)}`).join(",");
  console.log(`${method.padEnd(6)} ${path.padEnd(16)} ${data ? JSON.stringify(data).padEnd(32) : "".padEnd(32)} -> ${res.status} ${res.statusText}${extra ? " |" + extra : ""}`);
  if (text) console.log(" ".repeat(25) + "body: " + text);
}

console.log("Method Path             Request body                        Response");
await call("GET", "/api/users");
await call("GET", "/api/users/2");
await call("GET", "/api/users/9");
await call("POST", "/api/users", { name: "Rahul", role: "USER" });
await call("POST", "/api/users", { role: "USER" });
await call("PUT", "/api/users/3", { name: "Rahul Patel", role: "USER" });
await call("PATCH", "/api/users/3", { role: "ADMIN" });
await call("DELETE", "/api/users/2");
await call("DELETE", "/api/users/2");
await call("GET", "/api/admin");
await call("GET", "/api/admin", null, { Authorization: "Bearer secret-token" });
await call("GET", "/api/crash");
const head = await fetch(base + "/api/users");
console.log("\nResponse headers of GET /api/users:", ["content-type", "x-powered-by"].map(h => `${h}=${head.headers.get(h)}`).join(", "));
server.close();

/*
=================================== OUTPUT ===================================
Command: node P02_http_basics.mjs
--------------------------------------------------------------------------------
Method Path             Request body                        Response
GET    /api/users                                        -> 200 OK
                         body: [{"id":1,"name":"Sandeep","role":"ADMIN"},{"id":2,"name":"Priya","role":"USER"}]
GET    /api/users/2                                      -> 200 OK
                         body: {"id":2,"name":"Priya","role":"USER"}
GET    /api/users/9                                      -> 404 Not Found
                         body: {"error":"User 9 not found"}
POST   /api/users       {"name":"Rahul","role":"USER"}   -> 201 Created | location: /api/users/3
                         body: {"id":3,"name":"Rahul","role":"USER"}
POST   /api/users       {"role":"USER"}                  -> 400 Bad Request
                         body: {"error":"name is required"}
PUT    /api/users/3     {"name":"Rahul Patel","role":"USER"} -> 200 OK
                         body: {"id":3,"name":"Rahul Patel","role":"USER"}
PATCH  /api/users/3     {"role":"ADMIN"}                 -> 200 OK
                         body: {"id":3,"name":"Rahul Patel","role":"ADMIN"}
DELETE /api/users/2                                      -> 204 No Content
DELETE /api/users/2                                      -> 404 Not Found
                         body: {"error":"User 2 not found"}
GET    /api/admin                                        -> 401 Unauthorized | www-authenticate: Bearer
                         body: {"error":"Login required"}
GET    /api/admin                                        -> 200 OK
                         body: {"secret":"server stats"}
GET    /api/crash                                        -> 500 Internal Server Error
                         body: {"error":"Something broke on the server"}

Response headers of GET /api/users: content-type=application/json, x-powered-by=sandeeprsuthar-demo
*/
