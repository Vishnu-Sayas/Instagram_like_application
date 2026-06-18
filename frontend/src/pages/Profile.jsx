import React, { useState, useRef } from 'react';
import useAuthStore from '../store/authStore';
import { Settings, Grid, Bookmark, UserSquare, X } from 'lucide-react';
import api from '../api/axios';

const Profile = () => {
  const { user, logout, updateUser } = useAuthStore();
  const [isEditing, setIsEditing] = useState(false);
  const [editForm, setEditForm] = useState({
    fullName: user?.fullName || '',
    bio: user?.bio || '',
    website: user?.website || '',
    isPrivate: user?.isPrivate || false
  });
  const fileInputRef = useRef(null);

  const mockPosts = Array.from({ length: 12 }).map((_, i) => ({
    id: i,
    image: `https://images.unsplash.com/photo-${1500000000000 + i * 1000}?auto=format&fit=crop&w=400&q=80`
  }));

  if (!user) return null;

  const handleEditChange = (e) => {
    const { name, value, type, checked } = e.target;
    setEditForm(prev => ({ ...prev, [name]: type === 'checkbox' ? checked : value }));
  };

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    try {
      const res = await api.put('/users/profile', editForm);
      updateUser(res.data);
      setIsEditing(false);
    } catch (err) {
      console.error("Failed to update profile", err);
      alert("Failed to update profile details");
    }
  };

  const handlePhotoUpload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    try {
      const res = await api.post('/users/profile-picture', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      // The backend saves the file and returns updated UserResponse
      updateUser(res.data);
    } catch (err) {
      console.error("Failed to upload photo", err);
      alert("Failed to upload photo");
    }
  };

  return (
    <div style={{ maxWidth: 935, margin: '0 auto', width: '100%', padding: '30px 20px', position: 'relative' }}>
      
      {/* Edit Profile Modal */}
      {isEditing && (
        <div style={{
          position: 'fixed', top: 0, left: 0, width: '100vw', height: '100vh', 
          backgroundColor: 'rgba(0,0,0,0.8)', zIndex: 1000, display: 'flex', 
          justifyContent: 'center', alignItems: 'center'
        }}>
          <div style={{
            backgroundColor: '#262626', width: 400, borderRadius: 12, padding: 20,
            display: 'flex', flexDirection: 'column'
          }}>
            <div style={{display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid #363636', paddingBottom: 15, marginBottom: 15}}>
              <h3>Edit Profile</h3>
              <X style={{cursor: 'pointer'}} onClick={() => setIsEditing(false)} />
            </div>

            <form onSubmit={handleSaveProfile} style={{display: 'flex', flexDirection: 'column', gap: 15}}>
              <div>
                <label style={{fontSize: 12, color: 'var(--text-secondary)'}}>Full Name</label>
                <input 
                  type="text" name="fullName" value={editForm.fullName} 
                  onChange={handleEditChange} className="auth-input" 
                  style={{marginTop: 5, fontSize: 14}}
                />
              </div>
              
              <div>
                <label style={{fontSize: 12, color: 'var(--text-secondary)'}}>Bio</label>
                <textarea 
                  name="bio" value={editForm.bio} 
                  onChange={handleEditChange} className="auth-input" 
                  style={{marginTop: 5, fontSize: 14, minHeight: 60, resize: 'none'}}
                />
              </div>

              <div>
                <label style={{fontSize: 12, color: 'var(--text-secondary)'}}>Website</label>
                <input 
                  type="text" name="website" value={editForm.website} 
                  onChange={handleEditChange} className="auth-input" 
                  style={{marginTop: 5, fontSize: 14}}
                />
              </div>

              <div style={{display: 'flex', alignItems: 'center', gap: 10}}>
                <input 
                  type="checkbox" name="isPrivate" 
                  checked={editForm.isPrivate} onChange={handleEditChange}
                />
                <label style={{fontSize: 14}}>Private Account</label>
              </div>

              <button type="submit" style={{
                backgroundColor: 'var(--accent-color)', color: 'white', 
                padding: '10px', borderRadius: 8, fontWeight: 600, marginTop: 10
              }}>
                Save Changes
              </button>
            </form>
          </div>
        </div>
      )}


      {/* Profile Header */}
      <div style={{ display: 'flex', marginBottom: 44, paddingBottom: 44, borderBottom: '1px solid var(--border-color)' }}>
        <div style={{ flex: 1, display: 'flex', justifyContent: 'center', marginRight: 30, flexDirection: 'column', alignItems: 'center' }}>
          <img 
            src={user.profilePictureUrl ? `http://localhost:8080${user.profilePictureUrl}` : "https://i.pravatar.cc/150"} 
            alt="profile" 
            style={{ width: 150, height: 150, borderRadius: '50%', objectFit: 'cover', cursor: 'pointer', border: '1px solid #333' }} 
            onClick={() => fileInputRef.current.click()}
            title="Change Profile Photo"
          />
          <span style={{fontSize: 12, color: 'var(--accent-color)', marginTop: 12, cursor: 'pointer', fontWeight: 600}} onClick={() => fileInputRef.current.click()}>
            Change photo
          </span>
          <input 
            type="file" 
            ref={fileInputRef} 
            onChange={handlePhotoUpload} 
            style={{ display: 'none' }} 
            accept="image/*" 
          />
        </div>
        
        <div style={{ flex: 2 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 20, marginBottom: 20 }}>
            <h2 style={{ fontSize: 20, fontWeight: 400 }}>{user.username}</h2>
            <button 
              onClick={() => setIsEditing(true)}
              style={{ backgroundColor: 'var(--hover-bg)', padding: '5px 16px', borderRadius: 8, fontWeight: 600 }}
            >
              Edit Profile
            </button>
            <button style={{ backgroundColor: 'var(--hover-bg)', padding: '5px 16px', borderRadius: 8, fontWeight: 600 }}>View Archive</button>
            <Settings style={{ cursor: 'pointer' }} />
          </div>

          <div style={{ display: 'flex', gap: 40, marginBottom: 20 }}>
            <span><strong style={{fontWeight: 600}}>{user.postsCount || 0}</strong> posts</span>
            <span style={{cursor: 'pointer'}}><strong style={{fontWeight: 600}}>{user.followersCount || 0}</strong> followers</span>
            <span style={{cursor: 'pointer'}}><strong style={{fontWeight: 600}}>{user.followingCount || 0}</strong> following</span>
          </div>

          <div>
            <span style={{ fontWeight: 600, display: 'block' }}>{user.fullName} {user.isPrivate && '🔒'}</span>
            <span style={{ whiteSpace: 'pre-wrap' }}>{user.bio || "Welcome to my profile"}</span>
            {user.website && <a href={user.website.startsWith('http') ? user.website : `https://${user.website}`} target="_blank" rel="noreferrer" style={{ color: '#E0F1FF', display: 'block', fontWeight: 600 }}>{user.website}</a>}
          </div>
          
          <button 
            onClick={logout} 
            style={{marginTop: 20, color: 'var(--error-color)', fontWeight: 600}}
          >
            Log Out
          </button>
        </div>
      </div>

      {/* Profile Tabs */}
      <div style={{ display: 'flex', justifyContent: 'center', gap: 60, marginBottom: 20 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, cursor: 'pointer', borderTop: '1px solid var(--text-color)', paddingTop: 14, marginTop: -15 }}>
          <Grid size={12} /> <span style={{ fontSize: 12, fontWeight: 600, letterSpacing: 1 }}>POSTS</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, cursor: 'pointer', color: 'var(--text-secondary)' }}>
          <Bookmark size={12} /> <span style={{ fontSize: 12, fontWeight: 600, letterSpacing: 1 }}>SAVED</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 6, cursor: 'pointer', color: 'var(--text-secondary)' }}>
          <UserSquare size={12} /> <span style={{ fontSize: 12, fontWeight: 600, letterSpacing: 1 }}>TAGGED</span>
        </div>
      </div>

      {/* Grid of Posts */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 4 }}>
        {mockPosts.map(post => (
          <div key={post.id} style={{ aspectRatio: '1/1', backgroundColor: '#262626' }}>
            <img 
              src={post.image} 
              alt="post" 
              style={{ width: '100%', height: '100%', objectFit: 'cover' }}
              onError={(e) => { e.target.src = 'https://images.unsplash.com/photo-1550751827-4bd374c3f58b?auto=format&fit=crop&w=400&q=80' }}
            />
          </div>
        ))}
      </div>
    </div>
  );
};

export default Profile;
