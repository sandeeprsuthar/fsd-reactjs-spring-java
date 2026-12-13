/**
 * P10 - Advanced JavaScript (part 1): arrow functions, closures, higher-order functions,
 * array methods (map/filter/reduce), destructuring, spread/rest, default parameters and `this`.
 *
 * Run: node P10_arrow_functions_closures.js
 * Author: sandeeprsuthar
 */

// 1) Arrow functions: shorter syntax
function squareOld(n) { return n * n; }
const square = n => n * n;                          // one parameter, implicit return
const add = (a, b) => a + b;
const makeUser = (name, role = "student") => ({ name, role });   // return an object: wrap in ()
console.log("1) Arrow functions:", squareOld(4), square(4), add(2, 3), JSON.stringify(makeUser("Asha")));

// 2) Arrow functions do not have their own `this`
const timer = {
  seconds: 0,
  startClassic() { setTimeout(function () { console.log("2) classic function this.seconds ->", this && this.seconds); }, 0); },
  startArrow() { setTimeout(() => { this.seconds += 5; console.log("2) arrow function this.seconds ->", this.seconds); }, 0); }
};
timer.startClassic();
timer.startArrow();

// 3) Closures: a function remembers the variables of the place where it was created
function createCounter(label) {
  let count = 0;                                    // private - only the returned functions can see it
  return {
    inc: () => ++count,
    reset: () => { count = 0; },
    show: () => `${label}: ${count}`
  };
}
const visitors = createCounter("Visitors"), likes = createCounter("Likes");
visitors.inc(); visitors.inc(); visitors.inc(); likes.inc();
console.log("3) Closures:", visitors.show(), "|", likes.show(), "| count is not reachable directly:", visitors.count);

// Real-world closures: a rate limiter and memoization
function rateLimit(fn, maxCalls) {
  let calls = 0;
  return (...args) => (++calls <= maxCalls ? fn(...args) : `blocked (limit ${maxCalls})`);
}
const sendOtp = rateLimit(phone => `OTP sent to ${phone}`, 2);
console.log("   rateLimit:", sendOtp("98250..."), "|", sendOtp("98250..."), "|", sendOtp("98250..."));

function memoize(fn) {
  const cache = new Map();
  return n => (cache.has(n) ? `${cache.get(n)} (cached)` : (cache.set(n, fn(n)), cache.get(n)));
}
const slowFactorial = n => (n <= 1 ? 1 : n * slowFactorial(n - 1));
const fastFactorial = memoize(slowFactorial);
console.log("   memoize:", fastFactorial(10), "|", fastFactorial(10));

// 4) Higher-order functions and array methods
const marks = [{ name: "Asha", m: 82 }, { name: "Ravi", m: 35 }, { name: "Neha", m: 91 }, { name: "Om", m: 58 }];
const passed = marks.filter(s => s.m >= 40).map(s => s.name);
const avg = marks.reduce((sum, s) => sum + s.m, 0) / marks.length;
const topper = marks.reduce((a, b) => (a.m > b.m ? a : b));
console.log("4) filter+map passed:", passed.join(", "), "| reduce avg:", avg, "| topper:", topper.name,
  "| some fail?", marks.some(s => s.m < 40), "| find > 80:", marks.find(s => s.m > 80).name);
const withGrade = marks.map(({ name, m }) => ({ name, grade: m >= 75 ? "A" : m >= 40 ? "B" : "F" }));
console.log("   map with destructuring:", JSON.stringify(withGrade));

// 5) Destructuring, spread, rest
const student = { id: 1, name: "Sandeep", address: { city: "Nadiad", pin: "387001" }, skills: ["React", "Spring"] };
const { name, address: { city }, skills: [firstSkill, ...otherSkills] } = student;
console.log("5) Destructuring:", name, city, firstSkill, otherSkills);
const updated = { ...student, name: "Sandeep S.", semester: 6 };          // copy + change (used by React state)
console.log("   spread copy keeps original?", student.name, "->", updated.name, "| new key semester:", updated.semester);
const sumAll = (...nums) => nums.reduce((a, b) => a + b, 0);
console.log("   rest params sumAll(1,2,3,4) =", sumAll(1, 2, 3, 4), "| spread Math.max(...[3, 9, 2]) =", Math.max(...[3, 9, 2]));

// 6) Function returning a function (currying) - used for event handlers in React
const discount = percent => price => price - (price * percent) / 100;
const festive = discount(20);
console.log("6) Currying: festive(1000) =", festive(1000), "| discount(5)(200) =", discount(5)(200));

/*
=================================== OUTPUT ===================================
Command: node P10_arrow_functions_closures.js
--------------------------------------------------------------------------------
1) Arrow functions: 16 16 5 {"name":"Asha","role":"student"}
3) Closures: Visitors: 3 | Likes: 1 | count is not reachable directly: undefined
   rateLimit: OTP sent to 98250... | OTP sent to 98250... | blocked (limit 2)
   memoize: 3628800 | 3628800 (cached)
4) filter+map passed: Asha, Neha, Om | reduce avg: 66.5 | topper: Neha | some fail? true | find > 80: Asha
   map with destructuring: [{"name":"Asha","grade":"A"},{"name":"Ravi","grade":"F"},{"name":"Neha","grade":"A"},{"name":"Om","grade":"B"}]
5) Destructuring: Sandeep Nadiad React [ 'Spring' ]
   spread copy keeps original? Sandeep -> Sandeep S. | new key semester: 6
   rest params sumAll(1,2,3,4) = 10 | spread Math.max(...[3, 9, 2]) = 9
6) Currying: festive(1000) = 800 | discount(5)(200) = 190
2) classic function this.seconds -> undefined
2) arrow function this.seconds -> 5
*/
