/**
 * Route guard: not logged in -> /login (remembering where the user wanted to go); wrong role -> home.
 * If the user logs out while on this page, go home instead of showing the login form.
 * (The real protection is on the server; this only improves the user experience.)
 * Author: sandeeprsuthar
 */
import { useRef } from "react";
import { Navigate, useLocation } from "react-router-dom";
import { useSelector } from "react-redux";

export default function ProtectedRoute({ role, children }) {
  const user = useSelector(s => s.auth.user);
  const location = useLocation();
  const wasLoggedIn = useRef(false);
  if (user) wasLoggedIn.current = true;
  if (!user) {
    return wasLoggedIn.current ? <Navigate to="/" replace /> : <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }
  if (role && user.role !== role) return <Navigate to="/" replace />;
  return children;
}
