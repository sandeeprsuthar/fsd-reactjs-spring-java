/**
 * Student sign-up. Server-side validation errors (fieldErrors) are shown under each field.
 * Author: sandeeprsuthar
 */
import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import { clearError, signup } from "../store/authSlice.js";

export default function SignupPage() {
  const [form, setForm] = useState({ fullName: "", username: "", password: "", branch: "IT" });
  const { status, error, user } = useSelector(s => s.auth);
  const dispatch = useDispatch();
  const navigate = useNavigate();
  useEffect(() => { dispatch(clearError()); }, [dispatch]);
  useEffect(() => { if (user) navigate("/", { replace: true }); }, [user, navigate]);

  const field = (name, label, type = "text") => (
    <label>{label}
      <input id={"su-" + name} type={type} value={form[name]} onChange={e => setForm({ ...form, [name]: e.target.value })} />
      {error?.fieldErrors?.[name] && <span className="field-error">{error.fieldErrors[name]}</span>}
    </label>
  );
  return (
    <form className="card narrow" onSubmit={e => { e.preventDefault(); dispatch(signup(form)); }}>
      <h1>Create student account</h1>
      {error && <p className="msg error" id="signup-error">{error.message}</p>}
      {field("fullName", "Full name")}
      {field("username", "Username")}
      {field("password", "Password", "password")}
      <label>Branch
        <select id="su-branch" value={form.branch} onChange={e => setForm({ ...form, branch: e.target.value })}>
          {["IT", "CE", "EC", "ME"].map(b => <option key={b}>{b}</option>)}
        </select>
      </label>
      <button className="primary" id="signup-btn" disabled={status === "loading"}>Sign up</button>
    </form>
  );
}
