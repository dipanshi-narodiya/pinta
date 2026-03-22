package com.pinta.app.models;

import com.google.firebase.Timestamp;

public class Comment {
    private String id;
    private String pinId;
    private String userId;
    private String userName;
    private String userAvatar;
    private String text;
    private Timestamp createdAt;

    public Comment() {}

    public Comment(String pinId, String userId, String userName, String userAvatar, String text) {
        this.pinId = pinId;
        this.userId = userId;
        this.userName = userName;
        this.userAvatar = userAvatar;
        this.text = text;
        this.createdAt = Timestamp.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPinId() { return pinId; }
    public void setPinId(String pinId) { this.pinId = pinId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserAvatar() { return userAvatar; }
    public void setUserAvatar(String userAvatar) { this.userAvatar = userAvatar; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
