/**
 * P10 - useRef: an online test screen.
 * useRef gives a box { current } that survives re-renders but does NOT cause a re-render when changed.
 * Uses: (1) access a DOM element (focus, scroll, measure), (2) keep a timer id, (3) remember the previous value,
 * (4) count renders, (5) uncontrolled inputs read on submit.
 * Author: sandeeprsuthar
 */
import { useEffect, useRef, useState } from "react";

export default function P10_UseRef() {
  const nameInput = useRef(null);            // 1. DOM element
  const timerId = useRef(null);              // 2. timer id
  const [seconds, setSeconds] = useState(0);
  const [score, setScore] = useState(0);
  const prevScore = useRef(0);               // 3. previous value
  const renders = useRef(0);                 // 4. render counter
  const answerRef = useRef(null);            // 5. uncontrolled input
  const [result, setResult] = useState("");

  renders.current += 1;

  useEffect(() => { prevScore.current = score; }, [score]);       // runs after render, so during render it holds the old value

  const start = () => {
    if (timerId.current) return;                                  // already running
    timerId.current = setInterval(() => setSeconds(s => s + 1), 100);
    console.log("P10 timer started, id stored in ref (no re-render needed)");
  };
  const stop = () => {
    clearInterval(timerId.current);
    timerId.current = null;
    console.log("P10 timer stopped at", seconds, "s");
  };
  useEffect(() => () => clearInterval(timerId.current), []);

  const check = e => {
    e.preventDefault();
    const answer = answerRef.current.value.trim();                // read value only when needed
    const correct = answer === "useRef";
    if (correct) setScore(s => s + 10);
    setResult(correct ? "Correct! +10" : `"${answer}" is wrong`);
    console.log(`P10 answer="${answer}" correct=${correct}`);
    answerRef.current.value = "";
    answerRef.current.focus();
  };

  return (
    <>
      <h1>P10 - useRef: online test</h1>
      <div className="card" style={{ maxWidth: 520 }}>
        <label>Candidate name <input ref={nameInput} id="name" /></label>
        <button id="focus" onClick={() => { nameInput.current.focus(); nameInput.current.style.outline = "3px solid #f59e0b"; console.log("P10 focused input, width =", nameInput.current.offsetWidth, "px"); }}>Focus name box</button>
        <h3>Timer: <span id="secs">{seconds}</span>s</h3>
        <button id="start" onClick={start}>Start</button> <button id="stop" onClick={stop}>Stop</button>
        <form onSubmit={check} style={{ marginTop: 10 }}>
          <label>Q: Which hook keeps a value without re-rendering?</label>
          <input ref={answerRef} id="answer" /> <button className="primary">Check</button>
        </form>
        <p id="result">{result}</p>
        <p id="score">Score: {score} (previous: {prevScore.current})</p>
        <p className="muted" id="renders">This component rendered {renders.current} times</p>
      </div>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p10
Screenshot(s): screenshots/P10_UseRef.png
User actions performed: clicked #focus; clicked #start; clicked #stop; typed "useState" in #answer; clicked text=Check; typed "useRef" in #answer; clicked text=Check
--------------------------------------------------------------------------------
Screen text after the actions:
  P10 - useRef: online test
  Candidate name 
  Focus name box
  Timer: 9s
  Start Stop
  Q: Which hook keeps a value without re-rendering?
   Check
  Correct! +10
  Score: 10 (previous: 0)
  This component rendered 12 times

Browser console:
  P10 focused input, width = 195 px
  P10 timer started, id stored in ref (no re-render needed)
  P10 timer stopped at 9 s
  P10 answer="useState" correct=false
  P10 answer="useRef" correct=true
*/
