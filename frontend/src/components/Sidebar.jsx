import React from 'react';
import { NavLink } from 'react-router-dom';
import { Home, Compass, Film, MessageCircle, Heart, PlusSquare, Search, User } from 'lucide-react';
import useAuthStore from '../store/authStore';

const Sidebar = () => {
  const { user } = useAuthStore();

  const navItems = [
    { name: 'Home', icon: Home, path: '/' },
    { name: 'Search', icon: Search, path: '/search' },
    { name: 'Explore', icon: Compass, path: '/explore' },
    { name: 'Reels', icon: Film, path: '/reels' },
    { name: 'Messages', icon: MessageCircle, path: '/messages' },
    { name: 'Notifications', icon: Heart, path: '/notifications' },
    { name: 'Create', icon: PlusSquare, path: '/create' },
    { name: 'Profile', icon: User, path: '/profile' }
  ];

  return (
    <nav className="sidebar">
      <div className="logo-container">
        <h1 className="logo-text">Instagram</h1>
      </div>
      <div className="nav-links">
        {navItems.map((item) => (
          <NavLink 
            to={item.path} 
            key={item.name}
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
          >
            <item.icon className="nav-icon" />
            <span className="nav-text">{item.name}</span>
          </NavLink>
        ))}
      </div>
    </nav>
  );
};

export default Sidebar;
