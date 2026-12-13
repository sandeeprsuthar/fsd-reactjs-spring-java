/**
 * P05 (Lab 3) - Forms and form events with useState: a hackathon team registration form.
 * Concepts: controlled inputs (value + onChange) for text, email, number, select, radio, checkbox group, textarea;
 * one handleChange for many fields using the "name" attribute; validation on blur and on submit;
 * onSubmit with e.preventDefault(); resetting the form.
 * Author: sandeeprsuthar
 */
import { useState } from "react";

const EMPTY = { team: "", leader: "", email: "", members: 2, track: "", mode: "offline", stack: [], idea: "", agree: false };

function validate(f) {
  const e = {};
  if (f.team.trim().length < 3) e.team = "Team name needs at least 3 characters";
  if (!/^[A-Za-z ]+$/.test(f.leader)) e.leader = "Leader name should contain letters only";
  if (!/^\S+@\S+\.\S+$/.test(f.email)) e.email = "Enter a valid email";
  if (f.members < 2 || f.members > 4) e.members = "A team has 2 to 4 members";
  if (!f.track) e.track = "Choose a track";
  if (f.stack.length === 0) e.stack = "Pick at least one technology";
  if (f.idea.trim().split(/\s+/).filter(Boolean).length < 5) e.idea = "Describe the idea in at least 5 words";
  if (!f.agree) e.agree = "Accept the rules to continue";
  return e;
}

export default function P05_FormsLab3() {
  const [form, setForm] = useState(EMPTY);
  const [touched, setTouched] = useState({});
  const [submitted, setSubmitted] = useState(null);
  const errors = validate(form);

  const handleChange = e => {
    const { name, value, type, checked } = e.target;
    if (name === "stack") {
      setForm(f => ({ ...f, stack: checked ? [...f.stack, value] : f.stack.filter(s => s !== value) }));
    } else {
      setForm(f => ({ ...f, [name]: type === "checkbox" ? checked : type === "number" ? Number(value) : value }));
    }
  };
  const handleBlur = e => setTouched(t => ({ ...t, [e.target.name]: true }));

  const handleSubmit = e => {
    e.preventDefault();                                          // stop the browser from reloading the page
    const all = Object.fromEntries(Object.keys(EMPTY).map(k => [k, true]));
    setTouched(all);
    if (Object.keys(errors).length) {
      console.log("P05 submit blocked, errors:", Object.keys(errors).join(", "));
      return;
    }
    console.log("P05 submitted:", JSON.stringify(form));
    setSubmitted(form);
    setForm(EMPTY);
    setTouched({});
  };

  const err = name => touched[name] && errors[name] && <div className="error">{errors[name]}</div>;

  return (
    <>
      <h1>P05 - Hackathon registration (Lab 3)</h1>
      <form className="card" style={{ maxWidth: 520 }} onSubmit={handleSubmit} noValidate>
        <label>Team name<input name="team" value={form.team} onChange={handleChange} onBlur={handleBlur} style={{ width: "100%" }} /></label>{err("team")}
        <label>Leader<input name="leader" value={form.leader} onChange={handleChange} onBlur={handleBlur} style={{ width: "100%" }} /></label>{err("leader")}
        <label>Email<input name="email" type="email" value={form.email} onChange={handleChange} onBlur={handleBlur} style={{ width: "100%" }} /></label>{err("email")}
        <label>Members<input name="members" type="number" value={form.members} onChange={handleChange} onBlur={handleBlur} /></label>{err("members")}
        <label>Track
          <select name="track" value={form.track} onChange={handleChange} onBlur={handleBlur}>
            <option value="">-- choose --</option><option>Health</option><option>Education</option><option>FinTech</option>
          </select>
        </label>{err("track")}
        <label>Mode</label>
        {["offline", "online"].map(m => (
          <label key={m} style={{ display: "inline", fontWeight: 400, marginRight: 12 }}>
            <input type="radio" name="mode" value={m} checked={form.mode === m} onChange={handleChange} /> {m}
          </label>
        ))}
        <label>Tech stack</label>
        {["React", "Spring Boot", "MySQL", "Redux"].map(s => (
          <label key={s} style={{ display: "inline", fontWeight: 400, marginRight: 12 }}>
            <input type="checkbox" name="stack" value={s} checked={form.stack.includes(s)} onChange={handleChange} /> {s}
          </label>
        ))}
        {err("stack")}
        <label>Idea<textarea name="idea" rows="3" value={form.idea} onChange={handleChange} onBlur={handleBlur} style={{ width: "100%" }} /></label>
        <div className="muted">{form.idea.trim().split(/\s+/).filter(Boolean).length} words</div>{err("idea")}
        <label style={{ fontWeight: 400 }}><input type="checkbox" name="agree" checked={form.agree} onChange={handleChange} /> I accept the hackathon rules</label>{err("agree")}
        <div className="row" style={{ marginTop: 10 }}>
          <button className="primary" type="submit">Register team</button>
          <button type="button" onClick={() => { setForm(EMPTY); setTouched({}); }}>Reset</button>
        </div>
      </form>
      {submitted && (
        <div className="card ok" id="result">
          Registered "{submitted.team}" ({submitted.members} members, {submitted.track}, {submitted.mode}) - stack: {submitted.stack.join(", ")}. Confirmation sent to {submitted.email}
        </div>
      )}
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p05
Screenshot(s): screenshots/P05_FormsLab3_errors.png, screenshots/P05_FormsLab3.png
User actions performed: clicked button[type=submit]; typed "Code Crafters" in input[name=team]; typed "Sandeep Suthar" in input[name=leader]; typed "sandeep@ddu.ac.in" in input[name=email]; typed "3" in input[name=members]; selected "Education" in select[name=track]; clicked input[value=online]; clicked input[value=React]; clicked input[value='Spring Boot']; typed "Attendance app with face check-in for labs" in textarea[name=idea]; clicked input[name=agree]; clicked button[type=submit]
--------------------------------------------------------------------------------
Screen text after the actions:
  P05 - Hackathon registration (Lab 3)
  Team name
  Leader
  Email
  Members
  Track
  -- choose --
  Health
  Education
  FinTech
  Mode
   offline online
  Tech stack
   React Spring Boot MySQL Redux
  Idea
  0 words
   I accept the hackathon rules
  Register team
  Reset
  Registered "Code Crafters" (3 members, Education, online) - stack: React, Spring Boot. Confirmation sent to sandeep@ddu.ac.in

Browser console:
  P05 submit blocked, errors: team, leader, email, track, stack, idea, agree
  P05 submitted: {"team":"Code Crafters","leader":"Sandeep Suthar","email":"sandeep@ddu.ac.in","members":3,"track":"Education","mode":"online","stack":["React","Spring Boot"],"idea":"Attendance app with face check-in for labs","agree":true}
*/
