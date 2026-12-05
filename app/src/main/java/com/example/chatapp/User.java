package com.example.chatapp;

/**
 * Represents a registered chat application user.
 */
public class User {

    private String uid;
    private String username;
    private String email;

    public User() {
        // Required empty constructor for Firebase.
    }

    /**
     * Creates a user profile.
     */
    public User(String uid, String username, String email) {
        this.uid = uid;
        this.username = username;
        this.email = email;
    }

    /** Returns the user's unique ID. */
    public String getUid() {
        return uid;
    }

    /** Sets the user's unique ID. */
    public void setUid(String uid) {
        this.uid = uid;
    }

    /** Returns the username. */
    public String getUsername() {
        return username;
    }

    /** Sets the username. */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Returns the email address. */
    public String getEmail() {
        return email;
    }

    /** Sets the email address. */
    public void setEmail(String email) {
        this.email = email;
    }
}