# Unit 2 – Front-end Foundations (HTML, CSS, JavaScript)

Author: **sandeeprsuthar** · Lab experiments **1** and **2**

| # | Practical | File | Real-world scenario |
|---|-----------|------|---------------------|
| P01 | Semantic HTML | `P01_semantic_html.html` | Department web page |
| P02 | CSS: selectors, box model, specificity, variables | `P02_css_fundamentals.html` | Profile card |
| P03 | Responsive layout: Flexbox, Grid, media queries | `P03_responsive_flexbox_grid.html` | Online store (desktop + phone) |
| P04 | `var`, `let`, `const`: scope, hoisting, data types | `P04_var_let_const.js` | Exam result calculation |
| P05 | **Lab 1** – DOM API: create, update and remove nodes and attributes | `P05_dom_api_lab1.html` | Notice board |
| P06 | Events and form validation | `P06_events_form_validation.html` | Sign-up form |
| P07 | JSON: parse, stringify, nested data | `P07_json.js` | API response handling |
| P08 | ES modules: named and default `export` / `import` | `P08_modules/` | Shopping cart with GST |
| P09 | Error handling: try/catch/finally, custom errors | `P09_error_handling.js` | Payment processing |
| P10 | Arrow functions, closures, higher-order functions | `P10_arrow_functions_closures.js` | Discount and counter utilities |
| P11 | Callbacks, Promises, async/await, Promise.all/allSettled/race/any | `P11_promises_async_await.js` | Food delivery order flow |
| P12 | **Lab 2** – arrow functions + promises + async/await, debugged in DevTools | `P12_async_devtools_lab2.html` | Semester result portal |
| P13 | AJAX with XMLHttpRequest and fetch | `P13_ajax_fetch_xhr.html` | Live product search |
| P14 | Real world: to-do app with localStorage | `P14_todo_app_localstorage.html` | Study planner |
| P15 | Real world: catalog, filters and cart | `P15_product_catalog.html` | E-commerce store |

Every file ends with an `OUTPUT` block. In HTML files it holds the browser console after the listed clicks. Screenshots are in `screenshots/`.

## How to run (VS Code)

1. Install the **Live Server** extension. **Prettier** and **ESLint** are optional but helpful.
2. *File > Open Folder…* → open this folder. Live Server must serve the folder because P12/P13/P15 load `data/*.json` with fetch, which does not work from `file://`.
3. **HTML files:** right-click the file → **Open with Live Server**, then press **F12** to see the console.
4. **.js / .mjs files:** in the terminal run `node P04_var_let_const.js`. For modules, run `cd P08_modules` and then `node P08_modules_main.mjs`.
