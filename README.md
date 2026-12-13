# Full Stack Development – Practicals (React.js + Spring + Spring MVC + Spring Boot)

Author: **sandeeprsuthar** · B.Tech IT, Dharmsinh Desai University, Nadiad · Semester VI, Full Stack Development

This repository builds step by step from basic to advanced. Each practical is a small real-world scenario. Every program includes its **OUTPUT**, and GUI programs include screenshots.

## Contents

| Unit | Folder | Topics | Lab experiments |
|------|--------|--------|-----------------|
| 1 | `unit-01-introduction-full-stack` | Architecture, components, stages, tools, HTTP, DevTools, a mini full stack app | – |
| 2 | `unit-02-frontend-foundations` | Semantic HTML, CSS, DOM API, events, JSON, AJAX, modules, error handling, arrow functions, closures, promises, async/await | 1, 2 |
| 3 | `unit-03-react` | Components, JSX, props, state, class lifecycle, forms, conditional rendering, lists, hooks (useState, useReducer, useEffect + axios, useContext, useRef, useMemo, useCallback), React Router, HoC, render props, custom hooks | 3, 4, 5 |
| 4 | `unit-04-redux` | Store, actions, reducers, dispatch, connect, useSelector/useDispatch, middleware, redux-thunk, Redux Toolkit | 6 |
| 5 | `unit-05-hibernate` | ORM, configuration, mappings, JPA annotations, relationships, CRUD with DAO, object states | 7, 8 |
| 6 | `unit-06-spring-mvc` | IoC/DI, Spring core, Front Controller, MVC flow, forms, validation, session, JSP, Thymeleaf | 9, 10 |
| 7 | `unit-07-spring-boot` | REST for all HTTP methods, JSON, layered architecture, DTO, mapper, Spring Data JPA, Postman | 11 |
| 8 | `unit-08-spring-security` | Filter chain, SecurityContext, authentication, authorization, roles, method security | 12 |
| 9 | `unit-09-capstone` *(extra)* | React + Spring Boot + JWT + MySQL complete project | – |

## Lab experiment map

| Lab | Aim | Where |
|-----|-----|-------|
| 1 | DOM API app with HTML + CSS | `unit-02/P05_dom_api_lab1.html` |
| 2 | Arrow functions, promises, async/await + DevTools | `unit-02/P12_async_devtools_lab2.html` |
| 3 | React: JSX, conditional rendering, lists, props, form events with useState | `unit-03/.../P05_FormsLab3.jsx`, `P06_ConditionalListsLab3.jsx` |
| 4 | useEffect with axios, Context API with reducer | `unit-03/.../P08_UseEffectAxiosLab4.jsx`, `P09_ContextReducerLab4.jsx` |
| 5 | React Router | `unit-03/.../P12_RouterLab5.jsx` |
| 6 | Redux + redux-thunk async | `unit-04/.../P05_ThunkStudentsLab6.jsx` |
| 7 | Hibernate CRUD with DAO | `unit-05/.../p03_crud_dao/P03_CrudDaoLab7.java` |
| 8 | Hibernate relationships | `unit-05/.../p05_one_to_one`, `p06_one_to_many`, `p07_many_to_many` |
| 9 | Spring MVC form handling with data binding in JSP | `unit-06/spring-mvc-jsp` |
| 10 | Spring MVC form validation in Thymeleaf | `unit-06/spring-mvc-thymeleaf` |
| 11 | Spring Boot GET/POST… with JPA repository + Postman | `unit-07/student-management-api` |
| 12 | Spring Boot + Spring Security authentication/authorization | `unit-08/secure-course-portal` |

## Software to install

| Tool | Used for | Link |
|------|----------|------|
| VS Code | HTML, CSS, JavaScript, React, Redux | https://code.visualstudio.com |
| Node.js LTS (v20+) | npm, Vite, running .js files | https://nodejs.org |
| Git | version control | https://git-scm.com |
| IntelliJ IDEA (Community or Ultimate) | Spring, Spring MVC, Spring Boot, Hibernate | https://www.jetbrains.com/idea |
| JDK 17 or 21 | Java | https://adoptium.net |
| MySQL Server + Workbench | database | https://dev.mysql.com/downloads |
| Postman | testing REST APIs | https://www.postman.com |

## VS Code steps (HTML, CSS, JavaScript – units 1 and 2)
1. Install VS Code, then open Extensions (*Ctrl+Shift+X*) and install **Live Server**, **Prettier** and **ESLint**.
2. *File > Open Folder…* → choose the unit folder.
3. For an HTML file, right-click it → **Open with Live Server**. The page opens at `http://127.0.0.1:5500/...` and reloads on save.
4. For a `.js` or `.mjs` file, open *Terminal > New Terminal* and run `node FileName.js`.
5. Press **F12** in the browser for DevTools (Console, Network, Elements).

## VS Code steps (React and Redux – units 3 and 4)
1. Install Node.js LTS and check it with `node -v`.
2. Install the extensions **ES7+ React/Redux/React-Native snippets** and **Prettier**, plus the browser extensions **React Developer Tools** and **Redux DevTools**.
3. Open `unit-03-react/react-practicals` (or `unit-04-redux/redux-practicals`) as the folder.
4. In the terminal, run `npm install` (first time only), then `npm run dev`. Then open http://localhost:5173.
5. To create a new React project yourself, run `npm create vite@latest my-app -- --template react`, then `cd my-app`, `npm install` and `npm run dev`.

`node_modules/` is not uploaded to GitHub (see `.gitignore`). Anyone who clones the repository runs `npm install` to recreate it.

## IntelliJ IDEA steps (Hibernate, Spring, Spring MVC, Spring Boot – units 5 to 9)
1. Install **JDK 17 or 21**, **IntelliJ IDEA** and **MySQL 8**. Start MySQL and note the root password.
2. *File > Open…* → choose the project folder that contains `pom.xml` (e.g. `unit-07-spring-boot/student-management-api`) → **Trust Project**. IntelliJ downloads all libraries with Maven.
3. *File > Project Structure > Project > SDK* → select the JDK.
4. Put your MySQL user name and password in `hibernate.properties` (unit 5) or `application.properties` (units 7–9). The databases are created automatically.
5. Plain Java / Spring core / Hibernate: open the `P..` class and click ▶ next to `main`.
6. Spring Boot: run the `...Application` class, then test with Postman (collection in `unit-07-spring-boot/student-management-api/postman`).
7. Spring MVC WAR projects (labs 9 and 10): run on Tomcat 10. See `unit-06-spring-mvc/README.md` for the steps for IntelliJ Ultimate and Community.
8. Tests: right-click `src/test/java` → **Run 'All Tests'**. They use H2, so MySQL is not needed.

Each unit folder has its own README with the practical list and details.

| Database | Used by |
|----------|---------|
| `fsd_hibernate` | unit 5 |
| `fsd_boot` | unit 7 Lab 11 |
| `fsd_security` | unit 8 Lab 12 |
| `fsd_capstone` | unit 9 |

## Upload to GitHub
```bash
cd full-stack-development
git init
git add .
git commit -m "Full stack development practicals by sandeeprsuthar"
git branch -M main
git remote add origin https://github.com/sandeeprsuthar/full-stack-development.git
git push -u origin main
```
