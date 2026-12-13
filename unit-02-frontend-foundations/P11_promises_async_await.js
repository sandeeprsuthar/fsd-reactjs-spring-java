/**
 * P11 - Advanced JavaScript (part 2): asynchronous code with callbacks, Promises and async/await.
 * Real world: an online food order - check restaurant, place order, take payment, assign a rider.
 *   Promise states: pending -> fulfilled (resolve) or rejected (reject)
 *   .then().catch().finally(), Promise.all, Promise.allSettled, Promise.race, Promise.any
 *   async function always returns a Promise; await pauses until a Promise settles
 *
 * Run: node P11_promises_async_await.js
 * Author: sandeeprsuthar
 */
const wait = (ms, value, fail) => new Promise((resolve, reject) =>
  setTimeout(() => (fail ? reject(new Error(fail)) : resolve(value)), ms));

// 1) Event loop order: synchronous code first, then promises (microtasks), then timers (macrotasks)
console.log("1) sync start");
setTimeout(() => console.log("1) setTimeout 0 (macrotask)"), 0);
Promise.resolve().then(() => console.log("1) promise.then (microtask)"));
console.log("1) sync end");

// 2) Callback hell vs promise chain vs async/await - the same 3 steps
function callbackStyle(done) {
  setTimeout(() => {                                   // step 1
    setTimeout(() => {                                 // step 2
      setTimeout(() => done("callback order #1 delivered"), 10);   // step 3: nesting grows to the right
    }, 10);
  }, 10);
}

const checkRestaurant = () => wait(30, "Spice Hub is open");
const placeOrder = r => wait(30, { id: 501, restaurant: r });
const pay = order => wait(30, { ...order, paid: true });
const assignRider = order => (order.id % 2 ? wait(30, { ...order, rider: "Imran" }) : wait(30, null, "No rider available"));

async function main() {
  await wait(20);
  callbackStyle(msg => console.log("2) " + msg));
  await wait(60);

  // promise chain
  await checkRestaurant()
    .then(placeOrder)
    .then(pay)
    .then(assignRider)
    .then(o => console.log(`2) promise chain: order ${o.id} paid=${o.paid} rider=${o.rider}`))
    .catch(e => console.log("2) chain failed:", e.message))
    .finally(() => console.log("2) .finally(): notify customer"));

  // async/await: reads like normal code, errors with try/catch
  try {
    const r = await checkRestaurant();
    const order = await placeOrder(r);
    const paid = await pay({ ...order, id: 502 });
    const delivered = await assignRider(paid);
    console.log("3) async/await order", delivered.id);
  } catch (e) {
    console.log("3) async/await caught:", e.message, "-> refund started");
  }

  // 4) Parallel vs sequential
  let t = Date.now();
  await wait(100, "menu"); await wait(100, "offers"); await wait(100, "reviews");
  const seq = Date.now() - t;
  t = Date.now();
  const [menu, offers, reviews] = await Promise.all([wait(100, "menu"), wait(100, "offers"), wait(100, "reviews")]);
  const par = Date.now() - t;
  console.log(`4) sequential ~${Math.round(seq / 100) * 100} ms vs Promise.all ~${Math.round(par / 100) * 100} ms ->`, menu, offers, reviews);

  // 5) Combinators
  const results = await Promise.allSettled([wait(10, "GPay ok"), wait(10, null, "Card declined"), wait(10, "UPI ok")]);
  console.log("5) allSettled:", results.map(r => r.status === "fulfilled" ? r.value : "rejected(" + r.reason.message + ")").join(" | "));
  console.log("5) race (fastest server):", await Promise.race([wait(80, "Mumbai server"), wait(20, "Ahmedabad server")]));
  console.log("5) any (first success):", await Promise.any([wait(10, null, "down"), wait(40, "backup API")]));
  try { await Promise.all([wait(10, "a"), wait(20, null, "b failed")]); }
  catch (e) { console.log("5) all rejects if ANY fails:", e.message); }

  // 6) Timeout pattern
  const withTimeout = (p, ms) => Promise.race([p, wait(ms, null, `Timed out after ${ms} ms`)]);
  try { await withTimeout(wait(300, "slow API"), 100); } catch (e) { console.log("6) " + e.message); }

  const asyncFn = async () => 42;
  console.log("7) an async function returns a Promise:", asyncFn() instanceof Promise, "->", await asyncFn());
}
main();

/*
=================================== OUTPUT ===================================
Command: node P11_promises_async_await.js
--------------------------------------------------------------------------------
1) sync start
1) sync end
1) promise.then (microtask)
1) setTimeout 0 (macrotask)
2) callback order #1 delivered
2) promise chain: order 501 paid=true rider=Imran
2) .finally(): notify customer
3) async/await caught: No rider available -> refund started
4) sequential ~300 ms vs Promise.all ~100 ms -> menu offers reviews
5) allSettled: GPay ok | rejected(Card declined) | UPI ok
5) race (fastest server): Ahmedabad server
5) any (first success): backup API
5) all rejects if ANY fails: b failed
6) Timed out after 100 ms
7) an async function returns a Promise: true -> 42
*/
