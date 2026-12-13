/**
 * Top navigation; links change with the login state and role (read from Redux).
 * Author: sandeeprsuthar
 */
import { Link, NavLink, useNavigate } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import { logout } from "../store/authSlice.js";

export default function Navbar() {
  const user = useSelector(s => s.auth.user);
  const dispatch = useDispatch();
  const navigate = useNavigate();
  return (
    <header className="nav">
      <Link to="/" className="brand">🎓 Campus Event Hub</Link>
      <nav>
        <NavLink to="/" end>Events</NavLink>
        {user && <NavLink to="/my-events">My events</NavLink>}
        {user?.role === "ADMIN" && <NavLink to="/admin">Admin</NavLink>}
      </nav>
      <div className="user">
        {user ? (
          <>
            <span id="whoami">{user.fullName} <small className="role">{user.role}</small></span>
            <button id="logout" onClick={() => { dispatch(logout()); navigate("/"); }}>Logout</button>
          </>
        ) : (
          <>
            <NavLink to="/login" id="nav-login">Login</NavLink>
            <NavLink to="/signup">Sign up</NavLink>
          </>
        )}
      </div>
    </header>
  );
}
