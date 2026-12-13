/**
 * P08 - ES modules: export / import.
 *   named export   : export const x / export function f      -> import { x, f } from "./file.mjs"
 *   default export : export default class Cart               -> import Cart from "./Cart.mjs"
 *   rename         : import { formatINR as rupees }
 *   namespace      : import * as money from "./currency.mjs"
 *   dynamic import : const m = await import("./file.mjs")     (loads only when needed)
 * In the browser use <script type="module" src="main.js">; React and Vite use modules everywhere.
 *
 * Run: node P08_modules/P08_modules_main.mjs   (from the unit folder)
 * Author: sandeeprsuthar
 */
import Cart, { MAX_ITEMS } from "./Cart.mjs";
import { formatINR as rupees, GST_RATE } from "./currency.mjs";
import * as money from "./currency.mjs";

const cart = new Cart().add("Java book", 650).add("Mouse", 899, 2).add("Pen", 20, 5);
console.log("Items in cart :", cart.count, "(max", MAX_ITEMS + ")");
console.log("Subtotal      :", rupees(cart.subtotal));
console.log("GST " + GST_RATE * 100 + "%      :", rupees(cart.gst));
console.log("Total         :", money.formatINR(cart.total));
console.log("Namespace object keys:", Object.keys(money).join(", "));
console.log("Private field is hidden:", Object.keys(cart).length === 0 ? "yes (#items cannot be read from outside)" : "no");

const { round2 } = await import("./currency.mjs");     // dynamic import + top-level await (ES2022)
console.log("Dynamic import round2(10 / 3) =", round2(10 / 3));

/*
=================================== OUTPUT ===================================
Command: node P08_modules/P08_modules_main.mjs
--------------------------------------------------------------------------------
Items in cart : 3 (max 20)
Subtotal      : ₹2,548.00
GST 18%      : ₹458.64
Total         : ₹3,006.64
Namespace object keys: GST_RATE, formatINR, round2
Private field is hidden: yes (#items cannot be read from outside)
Dynamic import round2(10 / 3) = 3.33
*/
