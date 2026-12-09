import React, { lazy, Suspense } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from "react-router-dom";

import Navbar from "./components/common/Navbar/Navbar";
import Footer from "./components/common/Footer/Footer";

import NavbarUpperPart from "./components/NavbarUpperPart";
import AboutUs from "./components/AboutUs";
import Ourteam from "./components/Ourteam";

import Learnsection from "./components/home/learnSection/Learnsection";
import Event from "./components/home/EventSection/Event";

// Lazy Loading
const Mainevent = lazy(() => import("./pages/Events/Mainevent"));
const MainaboutUs = lazy(() => import("./pages/AboutUs/MainaboutUs"));
const MainEducation = lazy(() => import("./pages/Education/MainEducation"));

const Login = lazy(() => import("./pages/Login/Login"));
const SignUp = lazy(() => import("./pages/Signup/Signup"));

const JoiningForm = lazy(() => import("./components/JoiningForm"));
const NotFound = lazy(() => import("./pages/Errors/NotFound"));

export default function App() {
  return (
    <BrowserRouter>
      <div className="foid-app">

        <NavbarUpperPart />
        <Navbar />

        <Suspense
          fallback={
            <p style={{ padding: "2rem" }}>
              Loading...
            </p>
          }
        >

          <Routes>

            <Route
              path="/"
              element={
                <>
                  <Learnsection />
                  <Event />
                  <AboutUs />
                  <Ourteam />
                </>
              }
            />

            <Route path="/education" element={<MainEducation />} />

            <Route path="/events" element={<Mainevent />} />

            <Route path="/about" element={<MainaboutUs />} />

            <Route path="/login" element={<Login />} />

            <Route path="/signup" element={<SignUp />} />

            <Route path="/joining-form" element={<JoiningForm />} />

            <Route path="*" element={<NotFound />} />

          </Routes>

        </Suspense>

        <Footer />

      </div>
    </BrowserRouter>
  );
}
