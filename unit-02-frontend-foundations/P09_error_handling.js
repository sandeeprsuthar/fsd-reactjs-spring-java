/**
 * P09 - Error handling in JavaScript.
 *   try / catch / finally, throw, built-in error types (TypeError, ReferenceError, SyntaxError, RangeError),
 *   custom error classes, error.cause (ES2022), errors in async code, and global handlers.
 *
 * Run: node P09_error_handling.js
 * Author: sandeeprsuthar
 */

// 1) Built-in errors
console.log("1) Built-in error types");
const tests = [
  () => null.length,                  // TypeError
  () => notDefinedVariable,           // ReferenceError
  () => JSON.parse("{bad json}"),     // SyntaxError
  () => new Array(-1),                // RangeError
  () => decodeURIComponent("%"),      // URIError
];
for (const t of tests) {
  try { t(); }
  catch (e) { console.log(`   ${e.name.padEnd(15)} ${e.message}`); }
}

// 2) Custom errors
class ValidationError extends Error {
  constructor(field, message) {
    super(message);
    this.name = "ValidationError";
    this.field = field;
  }
}
class PaymentError extends Error {
  constructor(message, options) { super(message, options); this.name = "PaymentError"; }
}

function validateOrder(o) {
  if (!o.email || !o.email.includes("@")) throw new ValidationError("email", "Valid email required");
  if (o.qty < 1 || o.qty > 10) throw new ValidationError("qty", "Quantity must be 1-10");
  return true;
}

function pay(amount) {
  try {
    if (amount > 50000) throw new RangeError("Card limit exceeded");
    return "PAID";
  } catch (e) {
    throw new PaymentError("Payment failed for Rs. " + amount, { cause: e });   // keep the original error
  } finally {
    console.log("   finally: payment attempt logged for Rs.", amount);          // always runs
  }
}

console.log("2) Custom errors and instanceof");
for (const order of [{ email: "a@b.com", qty: 2 }, { email: "abc", qty: 2 }, { email: "a@b.com", qty: 50 }]) {
  try {
    validateOrder(order);
    console.log("   order OK:", JSON.stringify(order));
  } catch (e) {
    if (e instanceof ValidationError) console.log(`   ${e.name} on "${e.field}": ${e.message}`);
    else throw e;                                            // re-throw what we cannot handle
  }
}

console.log("3) finally and error.cause");
for (const amount of [1200, 75000]) {
  try { console.log("   result:", pay(amount)); }
  catch (e) { console.log(`   ${e.name}: ${e.message} | cause: ${e.cause.name} - ${e.cause.message}`); }
}

// 4) Errors in async code
console.log("4) Async errors");
const fetchMarks = id => new Promise((resolve, reject) =>
  setTimeout(() => (id > 0 ? resolve({ id, marks: 87 }) : reject(new Error("Student " + id + " not found"))), 50));

(async () => {
  try {
    console.log("   await ok:", JSON.stringify(await fetchMarks(7)));
    await fetchMarks(-1);
  } catch (e) {
    console.log("   await catch:", e.message);
  }
  fetchMarks(0).then(r => console.log(r)).catch(e => console.log("   .catch():", e.message));

  // 5) Safe defaults with optional chaining and nullish coalescing - avoid errors instead of catching them
  const user = { profile: null };
  console.log("5) user.profile?.address?.city ?? 'unknown' ->", user.profile?.address?.city ?? "unknown");
})();

process.on("exit", () => console.log("Program finished without crashing."));

/*
=================================== OUTPUT ===================================
Command: node P09_error_handling.js
--------------------------------------------------------------------------------
1) Built-in error types
   TypeError       Cannot read properties of null (reading 'length')
   ReferenceError  notDefinedVariable is not defined
   SyntaxError     Expected property name or '}' in JSON at position 1 (line 1 column 2)
   RangeError      Invalid array length
   URIError        URI malformed
2) Custom errors and instanceof
   order OK: {"email":"a@b.com","qty":2}
   ValidationError on "email": Valid email required
   ValidationError on "qty": Quantity must be 1-10
3) finally and error.cause
   finally: payment attempt logged for Rs. 1200
   result: PAID
   finally: payment attempt logged for Rs. 75000
   PaymentError: Payment failed for Rs. 75000 | cause: RangeError - Card limit exceeded
4) Async errors
   await ok: {"id":7,"marks":87}
   await catch: Student -1 not found
5) user.profile?.address?.city ?? 'unknown' -> unknown
   .catch(): Student 0 not found
Program finished without crashing.
*/
