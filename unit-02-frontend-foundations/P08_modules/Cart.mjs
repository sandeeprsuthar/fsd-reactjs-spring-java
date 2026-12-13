/**
 * Module used by P08: a DEFAULT export (import Cart from "./Cart.mjs") that itself imports another module.
 * Author: sandeeprsuthar
 */
import { GST_RATE, round2 } from "./currency.mjs";

export default class Cart {
  #items = [];                                  // private field: not visible outside the class

  add(name, price, qty = 1) {
    this.#items.push({ name, price, qty });
    return this;                                // allows chaining: cart.add(...).add(...)
  }

  get subtotal() { return round2(this.#items.reduce((s, i) => s + i.price * i.qty, 0)); }
  get gst() { return round2(this.subtotal * GST_RATE); }
  get total() { return round2(this.subtotal + this.gst); }
  get count() { return this.#items.length; }
}

export const MAX_ITEMS = 20;                    // a module can have a default AND named exports
