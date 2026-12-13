/**
 * P04 - JavaScript variables: var, let and const - scope, hoisting, re-declaration and the
 * "temporal dead zone". Plus data types and typeof.
 *
 *            | scope     | re-declare | re-assign | hoisted as
 *   var      | function  | yes        | yes       | undefined
 *   let      | block {}  | no         | yes       | not usable before declaration (TDZ)
 *   const    | block {}  | no         | NO        | not usable before declaration (TDZ)
 *
 * Run: node P04_var_let_const.js        (VS Code: open the file > Run > Run Without Debugging, or terminal)
 * Author: sandeeprsuthar
 */

// 1) Hoisting
console.log("1) Hoisting");
console.log("   var before declaration:", hoistedVar);          // undefined, not an error
var hoistedVar = "I am var";
try {
  console.log(notYet);                                            // let/const are in the Temporal Dead Zone
} catch (e) {
  console.log("   let before declaration ->", e.name + ":", e.message);
}
let notYet = "ready";

// 2) Function scope vs block scope
console.log("2) Scope");
function scopeDemo() {
  if (true) {
    var a = "var leaks out of the block";
    let b = "let stays inside the block";
    const c = "const stays inside too";
  }
  console.log("   a =", a);
  console.log("   typeof b =", typeof b, ", typeof c =", typeof c);
}
scopeDemo();

// 3) The classic loop bug with var
console.log("3) Loops with setTimeout");
const outVar = [], outLet = [];
for (var i = 0; i < 3; i++) outVar.push(() => i);               // one shared i
for (let j = 0; j < 3; j++) outLet.push(() => j);               // a new j for every iteration
console.log("   var i ->", outVar.map(f => f()).join(", "));
console.log("   let j ->", outLet.map(f => f()).join(", "));

// 4) const: the binding cannot change, but objects/arrays inside can
console.log("4) const");
const PI = 3.14159;
try { PI = 3; } catch (e) { console.log("   PI = 3 ->", e.name + ":", e.message); }
const student = { name: "Sandeep", cgpa: 8.5 };
student.cgpa = 8.75;                                            // allowed: changing a property
console.log("   const object changed inside:", JSON.stringify(student));
const frozen = Object.freeze({ college: "DDU" });
frozen.college = "XYZ";                                         // silently ignored (error in strict mode)
console.log("   Object.freeze keeps it:", frozen.college);

// 5) Re-declaration
var x = 1; var x = 2;                                           // allowed with var (easy to cause bugs)
console.log("5) var x declared twice ->", x, "| let/const cannot be declared twice in the same scope (SyntaxError)");

// 6) Data types
console.log("6) typeof");
const values = [[42, "42"], [3.14, "3.14"], ["text", '"text"'], [true, "true"], [null, "null"], [undefined, "undefined"],
  [{ a: 1 }, "{ a: 1 }"], [[1, 2], "[1, 2]"], [() => 1, "() => 1"], [10n, "10n"], [Symbol("id"), 'Symbol("id")']];
values.forEach(([v, label]) => console.log("   " + label.padEnd(12), "->", typeof v));
console.log("   Array.isArray([1, 2]) =", Array.isArray([1, 2]), "| typeof null is 'object' (a famous JS quirk)");

// 7) == vs ===
console.log("7) Equality: '5' == 5 ->", "5" == 5, "| '5' === 5 ->", "5" === 5, "| null == undefined ->", null == undefined);
console.log("Rule of thumb: use const by default, let when the value must change, and avoid var.");

/*
=================================== OUTPUT ===================================
Command: node P04_var_let_const.js
--------------------------------------------------------------------------------
1) Hoisting
   var before declaration: undefined
   let before declaration -> ReferenceError: Cannot access 'notYet' before initialization
2) Scope
   a = var leaks out of the block
   typeof b = undefined , typeof c = undefined
3) Loops with setTimeout
   var i -> 3, 3, 3
   let j -> 0, 1, 2
4) const
   PI = 3 -> TypeError: Assignment to constant variable.
   const object changed inside: {"name":"Sandeep","cgpa":8.75}
   Object.freeze keeps it: DDU
5) var x declared twice -> 2 | let/const cannot be declared twice in the same scope (SyntaxError)
6) typeof
   42           -> number
   3.14         -> number
   "text"       -> string
   true         -> boolean
   null         -> object
   undefined    -> undefined
   { a: 1 }     -> object
   [1, 2]       -> object
   () => 1      -> function
   10n          -> bigint
   Symbol("id") -> symbol
   Array.isArray([1, 2]) = true | typeof null is 'object' (a famous JS quirk)
7) Equality: '5' == 5 -> true | '5' === 5 -> false | null == undefined -> true
Rule of thumb: use const by default, let when the value must change, and avoid var.
*/
