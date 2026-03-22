package com.pinta.app.models;

import com.google.firebase.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class User {
    private String uid;
    private String displayName;
    private String email;
    private String avatarUrl;
    private String bio;
    private String website;
    private List<String> followers;
    private List<String> following;
    private int pinCount;
    private Timestamp createdAt;

    public User() {
        followers = new ArrayList<>();
        following = new ArrayList<>();
        pinCount = 0;
    }

    public User(String uid, String displayName, String email) {
        this.uid = uid;
        this.displayName = displayName;
        this.email = email;
        this.followers = new ArrayList<>();
        this.following = new ArrayList<>();
        this.pinCount = 0;
        this.createdAt = Timestamp.now();
    }

    // Getters & Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public List<String> getFollowers() { return followers; }
    public void setFollowers(List<String> followers) { this.followers = followers; }

    public List<String> getFollowing() { return following; }
    public void setFollowing(List<String> following) { this.following = following; }

    public int getPinCount() { return pinCount; }
    public void setPinCount(int pinCount) { this.pinCount = pinCount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
