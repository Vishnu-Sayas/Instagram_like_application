import React, { useState, useEffect } from 'react';
import { Heart, MessageCircle, Send, MoreHorizontal, Music } from 'lucide-react';
import api from '../api/axios';

const Reels = () => {
  const [reels, setReels] = useState([]);

  useEffect(() => {
    const fetchReels = async () => {
      try {
        const res = await api.get('/reels/feed');
        if (res.data && res.data.length > 0) {
            setReels(res.data);
        } else {
            loadMockReels();
        }
      } catch (err) {
        console.error("Failed fetching reels", err);
        loadMockReels();
      }
    };
    fetchReels();
  }, []);

  const loadMockReels = () => {
    const mockReels = [
      {
        id: "1",
        username: 'travel_diaries',
        userProfilePic: 'https://i.pravatar.cc/150?img=44',
        videoUrl: 'http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4',
        likes: ['user1', 'user2', 'user3'],
        comments: [],
        caption: 'Beautiful morning ride 🌅 #travel #morning',
        audioName: 'Original Audio - travel_diaries'
      },
      {
        id: "2",
        username: 'cooking_hacks',
        userProfilePic: 'https://i.pravatar.cc/150?img=15',
        videoUrl: 'http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4',
        likes: ['user1', 'user5'],
        comments: [],
        caption: 'How to make the perfect fire 🔥 #cooking #tips',
        audioName: 'Trending Sound - 🔥'
      }
    ];
    setReels(mockReels);
  };

  return (
    <div className="reels-wrapper">
      {reels.map((reel) => (
        <div key={reel.id} className="reel-container">
          <div className="reel-video-wrapper">
            <video 
              src={reel.videoUrl} 
              className="reel-video"
              autoPlay 
              loop 
              muted 
              playsInline
            />
            
            <div className="reel-side-actions">
              <button className="reel-action-btn">
                <Heart className="reel-action-icon" />
                <span>{reel.likes?.length || 0}</span>
              </button>
              <button className="reel-action-btn">
                <MessageCircle className="reel-action-icon" />
                <span>{reel.comments?.length || 0}</span>
              </button>
              <button className="reel-action-btn">
                <Send className="reel-action-icon" />
              </button>
              <button className="reel-action-btn">
                <MoreHorizontal className="reel-action-icon" />
              </button>
              <div className="post-avatar" style={{width: 24, height: 24, padding: 2, background: 'white'}}>
                 <img src={reel.userProfilePic || "https://i.pravatar.cc/150"} style={{width:'100%', height:'100%', borderRadius:'50%'}} />
              </div>
            </div>

            <div className="reel-info">
              <div style={{display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8}}>
                <img src={reel.userProfilePic || "https://i.pravatar.cc/150"} alt="user" className="post-avatar" />
                <span style={{fontWeight: 600, fontSize: 14}}>{reel.username}</span>
                <button style={{border: '1px solid white', borderRadius: 4, padding: '2px 8px', color: 'white', fontSize: 12}}>Follow</button>
              </div>
              <p style={{fontSize: 14, marginBottom: 8}}>{reel.caption}</p>
              <div style={{display: 'flex', alignItems: 'center', gap: 6, fontSize: 12}}>
                <Music size={12} />
                <marquee>{reel.audioName || "Original Audio"}</marquee>
              </div>
            </div>
          </div>
        </div>
      ))}
    </div>
  );
};

export default Reels;
