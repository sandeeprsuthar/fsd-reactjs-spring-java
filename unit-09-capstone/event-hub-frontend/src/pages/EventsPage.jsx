/**
 * Home page: loads events once (useEffect + thunk), filters by category (Redux state), books/cancels seats.
 * Author: sandeeprsuthar
 */
import { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import EventCard from "../components/EventCard.jsx";
import { bookSeat, cancelSeat, clearMessage, fetchEvents, setCategory } from "../store/eventsSlice.js";

const CATEGORIES = ["ALL", "HACKATHON", "WORKSHOP", "SEMINAR", "FEST"];

export default function EventsPage() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { list, status, message, category } = useSelector(s => s.events);
  const user = useSelector(s => s.auth.user);

  useEffect(() => { dispatch(fetchEvents()); }, [dispatch, user]);          // reload when login state changes
  useEffect(() => {
    if (!message) return;
    const t = setTimeout(() => dispatch(clearMessage()), 4000);
    return () => clearTimeout(t);
  }, [message, dispatch]);

  const shown = list.filter(e => category === "ALL" || e.category === category);
  return (
    <>
      <h1>Upcoming events</h1>
      {message && <p className={"msg " + message.type} id="message">{message.text}</p>}
      <div className="row">
        {CATEGORIES.map(c => (
          <button key={c} id={"cat-" + c} className={c === category ? "primary" : ""} onClick={() => dispatch(setCategory(c))}>{c}</button>
        ))}
      </div>
      {status === "loading" && <p>Loading events...</p>}
      <div className="grid">
        {shown.map(e => (
          <EventCard key={e.id} event={e} user={user} onBook={id => dispatch(bookSeat(id))} onCancel={id => dispatch(cancelSeat(id))}
            onLogin={() => navigate("/login", { state: { from: "/" } })} />
        ))}
      </div>
      {status === "ready" && shown.length === 0 && <p className="muted">No events in this category.</p>}
    </>
  );
}
