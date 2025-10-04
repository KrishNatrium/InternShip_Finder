import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Link, Navigate } from 'react-router-dom';
import Login from './components/Login';
import Register from './components/Register';
import Dashboard from './components/Dashboard';
import InternshipSearch from './components/InternshipSearch';
import ApplicationTracker from './components/ApplicationTracker';
import Profile from './components/Profile';

function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check if user is logged in
    const token = localStorage.getItem('token');
    const userData = localStorage.getItem('user');
    
    if (token && userData) {
      setUser(JSON.parse(userData));
    }
    setLoading(false);
  }, []);

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <Router>
      <div className="App">
        <header className="header">
          <div className="container">
            <h1>Internship Tracker</h1>
            <p>Find internships from LinkedIn, Indeed, Cuvette, Unstop & more</p>
          </div>
        </header>

        {user && (
          <nav className="nav">
            <div className="container">
              <ul>
                <li><Link to="/dashboard">Dashboard</Link></li>
                <li><Link to="/search">Search Internships</Link></li>
                <li><Link to="/applications">My Applications</Link></li>
                <li><Link to="/profile">Profile</Link></li>
                <li><button onClick={logout} className="btn btn-secondary">Logout</button></li>
              </ul>
            </div>
          </nav>
        )}

        <main className="container">
          <Routes>
            <Route path="/login" element={
              user ? <Navigate to="/dashboard" /> : <Login setUser={setUser} />
            } />
            <Route path="/register" element={
              user ? <Navigate to="/dashboard" /> : <Register setUser={setUser} />
            } />
            <Route path="/dashboard" element={
              user ? <Dashboard user={user} /> : <Navigate to="/login" />
            } />
            <Route path="/search" element={
              user ? <InternshipSearch /> : <Navigate to="/login" />
            } />
            <Route path="/applications" element={
              user ? <ApplicationTracker user={user} /> : <Navigate to="/login" />
            } />
            <Route path="/profile" element={
              user ? <Profile user={user} setUser={setUser} /> : <Navigate to="/login" />
            } />
            <Route path="/" element={
              user ? <Navigate to="/dashboard" /> : <Navigate to="/login" />
            } />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;