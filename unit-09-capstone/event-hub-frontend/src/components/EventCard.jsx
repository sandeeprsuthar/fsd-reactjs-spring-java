/**
 * One event with a seat bar and the right button for the current user.
 * Author: sandeeprsuthar
 */
const ICONS = { HACKATHON: "💻", WORKSHOP: "🛠️", SEMINAR: "🎤", FEST: "🎉" };

export function formatDate(iso) {
  return new Date(iso).toLocaleString("en-IN", { day: "2-digit", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit" });
}

export default function EventCard({ event, user, onBook, onCancel, onLogin }) {
  const pct = Math.round((event.registered / event.seats) * 100);
  const full = event.seatsLeft === 0;
  let action;
  if (!user) action = <button onClick={onLogin}>Login to register</button>;
  else if (user.role === "ADMIN") action = <span className="muted">{event.registered} registered</span>;
  else if (event.registeredByMe) action = <button className="danger" id={`cancel-${event.id}`} onClick={() => onCancel(event.id)}>Cancel my seat</button>;
  else action = <button className="primary" id={`book-${event.id}`} disabled={full} onClick={() => onBook(event.id)}>{full ? "Full" : "Register"}</button>;

  return (
    <article className={"card event" + (event.registeredByMe ? " mine" : "")}>
      <div className="row space">
        <span className="badge">{ICONS[event.category]} {event.category}</span>
        {event.registeredByMe && <span className="badge ok">✓ Registered</span>}
      </div>
      <h3>{event.title}</h3>
      <p className="muted">{event.description}</p>
      <p>📅 {formatDate(event.startsAt)}<br />📍 {event.venue}</p>
      <div className="bar"><div style={{ width: pct + "%", background: full ? "#dc2626" : pct > 70 ? "#f59e0b" : "#16a34a" }} /></div>
      <p className="muted">{event.seatsLeft} of {event.seats} seats left</p>
      {action}
    </article>
  );
}
