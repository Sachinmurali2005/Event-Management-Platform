import React, { useState, useEffect } from "react";
import axios from "axios";
import "./App.css";

const API = "http://localhost:8080/api";

function App() {
  const [page, setPage] = useState("login");
  const [token, setToken] = useState(localStorage.getItem("token") || "");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [organizationName, setOrganizationName] = useState("");
  const [events, setEvents] = useState([]);
  const [message, setMessage] = useState("");

  const [registrations, setRegistrations] = useState([]);
  const [showRegistrations, setShowRegistrations] = useState(false);

  // TICKET MANAGEMENT
  const [selectedEventId, setSelectedEventId] = useState(null);
  const [showTickets, setShowTickets] = useState(false);
  const [eventTickets, setEventTickets] = useState([]);

  const [ticketData, setTicketData] = useState({
    ticketName: "",
    description: "",
    price: "",
    totalQuantity: ""
  });

  const [eventData, setEventData] = useState({
    eventName: "",
    description: "",
    eventDate: "",
    startTime: "",
    endTime: "",
    venue: "",
    city: "",
    category: ""
  });

  const headers = {
    Authorization: `Bearer ${token}`
  };

  // LOGIN
  const login = async (e) => {
    e.preventDefault();

    try {
      const response = await axios.post(`${API}/auth/login`, {
        email,
        password
      });

      const jwt =
        response.data.token ||
        response.data.jwt ||
        response.data.accessToken;

      if (!jwt) {
        setMessage("Login response did not contain a token.");
        return;
      }

      localStorage.setItem("token", jwt);
      setToken(jwt);
      setPage("dashboard");
      setMessage("Login successful!");

    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Login failed. Check your details."
      );
    }
  };

  // ORGANIZATION REGISTER
  const register = async (e) => {
    e.preventDefault();

    try {
      await axios.post(`${API}/organizations/register`, {
        organizationName,
        email,
        password
      });

      setMessage("Organization registered! Please login.");
      setPage("login");

    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Registration failed."
      );
    }
  };

  // LOAD ORGANIZATION EVENTS
  const loadEvents = async () => {
    try {
      const response = await axios.get(`${API}/events/all`, {
        headers
      });

      setEvents(response.data);

    } catch (error) {
      setMessage("Unable to load events. Please login again.");
    }
  };

  // LOAD REGISTRATIONS
  const loadRegistrations = async () => {
    try {
      const response = await axios.get(
        `${API}/registrations/all`,
        { headers }
      );

      setRegistrations(response.data);
      setShowRegistrations(true);
      setShowTickets(false);
      setMessage("Registrations loaded successfully!");

    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Unable to load registrations."
      );
    }
  };

  // EXPORT REGISTRATIONS CSV
  const exportRegistrations = async () => {
    try {
      const response = await axios.get(
        `${API}/registrations/export`,
        {
          headers,
          responseType: "blob"
        }
      );

      const url = window.URL.createObjectURL(
        new Blob([response.data], { type: "text/csv" })
      );

      const link = document.createElement("a");

      link.href = url;
      link.setAttribute("download", "registrations.csv");

      document.body.appendChild(link);
      link.click();
      link.remove();

      window.URL.revokeObjectURL(url);

      setMessage("CSV downloaded successfully!");

    } catch (error) {
      setMessage("CSV export failed.");
    }
  };

  // LOAD DASHBOARD
  useEffect(() => {
    if (token) {
      setPage("dashboard");
      loadEvents();
    }
  }, [token]);

  // CREATE EVENT
  const createEvent = async (e) => {
    e.preventDefault();

    try {
      await axios.post(`${API}/events/create`, eventData, {
        headers
      });

      setMessage("Event created successfully!");

      setEventData({
        eventName: "",
        description: "",
        eventDate: "",
        startTime: "",
        endTime: "",
        venue: "",
        city: "",
        category: ""
      });

      loadEvents();

    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Event creation failed."
      );
    }
  };

  // PUBLISH EVENT
  const publishEvent = async (id) => {
    try {
      await axios.put(
        `${API}/events/publish/${id}`,
        {},
        { headers }
      );

      setMessage("Event published successfully!");
      loadEvents();

    } catch (error) {
      setMessage("Unable to publish event.");
    }
  };

  // OPEN TICKET MANAGEMENT
  const manageTickets = async (eventId) => {
    setSelectedEventId(eventId);
    setShowRegistrations(false);
    setShowTickets(true);

    setTicketData({
      ticketName: "",
      description: "",
      price: "",
      totalQuantity: ""
    });

    await loadTickets(eventId);
  };

  // LOAD ORGANIZATION TICKETS
  const loadTickets = async (eventId) => {
    try {
      const response = await axios.get(
        `${API}/tickets/event/${eventId}`,
        { headers }
      );

      setEventTickets(response.data);

    } catch (error) {
      setEventTickets([]);

      setMessage(
        error.response?.data?.message ||
        "Unable to load tickets."
      );
    }
  };

  // CREATE TICKET
  const createTicket = async (e) => {
    e.preventDefault();

    try {
      const requestData = {
        ticketName: ticketData.ticketName,
        description: ticketData.description,
        price: Number(ticketData.price),
        totalQuantity: Number(ticketData.totalQuantity)
      };

      await axios.post(
        `${API}/tickets/create/${selectedEventId}`,
        requestData,
        { headers }
      );

      setMessage("Ticket created successfully!");

      setTicketData({
        ticketName: "",
        description: "",
        price: "",
        totalQuantity: ""
      });

      loadTickets(selectedEventId);

    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Ticket creation failed."
      );
    }
  };

  // CLOSE TICKET MANAGEMENT
  const closeTickets = () => {
    setShowTickets(false);
    setSelectedEventId(null);
    setEventTickets([]);
  };

  // LOGOUT
  const logout = () => {
    localStorage.removeItem("token");

    setToken("");
    setEvents([]);
    setRegistrations([]);
    setShowRegistrations(false);
    setShowTickets(false);
    setPage("login");

    setMessage("Logged out successfully.");
  };

  // PUBLIC EVENTS
  const showPublicEvents = async () => {
    try {
      const response = await axios.get(
        `${API}/events/public/all`
      );

      setEvents(response.data);
      setPage("public");

    } catch (error) {
      setMessage("Unable to load public events.");
    }
  };

  const [publicEvent, setPublicEvent] = useState(null);
  const [tickets, setTickets] = useState([]);

  const [participant, setParticipant] = useState({
    participantName: "",
    email: "",
    phone: "",
    ticketId: ""
  });

  // OPEN PUBLIC EVENT
  const openEvent = async (id) => {
    try {
      const [eventResponse, ticketResponse] = await Promise.all([
        axios.get(`${API}/events/public/${id}`),
        axios.get(`${API}/tickets/public/event/${id}`)
      ]);

      setPublicEvent(eventResponse.data);
      setTickets(ticketResponse.data);

      setParticipant({
        participantName: "",
        email: "",
        phone: "",
        ticketId: ticketResponse.data[0]?.id || ""
      });

      setPage("details");

    } catch (error) {
      setMessage("Unable to load event details or tickets.");
    }
  };

  // PARTICIPANT REGISTRATION
  const submitRegistration = async (e) => {
    e.preventDefault();

    try {
      const response = await axios.post(
        `${API}/registrations/register/${publicEvent.id}`,
        {
          ...participant,
          ticketId: Number(participant.ticketId)
        }
      );

      setMessage(
        `Registration successful! Your ID: ${response.data.registrationCode}`
      );

      setPage("success");

    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        "Registration failed."
      );
    }
  };

  return (
    <div className="app">

      {/* NAVBAR */}
      <nav className="navbar">

        <h2>
          Event<span>Sphere</span>
        </h2>

        <div>
          <button onClick={showPublicEvents}>
            Explore Events
          </button>

          {token && (
            <button onClick={() => setPage("dashboard")}>
              Dashboard
            </button>
          )}

          {token && (
            <button onClick={logout}>
              Logout
            </button>
          )}
        </div>

      </nav>

      {/* MESSAGE */}
      {message && (
        <div className="message">
          {message}
          <button onClick={() => setMessage("")}>
            ×
          </button>
        </div>
      )}

      {/* LOGIN */}
      {page === "login" && (
        <div className="auth-card">

          <h1>Welcome Back</h1>

          <p>Login to manage your events.</p>

          <form onSubmit={login}>

            <input
              type="email"
              placeholder="Organization Email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              required
            />

            <input
              type="password"
              placeholder="Password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              required
            />

            <button type="submit">
              Login
            </button>

          </form>

          <p>
            New organization?

            <span onClick={() => setPage("register")}>
              {" "}Create Account
            </span>
          </p>

        </div>
      )}

      {/* ORGANIZATION REGISTER */}
      {page === "register" && (
        <div className="auth-card">

          <h1>Create Organization</h1>

          <form onSubmit={register}>

            <input
              placeholder="Organization Name"
              value={organizationName}
              onChange={e => setOrganizationName(e.target.value)}
              required
            />

            <input
              type="email"
              placeholder="Email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              required
            />

            <input
              type="password"
              placeholder="Password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              required
            />

            <button type="submit">
              Register
            </button>

          </form>

          <p onClick={() => setPage("login")}>
            Already registered? Login
          </p>

        </div>
      )}

      {/* ORGANIZATION DASHBOARD */}
      {page === "dashboard" && (
        <main className="container">

          <h1>Organization Dashboard</h1>

          <p>Manage your events and registrations.</p>

          {/* DASHBOARD STATS */}
          <div className="stats">

            <div>
              <h2>{events.length}</h2>
              <p>Total Events</p>
            </div>

            <div>
              <h2>
                {events.filter(e => e.status === "PUBLISHED").length}
              </h2>
              <p>Published</p>
            </div>

            <div>
              <h2>
                {events.filter(e => e.status === "DRAFT").length}
              </h2>
              <p>Drafts</p>
            </div>

            <div>
              <h2>{registrations.length}</h2>
              <p>Total Registrations</p>
            </div>

          </div>

          {/* CREATE EVENT */}
          <h2>Create New Event</h2>

          <form className="event-form" onSubmit={createEvent}>

            {Object.keys(eventData).map(key => (
              <input
                key={key}
                type={
                  key === "eventDate"
                    ? "date"
                    : key === "startTime" || key === "endTime"
                    ? "time"
                    : "text"
                }
                placeholder={key.replace(/([A-Z])/g, " $1")}
                value={eventData[key]}
                onChange={e => setEventData({
                  ...eventData,
                  [key]: e.target.value
                })}
                required={key !== "description"}
              />
            ))}

            <button type="submit">
              Create Event
            </button>

          </form>

          {/* MY EVENTS */}
          <h2>My Events</h2>

          <div className="event-grid">

            {events.map(event => (
              <div className="event-card" key={event.id}>

                <span className="badge">
                  {event.status}
                </span>

                <h3>{event.eventName}</h3>

                <p>{event.description}</p>

                <p>📅 {event.eventDate}</p>

                <p>📍 {event.venue}, {event.city}</p>

                {event.status !== "PUBLISHED" && (
                  <button onClick={() => publishEvent(event.id)}>
                    Publish
                  </button>
                )}

                <button onClick={() => manageTickets(event.id)}>
                  Manage Tickets
                </button>

              </div>
            ))}

          </div>

          {/* TICKET MANAGEMENT */}
          {showTickets && (

            <section className="ticket-management">

              <h2>Ticket Management</h2>

              <button onClick={closeTickets}>
                Close
              </button>

              <h3>Create New Ticket</h3>

              <form className="event-form" onSubmit={createTicket}>

                <input
                  type="text"
                  placeholder="Ticket Name"
                  value={ticketData.ticketName}
                  onChange={e => setTicketData({
                    ...ticketData,
                    ticketName: e.target.value
                  })}
                  required
                />

                <input
                  type="text"
                  placeholder="Ticket Description"
                  value={ticketData.description}
                  onChange={e => setTicketData({
                    ...ticketData,
                    description: e.target.value
                  })}
                />

                <input
                  type="number"
                  placeholder="Ticket Price"
                  min="0"
                  step="0.01"
                  value={ticketData.price}
                  onChange={e => setTicketData({
                    ...ticketData,
                    price: e.target.value
                  })}
                  required
                />

                <input
                  type="number"
                  placeholder="Total Quantity"
                  min="1"
                  value={ticketData.totalQuantity}
                  onChange={e => setTicketData({
                    ...ticketData,
                    totalQuantity: e.target.value
                  })}
                  required
                />

                <button type="submit">
                  Create Ticket
                </button>

              </form>

              <h3>Existing Tickets</h3>

              <button onClick={() => loadTickets(selectedEventId)}>
                Refresh Tickets
              </button>

              {eventTickets.length === 0 ? (

                <p>No tickets created for this event yet.</p>

              ) : (

                <div className="event-grid">

                  {eventTickets.map(ticket => (

                    <div className="event-card" key={ticket.id}>

                      <h3>{ticket.ticketName}</h3>

                      <p>{ticket.description}</p>

                      <p>Price: ₹{ticket.price}</p>

                      <p>Total Quantity: {ticket.totalQuantity}</p>

                      <p>Sold: {ticket.soldQuantity}</p>

                      <p>Available: {ticket.availableQuantity}</p>

                    </div>

                  ))}

                </div>

              )}

            </section>

          )}

          {/* REGISTRATION MANAGEMENT */}
          <h2>Registration Management</h2>

          <div className="registration-actions">

            <button onClick={loadRegistrations}>
              View Registrations
            </button>

            <button onClick={exportRegistrations}>
              Download CSV
            </button>

          </div>

          {/* REGISTRATION TABLE */}
          {showRegistrations && (

            <div className="registration-table-container">

              <h3>
                Participant Registrations ({registrations.length})
              </h3>

              {registrations.length === 0 ? (

                <p>No registrations found.</p>

              ) : (

                <table className="registration-table">

                  <thead>
                    <tr>
                      <th>Registration ID</th>
                      <th>Participant Name</th>
                      <th>Email</th>
                      <th>Phone</th>
                      <th>Event</th>
                      <th>Ticket</th>
                      <th>Registration Date</th>
                    </tr>
                  </thead>

                  <tbody>

                    {registrations.map((registration, index) => (

                      <tr key={registration.registrationCode || index}>

                        <td>{registration.registrationCode}</td>

                        <td>{registration.participantName}</td>

                        <td>{registration.email}</td>

                        <td>{registration.phone}</td>

                        <td>{registration.eventName}</td>

                        <td>{registration.ticketName}</td>

                        <td>
                          {registration.registrationDate
                            ? new Date(
                                registration.registrationDate
                              ).toLocaleString()
                            : "-"}
                        </td>

                      </tr>

                    ))}

                  </tbody>

                </table>

              )}

            </div>

          )}

        </main>
      )}

      {/* PUBLIC EVENTS */}
      {page === "public" && (
        <main className="container">

          <h1>Discover Events</h1>

          <div className="event-grid">

            {events.map(event => (
              <div className="event-card" key={event.id}>

                <span className="badge">
                  PUBLISHED
                </span>

                <h2>{event.eventName}</h2>

                <p>{event.description}</p>

                <p>📅 {event.eventDate}</p>

                <p>📍 {event.venue}, {event.city}</p>

                <button onClick={() => openEvent(event.id)}>
                  View & Register
                </button>

              </div>
            ))}

          </div>

        </main>
      )}

      {/* EVENT DETAILS AND PARTICIPANT REGISTRATION */}
      {page === "details" && publicEvent && (
        <main className="auth-card">

          <h1>{publicEvent.eventName}</h1>

          <p>{publicEvent.description}</p>

          <p>📅 {publicEvent.eventDate}</p>

          <p>📍 {publicEvent.venue}, {publicEvent.city}</p>

          <h2>Register for this Event</h2>

          {tickets.length === 0 ? (

            <p>No tickets are currently available for this event.</p>

          ) : (

            <form onSubmit={submitRegistration}>

              <input
                placeholder="Your Name"
                required
                value={participant.participantName}
                onChange={e => setParticipant({
                  ...participant,
                  participantName: e.target.value
                })}
              />

              <input
                type="email"
                placeholder="Your Email"
                required
                value={participant.email}
                onChange={e => setParticipant({
                  ...participant,
                  email: e.target.value
                })}
              />

              <input
                type="tel"
                placeholder="10-digit Phone Number"
                pattern="[0-9]{10}"
                required
                value={participant.phone}
                onChange={e => setParticipant({
                  ...participant,
                  phone: e.target.value
                })}
              />

              <select
                required
                value={participant.ticketId}
                onChange={e => setParticipant({
                  ...participant,
                  ticketId: e.target.value
                })}
              >

                <option value="">
                  Select a Ticket
                </option>

                {tickets
                  .filter(ticket => ticket.availableQuantity > 0)
                  .map(ticket => (
                    <option key={ticket.id} value={ticket.id}>
                      {ticket.ticketName} - ₹{ticket.price}
                      {" "} - Available: {ticket.availableQuantity}
                    </option>
                  ))}

              </select>

              <button type="submit">
                Complete Registration
              </button>

            </form>

          )}

        </main>
      )}

      {/* REGISTRATION SUCCESS */}
      {page === "success" && (
        <div className="auth-card">

          <h1>🎉 Registration Successful!</h1>

          <p>{message}</p>

          <button onClick={showPublicEvents}>
            Explore More Events
          </button>

        </div>
      )}

    </div>
  );
}

export default App;