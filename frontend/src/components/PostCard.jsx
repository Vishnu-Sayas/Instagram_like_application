import React, { useState } from 'react';
import { Heart, MessageCircle, Send, Bookmark } from 'lucide-react';

const PostCard = ({ post }) => {
  const [liked, setLiked] = useState(false);
  const [likesCount, setLikesCount] = useState(post.likes || Math.floor(Math.random() * 1000));

  const handleLike = () => {
    setLiked(!liked);
    setLikesCount(liked ? likesCount - 1 : likesCount + 1);
  };

  return (
    <article className="post">
      <div className="post-header">
        <div className="post-user">
          <img src={post.userAvatar} alt={post.username} className="post-avatar" />
          <span className="post-username">{post.username}</span>
          <span className="post-time">• {post.time}</span>
        </div>
        <button style={{fontWeight: 600}}>...</button>
      </div>
      
      <img src={post.mediaUrls?.[0] || post.image} alt="Post content" className="post-image" onDoubleClick={handleLike} />
      
      <div className="post-actions">
        <div className="action-group">
          <Heart 
            className="action-icon" 
            onClick={handleLike}
            fill={liked ? "#ed4956" : "none"} 
            stroke={liked ? "#ed4956" : "currentColor"} 
          />
          <MessageCircle className="action-icon" />
          <Send className="action-icon" />
        </div>
        <Bookmark className="action-icon" />
      </div>
      
      <div className="post-likes">{likesCount.toLocaleString()} likes</div>
      
      <div className="post-caption">
        <span className="post-username" style={{marginRight: '8px'}}>{post.username}</span>
        {post.caption}
      </div>
      
      <div className="post-comments-link">View all {Math.floor(Math.random() * 100)} comments</div>
      
      <div className="post-add-comment">
        <input type="text" placeholder="Add a comment..." className="comment-input" />
        <button className="comment-submit">Post</button>
      </div>
    </article>
  );
};

export default PostCard;
