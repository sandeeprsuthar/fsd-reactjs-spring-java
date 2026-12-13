/**
 * P07 - JSON (JavaScript Object Notation): the data format used between React and Spring Boot.
 *   JSON.stringify(object)  -> text to send to a server / save
 *   JSON.parse(text)        -> object to use in JavaScript
 * Shows: pretty printing, filtering keys, replacer/reviver functions, dates, invalid JSON,
 * deep copy, and reading a JSON file.
 *
 * Run: node P07_json.js
 * Author: sandeeprsuthar
 */
const fs = require("fs");

const order = {
  id: 4521,
  customer: { name: "Priya Shah", email: "priya@example.com" },
  items: [{ sku: "BK-104", qty: 1, price: 650 }, { sku: "EL-101", qty: 2, price: 899 }],
  paid: true,
  coupon: null,
  placedAt: new Date("2026-12-13T10:30:00Z"),
  notes: undefined,                     // undefined and functions are skipped by JSON
  total() { return this.items.reduce((s, i) => s + i.qty * i.price, 0); }
};

const compact = JSON.stringify(order);
console.log("1) stringify (compact, " + compact.length + " chars):\n" + compact);
console.log("\n2) stringify with indentation:\n" + JSON.stringify(order.customer, null, 2));
console.log("\n3) Only some keys (array replacer):", JSON.stringify(order, ["id", "paid", "coupon"]));
console.log("4) Replacer function hides the email:", JSON.stringify(order.customer, (k, v) => (k === "email" ? "***" : v)));

const back = JSON.parse(compact);
console.log("\n5) parse -> typeof placedAt is", typeof back.placedAt, "(dates come back as STRINGS)");
const withDates = JSON.parse(compact, (k, v) => (k === "placedAt" ? new Date(v) : v));   // reviver
console.log("   with a reviver -> placedAt instanceof Date:", withDates.placedAt instanceof Date, "| year", withDates.placedAt.getUTCFullYear());
console.log("   total() was a function, so it is gone:", typeof back.total);

console.log("\n6) Invalid JSON:");
["{name: 'x'}", '{"a": 1,}', '{"ok": true}'].forEach(t => {
  try { console.log("   ", t.padEnd(14), "-> valid:", JSON.stringify(JSON.parse(t))); }
  catch (e) { console.log("   ", t.padEnd(14), "->", e.name); }
});

const copy = JSON.parse(JSON.stringify(order.items));    // simple deep copy (no dates/functions)
copy[0].qty = 99;
console.log("\n7) Deep copy: original qty", order.items[0].qty, "| copy qty", copy[0].qty);

const students = JSON.parse(fs.readFileSync(__dirname + "/data/students.json", "utf8"));
const it = students.filter(s => s.branch === "IT");
console.log("\n8) Read data/students.json:", students.length, "students,", it.length, "in IT, top CGPA:",
  students.reduce((a, b) => (a.cgpa > b.cgpa ? a : b)).name);
console.log("   API-style response:", JSON.stringify({ status: 200, count: it.length, data: it.map(s => ({ id: s.id, name: s.name })) }));

/*
=================================== OUTPUT ===================================
Command: node P07_json.js
--------------------------------------------------------------------------------
1) stringify (compact, 220 chars):
{"id":4521,"customer":{"name":"Priya Shah","email":"priya@example.com"},"items":[{"sku":"BK-104","qty":1,"price":650},{"sku":"EL-101","qty":2,"price":899}],"paid":true,"coupon":null,"placedAt":"2026-12-13T10:30:00.000Z"}

2) stringify with indentation:
{
  "name": "Priya Shah",
  "email": "priya@example.com"
}

3) Only some keys (array replacer): {"id":4521,"paid":true,"coupon":null}
4) Replacer function hides the email: {"name":"Priya Shah","email":"***"}

5) parse -> typeof placedAt is string (dates come back as STRINGS)
   with a reviver -> placedAt instanceof Date: true | year 2026
   total() was a function, so it is gone: undefined

6) Invalid JSON:
    {name: 'x'}    -> SyntaxError
    {"a": 1,}      -> SyntaxError
    {"ok": true}   -> valid: {"ok":true}

7) Deep copy: original qty 1 | copy qty 99

8) Read data/students.json: 6 students, 3 in IT, top CGPA: Ananya Rao
   API-style response: {"status":200,"count":3,"data":[{"id":1,"name":"Sandeep Suthar"},{"id":2,"name":"Priya Shah"},{"id":4,"name":"Kavya Joshi"}]}
*/
