package com.pinta.app.models;

import com.google.firebase.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Pin {
    private String id;
    private String title;
    private String description;
    private String imageUrl;
    private String userId;
    private String userName;
    private String userAvatar;
    private String boardId;
    private String boardName;
    private String link;
    private List<String> tags;
    private List<String> savedBy;
    private int saveCount;
    private int commentCount;
    private Timestamp createdAt;

    public Pin() {
        tags = new ArrayList<>();
        savedBy = new ArrayList<>();
        saveCount = 0;
        commentCount = 0;
    }

    public Pin(String title, String description, String imageUrl, String userId,
               String userName, String userAvatar, String boardId, String boardName) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.userId = userId;
        this.userName = userName;
        this.userAvatar = userAvatar;
        this.boardId = boardId;
        this.boardName = boardName;
        this.tags = new ArrayList<>();
        this.savedBy = new ArrayList<>();
        this.saveCount = 0;
        this.commentCount = 0;
        this.createdAt = Timestamp.now();
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserAvatar() { return userAvatar; }
    public void setUserAvatar(String userAvatar) { this.userAvatar = userAvatar; }

    public String getBoardId() { return boardId; }
    public void setBoardId(String boardId) { this.boardId = boardId; }

    public String getBoardName() { return boardName; }
    public void setBoardName(String boardName) { this.boardName = boardName; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public List<String> getSavedBy() { return savedBy; }
    public void setSavedBy(List<String> savedBy) { this.savedBy = savedBy; }

    public int getSaveCount() { return saveCount; }
    public void setSaveCount(int saveCount) { this.saveCount = saveCount; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
