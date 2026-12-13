/**
 * Admin dashboard: create an event (validated by the server), delete events and view attendee lists.
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import client, { apiError } from "../api/client.js";
import { createEvent, deleteEvent, fetchEvents } from "../store/eventsSlice.js";

const EMPTY = { title: "", description: "", category: "WORKSHOP", venue: "", startsAt: "2027-02-01T10:00", seats: 30 };

export default function AdminPage() {
  const dispatch = useDispatch();
  const { list, message } = useSelector(s => s.events);
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [attendees, setAttendees] = useState(null);

  useEffect(() => { dispatch(fetchEvents()); }, [dispatch]);

  const submit = async e => {
    e.preventDefault();
    const res = await dispatch(createEvent({ ...form, seats: Number(form.seats) }));
    if (createEvent.fulfilled.match(res)) { setForm(EMPTY); setErrors({}); } else setErrors(res.payload.fieldErrors || {});
  };

  const showAttendees = async ev => {
    try { setAttendees({ title: ev.title, rows: (await client.get(`/events/${ev.id}/attendees`)).data }); }
    catch (err) { setAttendees({ title: ev.title, rows: [], error: apiError(err).message }); }
  };

  const input = (name, label, type = "text") => (
    <label>{label}<input id={"ev-" + name} type={type} value={form[name]} onChange={e => setForm({ ...form, [name]: e.target.value })} />
      {errors[name] && <span className="field-error">{errors[name]}</span>}</label>
  );

  return (
    <>
      <h1>Admin dashboard</h1>
      {message && <p className={"msg " + message.type} id="message">{message.text}</p>}
      <div className="two-col">
        <form className="card" onSubmit={submit}>
          <h3>Create event</h3>
          {input("title", "Title")}
          {input("description", "Description")}
          <label>Category<select id="ev-category" value={form.category} onChange={e => setForm({ ...form, category: e.target.value })}>
            {["HACKATHON", "WORKSHOP", "SEMINAR", "FEST"].map(c => <option key={c}>{c}</option>)}</select></label>
          {input("venue", "Venue")}
          {input("startsAt", "Starts at", "datetime-local")}
          {input("seats", "Seats", "number")}
          <button className="primary" id="ev-create">Create event</button>
        </form>
        <div className="card">
          <h3>All events</h3>
          <table id="admin-table">
            <thead><tr><th>Event</th><th>Booked</th><th></th></tr></thead>
            <tbody>{list.map(ev => (
              <tr key={ev.id}><td>{ev.title}</td><td>{ev.registered}/{ev.seats}</td>
                <td><button id={"att-" + ev.id} onClick={() => showAttendees(ev)}>Attendees</button>{" "}
                  <button className="danger" id={"del-" + ev.id} onClick={() => dispatch(deleteEvent(ev.id))}>Delete</button></td></tr>
            ))}</tbody>
          </table>
          {attendees && (
            <div id="attendees">
              <h4>Attendees - {attendees.title}</h4>
              {attendees.rows.length === 0 ? <p className="muted">No registrations yet.</p> :
                <ol>{attendees.rows.map(a => <li key={a.username}>{a.fullName} ({a.branch}) - @{a.username}</li>)}</ol>}
            </div>
          )}
        </div>
      </div>
    </>
  );
}
