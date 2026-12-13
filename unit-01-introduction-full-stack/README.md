# Unit 1 – Introduction to Full Stack Development

Author: **sandeeprsuthar**

| # | Practical | File | Real-world scenario |
|---|-----------|------|---------------------|
| P01 | A complete mini full stack app without frameworks: browser → REST API → JSON "database" | `P01_mini_fullstack/server.js`, `public/index.html`, `public/app.js` | Elective course registration |
| P02 | HTTP methods (GET/POST/PUT/PATCH/DELETE), status codes, headers, JSON bodies | `P02_http_basics.mjs` | User management API |
| P03 | Browser Developer Tools tour: Elements, Console, Network, Application, Performance | `P03_devtools_tour.html` | Debugging a checkout page |

Every program has an `OUTPUT` block at the end. Screenshots are in `screenshots/`.

## How to run (VS Code)

1. Install **Node.js LTS** from https://nodejs.org and the VS Code extension **Live Server** (by Ritwick Dey).
2. Open this folder: *File > Open Folder…*.
3. **P01**: open a terminal (*Terminal > New Terminal*), run `cd P01_mini_fullstack` and then `node server.js`. Open http://localhost:3000 in the browser and press **Ctrl+C** to stop.
4. **P02**: run `node P02_http_basics.mjs`.
5. **P03**: right-click `P03_devtools_tour.html` and choose **Open with Live Server**. Press **F12** and click the buttons.

## Theory notes

### Architecture of a full stack application

```
 ┌─────────────── Client tier ───────────────┐     HTTP + JSON      ┌──────── Server tier ────────┐     SQL      ┌─── Data tier ───┐
 │ Browser: HTML + CSS + JavaScript          │  ───────────────▶   │ Web/app server (Tomcat)     │  ─────────▶  │ MySQL database  │
 │ Front-end framework: React (+ Redux)      │  ◀───────────────   │ Spring Boot REST API        │  ◀─────────  │ (tables, rows)  │
 └───────────────────────────────────────────┘                     │ Controller → Service → Repo │              └─────────────────┘
                                                                    │ Hibernate / JPA (ORM)       │
                                                                    └─────────────────────────────┘
```

**Components**
- **Front end (client side):** what the user sees. It is built with HTML for structure, CSS for style and JavaScript for behaviour. Frameworks such as React, Angular and Vue are used here.
- **Back end (server side):** business logic, validation, security and the APIs. Examples include Spring Boot (Java), Node/Express, Django and .NET.
- **Database server:** stores the data. Relational examples are MySQL, PostgreSQL and Oracle; NoSQL examples are MongoDB and Redis.
- **Web/application server:** runs the back-end code. Examples are Apache Tomcat (embedded in Spring Boot), Nginx and Apache HTTPD.
- **API (Application Programming Interface):** the contract between the front end and the back end. It is usually a REST API over HTTP that exchanges JSON.

**Popular stacks:** MERN (MongoDB, Express, React, Node), MEAN (Angular), LAMP (Linux, Apache, MySQL, PHP), and **Java full stack (React + Spring Boot + MySQL)**, which this repository uses.

### Stages of full stack development
1. Requirement analysis: users, features and user stories.
2. Design: UI wireframes, database ER diagram, API design (endpoints, request/response JSON).
3. Front-end development: components, routing and state management.
4. Back-end development: entities, repositories, services, controllers and security.
5. Integration: connect the front end to the APIs (axios); handle CORS and authentication tokens.
6. Testing: unit tests (JUnit, Jest), API tests (Postman) and UI tests.
7. Deployment: build (`npm run build`, `mvn package`), then host on a server or cloud (AWS, Azure, Render, Vercel) with CI/CD (GitHub Actions).
8. Maintenance: monitoring, logging, bug fixes and new versions.

### Tools
| Purpose | Tools |
|---------|-------|
| Code editors / IDEs | VS Code (front end), IntelliJ IDEA (Java/Spring), Eclipse/STS |
| Version control | Git, GitHub |
| Package / build | npm, Vite (front end); Maven, Gradle (Java) |
| API testing | Postman, curl, browser DevTools Network tab |
| Database | MySQL Server, MySQL Workbench, H2 (in-memory, for tests) |
| Debugging | Browser DevTools, React Developer Tools, Redux DevTools, IntelliJ debugger |
| Deployment | Docker, Tomcat, cloud platforms, GitHub Actions |

### Browser developer tools (P03)
- **Elements:** inspect and edit the HTML/CSS live; shows the box model.
- **Console:** logs, errors and running JS. Useful calls: `console.table`, `console.group`, `console.time`.
- **Sources:** breakpoints, step through code, the `debugger;` statement.
- **Network:** every request with method, status, time, headers and payload. You can throttle to "Slow 3G".
- **Application:** localStorage, sessionStorage, cookies and cache.
- **Performance / Lighthouse:** find slow code and audit performance and accessibility.
