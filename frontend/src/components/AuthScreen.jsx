import { useState } from "react";
import { useAuth } from "../context/AuthContext.jsx";

export default function AuthScreen() {
  const { login, register } = useAuth();
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ firstName: "", lastName: "", identifier: "", email: "", phone: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const isRegister = mode === "register";

  function update(event) {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  }

  async function submit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      if (isRegister) {
        await register({
          firstName: form.firstName.trim(),
          lastName: form.lastName.trim(),
          email: form.email.trim() || null,
          phone: form.phone.trim() || null,
          password: form.password,
        });
      } else {
        await login(form.identifier.trim(), form.password);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth-layout">
      <section className="auth-aside">
        <div className="brand brand-light"><span className="brand-mark">C</span> Contactly</div>
        <div className="aside-copy">
          <span className="eyebrow">A CLEARER WAY TO CONNECT</span>
          <h1>Every connection, in its place.</h1>
          <p>Keep the people who matter organized, accessible, and always within reach.</p>
          <div className="aside-note"><span>✦</span> Simple. Personal. Organized.</div>
        </div>
        <span className="aside-footer">CONTACT MANAGEMENT</span>
      </section>
      <section className="auth-main">
        <div className="auth-card">
          <div className="brand brand-dark"><span className="brand-mark">C</span> Contactly</div>
          <p className="eyebrow">{isRegister ? "GET STARTED" : "WELCOME BACK"}</p>
          <h2>{isRegister ? "Create your account" : "Sign in to your account"}</h2>
          <p className="muted">{isRegister ? "A few details and you're ready to go." : "Your contacts are waiting for you."}</p>
          <div className="auth-tabs">
            <button className={mode === "login" ? "active" : ""} onClick={() => { setMode("login"); setError(""); }}>Sign in</button>
            <button className={mode === "register" ? "active" : ""} onClick={() => { setMode("register"); setError(""); }}>Create account</button>
          </div>
          <form onSubmit={submit} className="stack-form">
            {isRegister && <div className="field-row">
              <label>First name<input name="firstName" value={form.firstName} onChange={update} required maxLength="80" autoComplete="given-name" /></label>
              <label>Last name<input name="lastName" value={form.lastName} onChange={update} required maxLength="80" autoComplete="family-name" /></label>
            </div>}
            {isRegister ? <>
              <label>Email address <span className="optional">optional</span><input name="email" type="email" value={form.email} onChange={update} autoComplete="email" placeholder="you@example.com" /></label>
              <label>Phone number <span className="optional">optional</span><input name="phone" value={form.phone} onChange={update} autoComplete="tel" placeholder="+1 555 000 0000" /></label>
              <p className="field-hint">Provide at least one: email or phone number.</p>
            </> : <label>Email or phone number<input name="identifier" value={form.identifier} onChange={update} required autoComplete="username" placeholder="Enter your email or phone" /></label>}
            <label>Password<input name="password" type="password" value={form.password} onChange={update} required minLength="8" autoComplete={isRegister ? "new-password" : "current-password"} /></label>
            {error && <div className="alert error" role="alert">{error}</div>}
            <button className="primary-button full-button" type="submit" disabled={busy}>{busy ? "Please wait..." : isRegister ? "Create account" : "Sign in"} <span>→</span></button>
          </form>
          <p className="auth-legal">Your information is securely managed and only visible to you.</p>
        </div>
      </section>
    </main>
  );
}
