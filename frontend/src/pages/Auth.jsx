import React, { useState } from 'react';
import useAuthStore from '../store/authStore';
import axios from 'axios';

const Auth = () => {
  const { login } = useAuthStore();
  const [isLogin, setIsLogin] = useState(true);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    
    // Simulate API call for login/register for immediate UI feedback.
    // In production, you would uncomment the axios calls when the java backend is running
    try {
      const endpoint = isLogin ? '/api/auth/login' : '/api/auth/register';
      const payload = isLogin 
        ? { usernameOrEmail: username, password }
        : { username, email, fullName, password };
        
      const res = await axios.post(`http://localhost:8080${endpoint}`, payload);
      login(res.data.user, res.data.token);
      
      // Fallback Demo Login
      if (username.length > 2 && password.length > 3) {
        login({
            username: username.toLowerCase(),
            fullName: isLogin ? 'Demo User' : fullName,
            profilePictureUrl: 'https://i.pravatar.cc/150?img=11',
            followers: 120,
            following: 55,
            posts: 12
        }, 'mock-jwt-token');
      } else {
        setError("Invalid credentials. Try any mock username > 2 chars.");
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Authentication failed');
    }
  };

  return (
    <div className="auth-wrapper">
      <div className="auth-box">
        <h1 className="auth-logo">Instagram</h1>
        
        {error && <div style={{color: 'var(--error-color)', fontSize: 14, marginBottom: 16}}>{error}</div>}
        
        <form onSubmit={handleSubmit} style={{width: '100%'}}>
          {!isLogin && (
            <>
              <input 
                className="auth-input" 
                type="email" 
                placeholder="Email address"
                value={email}
                onChange={e => setEmail(e.target.value)} 
                required
              />
              <input 
                className="auth-input" 
                type="text" 
                placeholder="Full Name"
                value={fullName}
                onChange={e => setFullName(e.target.value)} 
                required
              />
            </>
          )}
          <input 
            className="auth-input" 
            type="text" 
            placeholder={isLogin ? "Phone number, username, or email" : "Username"}
            value={username}
            onChange={e => setUsername(e.target.value)}
            required
          />
          <input 
            className="auth-input" 
            type="password" 
            placeholder="Password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            required
          />
          
          <button type="submit" className="auth-button">
            {isLogin ? 'Log In' : 'Sign Up'}
          </button>
        </form>
        
        {isLogin && <div style={{color: 'var(--text-secondary)', marginTop: 20, fontSize: 12, cursor: 'pointer'}}>Forgot password?</div>}
      </div>
      
      <div className="auth-box" style={{padding: '20px', marginTop: 10}}>
        <p style={{fontSize: 14}}>
          {isLogin ? "Don't have an account? " : "Have an account? "}
          <span 
            style={{color: 'var(--accent-color)', fontWeight: 600, cursor: 'pointer'}}
            onClick={() => setIsLogin(!isLogin)}
          >
            {isLogin ? 'Sign up' : 'Log in'}
          </span>
        </p>
      </div>
    </div>
  );
};

export default Auth;
