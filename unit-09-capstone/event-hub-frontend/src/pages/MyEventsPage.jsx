/**
 * Registrations of the logged-in user (GET /api/my/registrations with the JWT).
 * Author: sandeeprsuthar
 */
import { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchMine } from "../store/eventsSlice.js";
import { formatDate } from "../components/EventCard.jsx";

export default function MyEventsPage() {
  const dispatch = useDispatch();
  const mine = useSelector(s => s.events.mine);
  const user = useSelector(s => s.auth.user);
  useEffect(() => { dispatch(fetchMine()); }, [dispatch]);
  return (
    <>
      <h1>My events</h1>
      <p className="muted">Hello {user.fullName}, you are registered for {mine.length} event(s).</p>
      <table id="my-table">
        <thead><tr><th>Event</th><th>When</th><th>Venue</th><th>Registered on</th></tr></thead>
        <tbody>{mine.map(r => <tr key={r.eventId}><td>{r.eventTitle}</td><td>{formatDate(r.startsAt)}</td><td>{r.venue}</td><td>{formatDate(r.registeredAt)}</td></tr>)}</tbody>
      </table>
    </>
  );
}
