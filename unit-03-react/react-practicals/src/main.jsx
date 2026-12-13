/**
 * Application entry point: mounts <App/> inside the router.
 * StrictMode runs effects twice in development (npm run dev) to find bugs, so some console logs appear twice there.
 * Author: sandeeprsuthar
 */
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import App from "./App.jsx";
import "./styles.css";

createRoot(document.getElementById("root")).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>
);
