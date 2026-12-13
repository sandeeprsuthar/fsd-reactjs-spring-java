/**
 * Capstone - Campus Event Hub front end: routes and layout.
 *   /            events (public)
 *   /login       login form           /signup   student sign-up
 *   /my-events   my registrations (logged-in users only)
 *   /admin       create events + attendee lists (ADMIN only)
 * Author: sandeeprsuthar
 */
import { Navigate, Route, Routes } from "react-router-dom";
import Navbar from "./components/Navbar.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";
import EventsPage from "./pages/EventsPage.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import SignupPage from "./pages/SignupPage.jsx";
import MyEventsPage from "./pages/MyEventsPage.jsx";
import AdminPage from "./pages/AdminPage.jsx";

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<EventsPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/signup" element={<SignupPage />} />
          <Route path="/my-events" element={<ProtectedRoute><MyEventsPage /></ProtectedRoute>} />
          <Route path="/admin" element={<ProtectedRoute role="ADMIN"><AdminPage /></ProtectedRoute>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: start the backend (port 8080), then in event-hub-frontend: npm install, npm run dev -> http://localhost:5173
Screenshots: screenshots/capstone_1_guest_events.png, screenshots/capstone_2_login_error.png, screenshots/capstone_3_booked.png, screenshots/capstone_4_my_events.png, screenshots/capstone_5_signup_errors.png, screenshots/capstone_6_admin.png, screenshots/capstone_7_final.png
--------------------------------------------------------------------------------
--- 1) Home page as a guest: events loaded from GET /api/events
    URL: /
    | Upcoming events
    | ALL
    | HACKATHON
    | WORKSHOP
    | SEMINAR
    | FEST
    | 🛠️ WORKSHOP
    | Spring Boot + React Workshop
    | Hands-on: REST API with Spring Boot, front end with React and JWT login.
    | 📅 09 Jan 2027, 10:00 am
    | 📍 Lab C-204
    | 1 of 3 seats left
    | Login to register
    | 🎤 SEMINAR
    | AI in Healthcare - Guest Seminar
    | Talk by an industry expert on ML models used in hospitals.
    | 📅 15 Jan 2027, 02:30 pm
    | 📍 Main Auditorium
    | 200 of 200 seats left
    | Login to register
    | 💻 HACKATHON
    | Code Sprint 24h Hackathon
    | Build a full stack app in 24 hours. Teams of 2-4. Prizes worth Rs. 50,000.
    | 📅 22 Jan 2027, 09:00 am
    | 📍 IT Seminar Hall
    | 59 of 60 seats left
    | Login to register
    | 🎉 FEST
    | Tech Fest 2027 - Robo Race
    | Line-follower and maze robots compete for the trophy.
    | 📅 12 Feb 2027, 11:00 am
    | 📍 Sports Ground
    | 40 of 40 seats left
    | Login to register
--- 2) 'Login to register' -> /login, wrong password -> server message
    URL: /login
    | Login
    | Wrong username or password
    | Username
    | Password
    | Login
    | Demo: sandeep / Student@123 · admin / Admin@123. New here? Create an account
--- 3) Correct password -> JWT saved in Redux + localStorage, back to events. Navbar: Sandeep Suthar STUDENT
--- 4) Sandeep books the LAST workshop seat and the hackathon
    URL: /
    | Upcoming events
    | Seat booked for Code Sprint 24h Hackathon
    | ALL
    | HACKATHON
    | WORKSHOP
    | SEMINAR
    | FEST
    | 🛠️ WORKSHOP
    | ✓ Registered
    | Spring Boot + React Workshop
    | Hands-on: REST API with Spring Boot, front end with React and JWT login.
    | 📅 09 Jan 2027, 10:00 am
    | 📍 Lab C-204
    | 0 of 3 seats left
    | Cancel my seat
    | 🎤 SEMINAR
    | AI in Healthcare - Guest Seminar
    | Talk by an industry expert on ML models used in hospitals.
    | 📅 15 Jan 2027, 02:30 pm
    | 📍 Main Auditorium
    | 200 of 200 seats left
    | Register
    | 💻 HACKATHON
    | ✓ Registered
    | Code Sprint 24h Hackathon
    | Build a full stack app in 24 hours. Teams of 2-4. Prizes worth Rs. 50,000.
    | 📅 22 Jan 2027, 09:00 am
    | 📍 IT Seminar Hall
    | 58 of 60 seats left
    | Cancel my seat
    | 🎉 FEST
    | Tech Fest 2027 - Robo Race
    | Line-follower and maze robots compete for the trophy.
    | 📅 12 Feb 2027, 11:00 am
    | 📍 Sports Ground
    | 40 of 40 seats left
    | Register
--- 5) Category filter WORKSHOP (Redux state)
    URL: /
    | Upcoming events
    | Seat booked for Code Sprint 24h Hackathon
    | ALL
    | HACKATHON
    | WORKSHOP
    | SEMINAR
    | FEST
    | 🛠️ WORKSHOP
    | ✓ Registered
    | Spring Boot + React Workshop
    | Hands-on: REST API with Spring Boot, front end with React and JWT login.
    | 📅 09 Jan 2027, 10:00 am
    | 📍 Lab C-204
    | 0 of 3 seats left
    | Cancel my seat
--- 6) Page refresh: still logged in as Sandeep Suthar STUDENT (token restored from localStorage)
--- 7) My events (GET /api/my/registrations with Bearer token)
    URL: /my-events
    | My events
    | Hello Sandeep Suthar, you are registered for 2 event(s).
    | Event	When	Venue	Registered on
    | Spring Boot + React Workshop	09 Jan 2027, 10:00 am	Lab C-204	13 Dec 2026, 06:01 pm
    | Code Sprint 24h Hackathon	22 Jan 2027, 09:00 am	IT Seminar Hall	13 Dec 2026, 06:01 pm
--- 8) Logged out, open /my-events directly -> ProtectedRoute redirects to /login
--- 9) Sign up with invalid data -> server fieldErrors under each field
    URL: /signup
    | Create student account
    | Please correct the highlighted fields
    | Full name
    | Username
    | use lower-case letters, digits, . or _
    | Password
    | password needs at least 8 characters
    | Branch
    | IT
    | CE
    | EC
    | ME
    | Sign up
--- 10) Valid sign-up -> logged in as Kavya Joshi STUDENT; workshop button = 'Full' (disabled: True)
--- 11) Student opens /admin -> redirected to /
--- 12) Admin: create event with bad data -> validation messages from Spring Boot
    URL: /admin
    | Create event
    | Title
    | must not be blank
    | Description
    | Category
    | HACKATHON
    | WORKSHOP
    | SEMINAR
    | FEST
    | Venue
    | must not be blank
    | Starts at
    | must be a future date
    | Seats
    | must be greater than or equal to 1
    | Create event
--- 13) Event created; attendees of the workshop (ADMIN only API)
    URL: /admin
    | Admin dashboard
    | Event "Git & GitHub Bootcamp" created
    | Create event
    | Title
    | Description
    | Category
    | HACKATHON
    | WORKSHOP
    | SEMINAR
    | FEST
    | Venue
    | Starts at
    | Seats
    | Create event
    | All events
    | Event	Booked
    | Spring Boot + React Workshop	3/3	Attendees Delete
    | AI in Healthcare - Guest Seminar	0/200	Attendees Delete
    | Code Sprint 24h Hackathon	2/60	Attendees Delete
    | Git & GitHub Bootcamp	0/50	Attendees Delete
    | Tech Fest 2027 - Robo Race	0/40	Attendees Delete
    | Attendees - Spring Boot + React Workshop
    | Priya Shah (IT) - @priya
    | Rahul Patel (CE) - @rahul
    | Sandeep Suthar (IT) - @sandeep
--- 14) Logged out - guest view of all events, including the new one
    URL: /
    | Upcoming events
    | Event "Git & GitHub Bootcamp" created
    | ALL
    | HACKATHON
    | WORKSHOP
    | SEMINAR
    | FEST
    | 🛠️ WORKSHOP
    | Spring Boot + React Workshop
    | Hands-on: REST API with Spring Boot, front end with React and JWT login.
    | 📅 09 Jan 2027, 10:00 am
    | 📍 Lab C-204
    | 0 of 3 seats left
    | Login to register
    | 🎤 SEMINAR
    | AI in Healthcare - Guest Seminar
    | Talk by an industry expert on ML models used in hospitals.
    | 📅 15 Jan 2027, 02:30 pm
    | 📍 Main Auditorium
    | 200 of 200 seats left
    | Login to register
    | 💻 HACKATHON
    | Code Sprint 24h Hackathon
    | Build a full stack app in 24 hours. Teams of 2-4. Prizes worth Rs. 50,000.
    | 📅 22 Jan 2027, 09:00 am
    | 📍 IT Seminar Hall
    | 58 of 60 seats left
    | Login to register
    | 🛠️ WORKSHOP
    | Git & GitHub Bootcamp
    | Branches, pull requests and GitHub Actions.
    | 📅 30 Jan 2027, 10:00 am
    | 📍 Lab C-101
    | 50 of 50 seats left
    | Login to register
    | 🎉 FEST
    | Tech Fest 2027 - Robo Race
    | Line-follower and maze robots compete for the trophy.
    | 📅 12 Feb 2027, 11:00 am
    | 📍 Sports Ground
    | 40 of 40 seats left
    | Login to register

Browser console errors/warnings: (expected: the wrong-password 401 and the two validation 400 responses above)
  error: Failed to load resource: the server responded with a status of 401 (Unauthorized)
  error: Failed to load resource: the server responded with a status of 400 (Bad Request)
  error: Failed to load resource: the server responded with a status of 400 (Bad Request)
*/
