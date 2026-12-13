/**
 * P11 - useMemo and useCallback: searching 20,000 products quickly.
 *   useMemo(() => value, deps)       caches an expensive CALCULATION until deps change
 *   useCallback(fn, deps)            caches a FUNCTION so a React.memo child does not re-render needlessly
 *   React.memo(Component)            skips re-rendering when props are the same (shallow compare)
 * Watch the console: clicking "Change theme" (unrelated state) re-renders the page but neither recalculates nor re-renders the list.
 * Author: sandeeprsuthar
 */
import { memo, useCallback, useMemo, useState } from "react";

const CATS = ["Books", "Electronics", "Stationery", "Sports"];
const PRODUCTS = Array.from({ length: 20000 }, (_, i) => ({
  id: i + 1, name: `${CATS[i % 4]} item ${i + 1}`, category: CATS[i % 4], price: 50 + ((i * 37) % 4950)
}));

const counters = { filter: 0, child: 0 };

const ResultList = memo(function ResultList({ items, onPick }) {
  counters.child += 1;
  console.log(`P11 ResultList (React.memo) rendered #${counters.child} with ${items.length} items`);
  return (
    <ul>
      {items.slice(0, 5).map(p => <li key={p.id}>{p.name} - Rs. {p.price} <button onClick={() => onPick(p)}>Pick</button></li>)}
    </ul>
  );
});

export default function P11_UseMemoUseCallback() {
  const [category, setCategory] = useState("Books");
  const [maxPrice, setMaxPrice] = useState(1000);
  const [dark, setDark] = useState(false);
  const [picked, setPicked] = useState([]);

  const results = useMemo(() => {                              // recomputed only when category or maxPrice changes
    counters.filter += 1;
    const t = performance.now();
    const r = PRODUCTS.filter(p => p.category === category && p.price <= maxPrice).sort((a, b) => a.price - b.price);
    console.log(`P11 useMemo recalculated (#${counters.filter}): ${r.length} of ${PRODUCTS.length} in ${(performance.now() - t).toFixed(1)} ms`);
    return r;
  }, [category, maxPrice]);

  const onPick = useCallback(p => setPicked(list => [...list, p.name]), []);   // same function object every render

  return (
    <div className={dark ? "dark" : ""} style={{ padding: 10, borderRadius: 10 }}>
      <h1>P11 - useMemo and useCallback</h1>
      <div className="row">
        <select id="cat" value={category} onChange={e => setCategory(e.target.value)}>{CATS.map(c => <option key={c}>{c}</option>)}</select>
        <label style={{ fontWeight: 400 }}>Max price <input id="max" type="number" value={maxPrice} onChange={e => setMaxPrice(Number(e.target.value))} /></label>
        <button id="theme" onClick={() => setDark(d => !d)}>Change theme (unrelated state)</button>
      </div>
      <p id="stats">{results.length} products found | filter calculations so far: {counters.filter}</p>
      <ResultList items={results} onPick={onPick} />
      <p id="picked">Picked: {picked.join(", ") || "none"}</p>
    </div>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p11
Screenshot(s): screenshots/P11_UseMemoUseCallback.png
User actions performed: clicked #theme; clicked #theme; selected "Sports" in #cat; typed "200" in #max; clicked text=Pick >> nth=0
--------------------------------------------------------------------------------
Screen text after the actions:
  P11 - useMemo and useCallback
  Books
  Electronics
  Stationery
  Sports
  Max price 
  Change theme (unrelated state)
  152 products found | filter calculations so far: 3
  Sports item 6824 - Rs. 51 Pick
  Sports item 16724 - Rs. 51 Pick
  Sports item 5620 - Rs. 53 Pick
  Sports item 15520 - Rs. 53 Pick
  Sports item 4416 - Rs. 55 Pick
  Picked: Sports item 6824

Browser console:
  P11 useMemo recalculated (#1): 965 of 20000 in 0.7 ms
  P11 ResultList (React.memo) rendered #1 with 965 items
  P11 useMemo recalculated (#2): 963 of 20000 in 0.7 ms
  P11 ResultList (React.memo) rendered #2 with 963 items
  P11 useMemo recalculated (#3): 152 of 20000 in 0.4 ms
  P11 ResultList (React.memo) rendered #3 with 152 items
*/
