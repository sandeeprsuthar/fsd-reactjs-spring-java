/**
 * P03 - Class components and lifecycle methods: an exam countdown widget.
 * Lifecycle order:
 *   Mounting  : constructor -> render -> componentDidMount        (start timers, fetch data)
 *   Updating  : shouldComponentUpdate -> render -> componentDidUpdate(prevProps, prevState)
 *   Unmounting: componentWillUnmount                              (clear timers, remove listeners)
 * The same widget is written as a function component at the bottom for comparison.
 * Author: sandeeprsuthar
 */
import { Component, useEffect, useState } from "react";

const lines = [];
const log = msg => { lines.push(msg); console.log("P03 " + msg); };

class ExamCountdown extends Component {
  constructor(props) {
    super(props);
    this.state = { secondsLeft: props.seconds, paused: false };
    log(`constructor(): ${props.subject}, ${props.seconds}s`);
  }

  componentDidMount() {
    log("componentDidMount(): timer started");
    this.timer = setInterval(() => this.setState(s => (s.paused || s.secondsLeft === 0 ? null : { secondsLeft: s.secondsLeft - 1 })), 100);
  }

  shouldComponentUpdate(nextProps, nextState) {
    return nextState.secondsLeft !== this.state.secondsLeft || nextState.paused !== this.state.paused || nextProps.subject !== this.props.subject;
  }

  componentDidUpdate(prevProps, prevState) {
    if (prevProps.subject !== this.props.subject) {
      log(`componentDidUpdate(): subject changed ${prevProps.subject} -> ${this.props.subject}, reset timer`);
      this.setState({ secondsLeft: this.props.seconds });
    }
    if (this.state.secondsLeft === 0 && prevState.secondsLeft !== 0) log("componentDidUpdate(): time is up!");
  }

  componentWillUnmount() {
    clearInterval(this.timer);
    log("componentWillUnmount(): timer cleared");
  }

  render() {
    const { subject } = this.props;
    const { secondsLeft, paused } = this.state;
    return (
      <div className="card" style={{ maxWidth: 360 }}>
        <h3 style={{ margin: 0 }}>{subject} exam</h3>
        <p style={{ fontSize: 28, margin: "8px 0" }} id="left">{secondsLeft === 0 ? "Time is up" : secondsLeft + "s left"}</p>
        <button onClick={() => this.setState({ paused: !paused })}>{paused ? "Resume" : "Pause"}</button>
      </div>
    );
  }
}

function CountdownHook({ subject, seconds }) {                  // the same logic with hooks
  const [left, setLeft] = useState(seconds);
  useEffect(() => {                                            // = componentDidMount + componentWillUnmount
    const id = setInterval(() => setLeft(l => Math.max(0, l - 1)), 100);
    return () => clearInterval(id);
  }, [subject]);
  return <p className="muted">Function component version: {subject} - {left}s left</p>;
}

export default function P03_ClassLifecycle() {
  const [show, setShow] = useState(true);
  const [subject, setSubject] = useState("Java");
  const [, refresh] = useState(0);
  return (
    <>
      <h1>P03 - Class component lifecycle</h1>
      <div className="row">
        <button id="toggle" onClick={() => setShow(s => !s)}>{show ? "Unmount widget" : "Mount widget"}</button>
        <button id="subject" onClick={() => setSubject(s => (s === "Java" ? "React" : "Java"))}>Switch subject</button>
        <button id="showlog" onClick={() => refresh(n => n + 1)}>Refresh log</button>
      </div>
      {show && <ExamCountdown subject={subject} seconds={5} />}
      <CountdownHook subject={subject} seconds={5} />
      <div className="log" id="log">{lines.join("\n")}</div>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p03
Screenshot(s): screenshots/P03_ClassLifecycle.png
User actions performed: clicked #subject; clicked #toggle; clicked #showlog
--------------------------------------------------------------------------------
Screen text after the actions:
  P03 - Class component lifecycle
  Mount widget
  Switch subject
  Refresh log
  Function component version: React - 0s left
  constructor(): Java, 5s
  componentDidMount(): timer started
  componentDidUpdate(): time is up!
  componentDidUpdate(): subject changed Java -> React, reset timer
  componentDidUpdate(): time is up!
  componentWillUnmount(): timer cleared

Browser console:
  P03 constructor(): Java, 5s
  P03 componentDidMount(): timer started
  P03 componentDidUpdate(): time is up!
  P03 componentDidUpdate(): subject changed Java -> React, reset timer
  P03 componentDidUpdate(): time is up!
  P03 componentWillUnmount(): timer cleared
*/
