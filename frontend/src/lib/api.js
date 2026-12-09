const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";
const TOKEN_KEY = "contact_manager_token";

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function saveToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
}

function notifyUnauthorized() {
  clearToken();
  window.dispatchEvent(new Event("contact-manager:unauthorized"));
}

export async function apiRequest(path, options = {}) {
  const headers = new Headers(options.headers || {});
  if (options.body && !(options.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }
  const token = getToken();
  if (token) headers.set("Authorization", `Bearer ${token}`);

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  } catch {
    throw new Error("Unable to connect to the server. Check that the backend is running.");
  }

  if (response.status === 204) return null;
  const contentType = response.headers.get("content-type") || "";
  let payload;
  try {
    payload = contentType.includes("application/json") ? await response.json() : await response.text();
  } catch {
    payload = null;
  }

  if (!response.ok) {
    if (response.status === 401) notifyUnauthorized();
    const validationMessage = payload?.validationErrors
      ? Object.entries(payload.validationErrors).map(([field, message]) => `${field}: ${message}`).join(" · ")
      : "";
    const message = typeof payload === "string"
      ? payload
      : validationMessage || payload?.message || payload?.error || "The request could not be completed.";
    throw new Error(message);
  }
  return payload;
}

export const authApi = {
  login: (data) => apiRequest("/auth/login", { method: "POST", body: JSON.stringify(data) }),
  register: (data) => apiRequest("/auth/register", { method: "POST", body: JSON.stringify(data) }),
  profile: () => apiRequest("/auth/profile"),
  changePassword: (data) => apiRequest("/auth/password", { method: "PUT", body: JSON.stringify(data) }),
};

export const contactsApi = {
  list: ({ search = "", page = 0, size = 10 } = {}) =>
    apiRequest(`/contacts?search=${encodeURIComponent(search)}&page=${page}&size=${size}`),
  get: (id) => apiRequest(`/contacts/${id}`),
  create: (data) => apiRequest("/contacts", { method: "POST", body: JSON.stringify(data) }),
  update: (id, data) => apiRequest(`/contacts/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id) => apiRequest(`/contacts/${id}`, { method: "DELETE" }),
};
