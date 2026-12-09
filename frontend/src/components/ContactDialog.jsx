import { useEffect, useState } from "react";

const blank = { firstName: "", lastName: "", title: "", emails: [{ email: "", label: "Work" }], phones: [{ phone: "", label: "Mobile" }] };

export default function ContactDialog({ contact, onClose, onSave }) {
  const [form, setForm] = useState(blank);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!contact) {
      setForm(blank);
      return;
    }
    setForm({
      firstName: contact.firstName || "",
      lastName: contact.lastName || "",
      title: contact.title || "",
      emails: contact.emails?.length ? contact.emails.map(({ email, label }) => ({ email, label })) : [],
      phones: contact.phones?.length ? contact.phones.map(({ phone, label }) => ({ phone, label })) : [],
    });
  }, [contact]);

  function changeField(event) {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  }

  function changeEntry(type, index, field, value) {
    setForm((current) => ({
      ...current,
      [type]: current[type].map((entry, i) => i === index ? { ...entry, [field]: value } : entry),
    }));
  }

  function addEntry(type) {
    if (form[type].length >= 20) return;
    setForm((current) => ({ ...current, [type]: [...current[type], type === "emails" ? { email: "", label: "Work" } : { phone: "", label: "Mobile" }] }));
  }

  function removeEntry(type, index) {
    setForm((current) => ({ ...current, [type]: current[type].filter((_, i) => i !== index) }));
  }

  async function submit(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    try {
      await onSave({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        title: form.title.trim(),
        emails: form.emails.filter((entry) => entry.email.trim()).map((entry) => ({ email: entry.email.trim(), label: entry.label.trim() || "Other" })),
        phones: form.phones.filter((entry) => entry.phone.trim()).map((entry) => ({ phone: entry.phone.trim(), label: entry.label.trim() || "Other" })),
      });
      onClose();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose(); }}>
      <section className="modal-card" role="dialog" aria-modal="true" aria-labelledby="contact-dialog-title">
        <div className="modal-heading"><div><p className="eyebrow">{contact ? "UPDATE DETAILS" : "NEW CONNECTION"}</p><h2 id="contact-dialog-title">{contact ? "Edit contact" : "Add a contact"}</h2></div><button className="icon-button" onClick={onClose} aria-label="Close dialog">×</button></div>
        <form onSubmit={submit} className="stack-form">
          <div className="field-row">
            <label>First name<input name="firstName" value={form.firstName} onChange={changeField} required maxLength="80" /></label>
            <label>Last name<input name="lastName" value={form.lastName} onChange={changeField} required maxLength="80" /></label>
          </div>
          <label>Job title / relationship<input name="title" value={form.title} onChange={changeField} maxLength="120" placeholder="e.g. Product Designer" /></label>
          <div className="repeat-section">
            <div className="repeat-heading"><strong>Email addresses</strong><button type="button" className="text-button" onClick={() => addEntry("emails")}>+ Add email</button></div>
            {form.emails.map((entry, index) => <div className="repeat-row" key={index}><input aria-label="Email address" type="email" placeholder="name@example.com" value={entry.email} onChange={(event) => changeEntry("emails", index, "email", event.target.value)} /><input aria-label="Email label" className="label-input" placeholder="Label" value={entry.label} onChange={(event) => changeEntry("emails", index, "label", event.target.value)} /><button type="button" className="remove-button" onClick={() => removeEntry("emails", index)} aria-label="Remove email">×</button></div>)}
          </div>
          <div className="repeat-section">
            <div className="repeat-heading"><strong>Phone numbers</strong><button type="button" className="text-button" onClick={() => addEntry("phones")}>+ Add phone</button></div>
            {form.phones.map((entry, index) => <div className="repeat-row" key={index}><input aria-label="Phone number" placeholder="+1 555 000 0000" value={entry.phone} onChange={(event) => changeEntry("phones", index, "phone", event.target.value)} /><input aria-label="Phone label" className="label-input" placeholder="Label" value={entry.label} onChange={(event) => changeEntry("phones", index, "label", event.target.value)} /><button type="button" className="remove-button" onClick={() => removeEntry("phones", index)} aria-label="Remove phone">×</button></div>)}
          </div>
          {error && <div className="alert error" role="alert">{error}</div>}
          <div className="modal-actions"><button type="button" className="secondary-button" onClick={onClose}>Cancel</button><button className="primary-button" type="submit" disabled={busy}>{busy ? "Saving..." : contact ? "Save changes" : "Create contact"}</button></div>
        </form>
      </section>
    </div>
  );
}
