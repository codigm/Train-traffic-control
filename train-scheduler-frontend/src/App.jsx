import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useStompClient } from './api/useStompClient';
import Navbar from './components/Navbar';
import Dashboard from './pages/Dashboard';
import LiveTracking from './pages/LiveTracking';
import Login from './pages/Login';
import Register from './pages/Register';
import ErrorBoundary from './components/ErrorBoundary';

const PrivateRoute = ({ children }) => {
  const token = localStorage.getItem('token');
  return token ? children : <Navigate to="/login" />;
};

function App() {
  const { connected, liveStateUpdates, emergencies } = useStompClient();

  return (
    <Router>
      <div className="app-container">
        <Navbar connected={connected} />
        
        <ErrorBoundary>
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/" element={
              <PrivateRoute>
                <Dashboard emergencies={emergencies} liveUpdates={liveStateUpdates} />
              </PrivateRoute>
            } />
            <Route path="/live" element={
              <PrivateRoute>
                <LiveTracking liveUpdates={liveStateUpdates} />
              </PrivateRoute>
            } />
          </Routes>
        </ErrorBoundary>
      </div>
    </Router>
  );
}

export default App;
