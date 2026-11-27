import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    
    try {
      const res = await fetch(`${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}/api/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      });

      if (!res.ok) {
        throw new Error('Invalid credentials');
      }

      const data = await res.json();
      localStorage.setItem('token', data.token);
      navigate('/');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="main-content flex items-center justify-center" style={{ minHeight: '80vh' }}>
      <div className="panel" style={{ maxWidth: '400px', width: '100%' }}>
        <h2 className="mb-4 text-center">Login</h2>
        {error && <div className="status-badge status-standby mb-4 w-full text-center" style={{background: 'rgba(239, 68, 68, 0.1)', color: 'var(--danger-color)'}}>{error}</div>}
        <form onSubmit={handleLogin}>
          <div className="form-group mb-4">
            <label className="form-label">Username</label>
            <input 
              type="text" 
              className="form-select" 
              style={{cursor: 'text'}}
              value={username} 
              onChange={(e) => setUsername(e.target.value)} 
              required 
            />
          </div>
          <div className="form-group mb-4">
            <label className="form-label">Password</label>
            <input 
              type="password" 
              className="form-select" 
              style={{cursor: 'text'}}
              value={password} 
              onChange={(e) => setPassword(e.target.value)} 
              required 
            />
          </div>
          <button type="submit" className="btn btn-primary w-full">Login</button>
        </form>
        <p className="text-center mt-4">
          Don't have an account? <Link to="/register" style={{color: 'var(--primary-color)'}}>Register here</Link>
        </p>
      </div>
    </div>
  );
};

export default Login;
