/**
 * Module used by P08: NAMED exports (import { formatINR, GST_RATE } from "./currency.mjs").
 * Author: sandeeprsuthar
 */
export const GST_RATE = 0.18;

export function formatINR(amount) {
  return new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" }).format(amount);
}

export const round2 = n => Math.round(n * 100) / 100;
