import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import Feed from './pages/Feed';
import Reels from './pages/Reels';
import Auth from './pages/Auth';
import Profile from './pages/Profile';
import useAuthStore from './store/authStore';

const App = () => {
  const { isAuthenticated } = useAuthStore();

  if (!isAuthenticated) {
    return <Auth />;
  }

  return (
    <BrowserRouter>
      <div className="app-container">
        <Sidebar />
        <main className="main-content">
          <Routes>
            <Route path="/" element={<Feed />} />
            <Route path="/reels" element={<Reels />} />
            <Route path="/explore" element={<div style={{padding: '40px'}}>Explore Page Coming Soon</div>} />
            <Route path="/profile" element={<Profile />} />
            <Route path="*" element={<Navigate to="/" />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
};

export default App;
