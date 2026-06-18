import React, { useState, useEffect } from 'react';
import PostCard from '../components/PostCard';
import api from '../api/axios';

const Feed = () => {
  const [posts, setPosts] = useState([]);
  const [stories, setStories] = useState([]);

  useEffect(() => {
    const fetchFeed = async () => {
      try {
        const [postsRes, storiesRes] = await Promise.all([
          api.get('/posts/feed'),
          api.get('/stories/feed')
        ]);
        
        // Use real backend data if available, fallback to mock if empty
        if (postsRes.data && postsRes.data.length > 0) {
            setPosts(postsRes.data);
        } else {
            console.log("No posts found, loading mock fallback");
            loadMockData();
        }

        if (storiesRes.data && storiesRes.data.length > 0) {
            setStories(storiesRes.data);
        }

      } catch (err) {
        console.error("Failed fetching feed", err);
        loadMockData();
      }
    };

    fetchFeed();
  }, []);

  const loadMockData = () => {
    const mockPosts = [
      {
        id: "1",
        username: 'nature_lover',
        userAvatar: 'https://i.pravatar.cc/150?img=33',
        mediaUrls: ['https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&w=800&q=80'],
        caption: 'Lost in the magical woods 🌲✨ #nature #photography',
        time: '2h',
        likes: ['user1', 'user2']
      },
      {
        id: "2",
        username: 'tech_guru',
        userAvatar: 'https://i.pravatar.cc/150?img=12',
        mediaUrls: ['https://images.unsplash.com/photo-1550751827-4bd374c3f58b?auto=format&fit=crop&w=800&q=80'],
        caption: 'My new desk setup is finally complete! 💻🔥',
        time: '5h',
        likes: ['user1', 'user3', 'user4']
      }
    ];
    setPosts(mockPosts);
  };

  return (
    <div className="feed-container">
      <div className="stories-container">
        {/* Render a story add button */}
        <div className="story-circle" style={{background: '#262626', display: 'flex', justifyContent: 'center', alignItems: 'center', border: '1px solid #555'}}>
          <span style={{fontSize: 24, paddingBottom: 4}}>+</span>
        </div>
        {stories.map(story => (
          <div key={story.id} className="story-circle">
            <img src={story.userProfilePic || "https://i.pravatar.cc/150"} alt={story.username} className="story-image" />
          </div>
        ))}
      </div>
      
      <div className="posts-container">
        {posts.map(post => (
          <PostCard key={post.id} post={post} />
        ))}
      </div>
    </div>
  );
};

export default Feed;
