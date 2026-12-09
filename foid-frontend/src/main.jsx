import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import "./index.css";
import App from "./App.jsx";

// main.jsx: wrap with <HelmetProvider> around <BrowserRouter>
import { HelmetProvider } from "react-helmet-async";

// in each page
import { Helmet } from "react-helmet-async";
<Helmet>
  <title>Events | FOID</title>
  <meta name="description" content="Upcoming FOID community events." />
</Helmet>

createRoot(document.getElementById("root")).render(
    <StrictMode>
      <App />
    </StrictMode>
);
