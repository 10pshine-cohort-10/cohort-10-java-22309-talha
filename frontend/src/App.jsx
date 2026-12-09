import { useCallback, useEffect, useMemo, useState } from "react";
import AuthScreen from "./components/AuthScreen.jsx";
import ContactDialog from "./components/ContactDialog.jsx";
import { AuthProvider, useAuth } from "./context/AuthContext.jsx";
import { authApi, contactsApi } from "./lib/api.js";

function initials(contact) {
  return `${contact.firstName?.[0] || ""}${contact.lastName?.[0] || ""}`.toUpperCase();
}

function Dashboard() {
  const { user, logout } = useAuth();
  const [pageData, setPageData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0, last: true });
  const [searchInput, setSearchInput] = useState("");
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(0);
  const [dialogContact, setDialogContact] = useState(undefined);
  const [selected, setSelected] = useState(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(true);
  const [profileOpen, setProfileOpen] = useState(false);
  const [passwordForm, setPasswordForm] = useState({ currentPassword: "", newPassword: "" });

  const loadContacts = useCallback(async () => {
    setBusy(true);
    setError("");
    try {
      const result = await contactsApi.list({ search, page, size: 10 });
      setPageData(result);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }, [search, page]);

  useEffect(() => { loadContacts(); }, [loadContacts]);

  const contacts = pageData.content || [];
  const totalContacts = pageData.totalElements || 0;
  const countLabel = useMemo(() => `${totalContacts} ${totalContacts === 1 ? "contact" : "contacts"}`, [totalContacts]);

  async function saveContact(data) {
    if (dialogContact?.id) await contactsApi.update(dialogContact.id, data);
    else await contactsApi.create(data);
    setNotice(dialogContact?.id ? "Contact updated successfully." : "Contact created successfully.");
    setDialogContact(undefined);
    await loadContacts();
  }

  async function deleteContact(contact) {
    if (!window.confirm(`Delete ${contact.firstName} ${contact.lastName}? This cannot be undone.`)) return;
    try {
      await contactsApi.remove(contact.id);
      if (selected?.id === contact.id) setSelected(null);
      setNotice("Contact deleted.");
      if (contacts.length === 1 && page > 0) setPage((current) => current - 1);
      else await loadContacts();
    } catch (err) {
      setError(err.message);
    }
  }

  async function changePassword(event) {
    event.preventDefault();
    setError("");
    try {
      await authApi.changePassword(passwordForm);
      setPasswordForm({ currentPassword: "", newPassword: "" });
      setNotice("Password changed successfully.");
      setProfileOpen(false);
    } catch (err) {
      setError(err.message);
    }
  }

  function submitSearch(event) {
    event.preventDefault();
    setPage(0);
    setSearch(searchInput.trim());
  }

  return (
    <main className="app-shell">
      <aside className="sidebar">
        <a className="brand brand-dark" href="#"><span className="brand-mark">C</span> Contactly</a>
        <div className="sidebar-label">WORKSPACE</div>
        <div className="nav-link active"><span>▦</span> All contacts <span className="nav-count">{totalContacts}</span></div>
        <div className="sidebar-bottom"><div className="sidebar-tip"><span>✦</span><strong>Your network, simplified.</strong><p>All your important people in one place.</p></div><button className="user-menu" onClick={() => setProfileOpen((open) => !open)}><span className="avatar small">{initials(user || {}) || "U"}</span><span className="user-meta"><strong>{user?.firstName} {user?.lastName}</strong><small>My account</small></span><span>⌄</span></button></div>
      </aside>
      <section className="main-panel">
        <header className="topbar"><div className="breadcrumb">Workspace <span>/</span> <strong>All contacts</strong></div><div className="topbar-actions"><span className="online-dot"></span><span className="online-label">Your space</span><button className="avatar" onClick={() => setProfileOpen((open) => !open)}>{initials(user || {}) || "U"}</button></div></header>
        <div className="content-wrap">
          <div className="page-heading"><div><p className="eyebrow">YOUR PERSONAL DIRECTORY</p><h1>Contacts</h1><p className="muted">Keep every important connection close.</p></div><button className="primary-button add-button" onClick={() => setDialogContact(null)}>＋ <span>Add contact</span></button></div>
          <div className="stats-row"><div className="stat-card"><span className="stat-icon">♧</span><div><strong>{totalContacts}</strong><small>Total contacts</small></div></div><div className="stat-card"><span className="stat-icon soft-blue">⌕</span><div><strong>{search ? "Filtered" : "Personal"}</strong><small>{search ? "Search results" : "Private directory"}</small></div></div></div>
          {notice && <div className="alert success">{notice}<button onClick={() => setNotice("")}>×</button></div>}
          {error && <div className="alert error">{error}<button onClick={() => setError("")}>×</button></div>}
          <section className="contacts-panel">
            <div className="panel-heading"><div><h2>All contacts</h2><p>{countLabel} in your directory</p></div><form className="search-form" onSubmit={submitSearch}><span>⌕</span><input aria-label="Search contacts" placeholder="Search by name..." value={searchInput} onChange={(event) => setSearchInput(event.target.value)} /><button type="submit">Search</button></form></div>
            {busy ? <div className="loading-state">Loading your contacts...</div> : contacts.length === 0 ? <div className="empty-state"><div className="empty-icon">♧</div><h3>{search ? "No matching contacts" : "Your directory is waiting"}</h3><p>{search ? "Try another name or clear your search." : "Add your first contact to start building your personal directory."}</p>{search ? <button className="secondary-button" onClick={() => { setSearchInput(""); setSearch(""); setPage(0); }}>Clear search</button> : <button className="primary-button" onClick={() => setDialogContact(null)}>＋ Add your first contact</button>}</div> : <>
              <div className="contact-list">{contacts.map((contact) => <article className={selected?.id === contact.id ? "contact-row selected" : "contact-row"} key={contact.id} onClick={() => setSelected(selected?.id === contact.id ? null : contact)}><div className="avatar contact-avatar">{initials(contact)}</div><div className="contact-main"><strong>{contact.firstName} {contact.lastName}</strong><span>{contact.title || "No title added"}</span></div><div className="contact-details"><span>{contact.emails?.[0]?.email || "No email"}</span><small>{contact.phones?.[0]?.phone || "No phone number"}</small></div><div className="contact-label">{contact.emails?.length || 0} email · {contact.phones?.length || 0} phone</div><div className="row-actions"><button title="Edit contact" onClick={(event) => { event.stopPropagation(); setDialogContact(contact); }}>✎</button><button title="Delete contact" onClick={(event) => { event.stopPropagation(); deleteContact(contact); }}>×</button></div></article>)}</div>
              {selected && <section className="detail-panel"><div className="detail-title"><div><p className="eyebrow">CONTACT PROFILE</p><h3>{selected.firstName} {selected.lastName}</h3><p className="muted">{selected.title || "No title added"}</p></div><button className="icon-button" onClick={() => setSelected(null)}>×</button></div><div className="detail-columns"><div><strong>Email addresses</strong>{selected.emails?.length ? selected.emails.map((item) => <p key={item.id}>{item.email} <span className="detail-tag">{item.label}</span></p>) : <p className="muted">No email addresses</p>}</div><div><strong>Phone numbers</strong>{selected.phones?.length ? selected.phones.map((item) => <p key={item.id}>{item.phone} <span className="detail-tag">{item.label}</span></p>) : <p className="muted">No phone numbers</p>}</div></div></section>}
              <div className="pagination"><span>Page {page + 1} of {Math.max(pageData.totalPages || 1, 1)}</span><div><button className="secondary-button" disabled={page === 0} onClick={() => setPage((current) => Math.max(0, current - 1))}>← Previous</button><button className="secondary-button" disabled={pageData.last || pageData.totalPages === 0} onClick={() => setPage((current) => current + 1)}>Next →</button></div></div>
            </>}
          </section>
        </div>
      </section>
      {profileOpen && <div className="profile-popover"><div className="profile-popover-head"><span className="avatar">{initials(user || {})}</span><div><strong>{user?.firstName} {user?.lastName}</strong><small>{user?.email || user?.phone}</small></div></div><form onSubmit={changePassword} className="stack-form"><strong className="form-section-title">Change password</strong><label>Current password<input type="password" value={passwordForm.currentPassword} onChange={(event) => setPasswordForm((value) => ({ ...value, currentPassword: event.target.value }))} required /></label><label>New password<input type="password" minLength="8" value={passwordForm.newPassword} onChange={(event) => setPasswordForm((value) => ({ ...value, newPassword: event.target.value }))} required /></label><button className="primary-button full-button" type="submit">Update password</button></form><button className="logout-button" onClick={logout}>Sign out</button></div>}
      {dialogContact !== undefined && <ContactDialog contact={dialogContact} onClose={() => setDialogContact(undefined)} onSave={saveContact} />}
    </main>
  );
}

function AppContent() {
  const { user, loading } = useAuth();
  if (loading) return <div className="boot-screen">Loading Contactly...</div>;
  return user ? <Dashboard /> : <AuthScreen />;
}

export default function App() {
  return <AuthProvider><AppContent /></AuthProvider>;
}
