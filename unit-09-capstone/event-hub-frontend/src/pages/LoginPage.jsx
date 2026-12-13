/**
 * Login form: dispatches the login thunk; on success goes back to the page the user wanted.
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { clearError, login } from "../store/authSlice.js";

export default function LoginPage() {
  const [form, setForm] = useState({ username: "", password: "" });
  const { status, error, user } = useSelector(s => s.auth);
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const from = useLocation().state?.from || "/";

  useEffect(() => { dispatch(clearError()); }, [dispatch]);
  useEffect(() => { if (user) navigate(from, { replace: true }); }, [user, from, navigate]);

  const submit = e => { e.preventDefault(); dispatch(login(form)); };
  return (
    <form className="card narrow" onSubmit={submit}>
      <h1>Login</h1>
      {error && <p className="msg error" id="login-error">{error.message}</p>}
      <label>Username<input id="username" value={form.username} onChange={e => setForm({ ...form, username: e.target.value })} /></label>
      <label>Password<input id="password" type="password" value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></label>
      <button className="primary" id="login-btn" disabled={status === "loading"}>{status === "loading" ? "Signing in..." : "Login"}</button>
      <p className="muted">Demo: sandeep / Student@123 · admin / Admin@123. New here? <Link to="/signup">Create an account</Link></p>
    </form>
  );
}
