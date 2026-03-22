package com.pinta.app.models;

import com.google.firebase.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Board {
    private String id;
    private String name;
    private String description;
    private String coverImageUrl;
    private String userId;
    private boolean isPrivate;
    private List<String> pinIds;
    private int pinCount;
    private Timestamp createdAt;

    public Board() {
        pinIds = new ArrayList<>();
        pinCount = 0;
        isPrivate = false;
    }

    public Board(String name, String description, String userId, boolean isPrivate) {
        this.name = name;
        this.description = description;
        this.userId = userId;
        this.isPrivate = isPrivate;
        this.pinIds = new ArrayList<>();
        this.pinCount = 0;
        this.createdAt = Timestamp.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean aPrivate) { isPrivate = aPrivate; }

    public List<String> getPinIds() { return pinIds; }
    public void setPinIds(List<String> pinIds) { this.pinIds = pinIds; }

    public int getPinCount() { return pinCount; }
    public void setPinCount(int pinCount) { this.pinCount = pinCount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
