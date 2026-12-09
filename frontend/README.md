# Frontend

React 19 application powered by Vite.

## Requirements
- Node.js 20+
- npm
- Backend API running (default: `http://localhost:8080`)

## Setup
```bash
npm install
cp .env.example .env
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`).

## Configuration
Set `VITE_API_BASE_URL` in `.env` to the backend API base URL. The default is `http://localhost:8080/api`.

## Available Screens
- Sign in with email or phone number
- Create an account with at least one contact method
- View, search, and paginate the signed-in user's contacts
- Create and edit contacts with multiple labeled email addresses and phone numbers
- View a contact's full details and delete contacts
- Change the account password and sign out

The access token is stored in browser local storage and attached to protected API requests as a bearer token.

## Scripts
- `npm run dev` — start the local development server
- `npm run build` — create a production build in `dist/`
- `npm run preview` — preview the production build locally
