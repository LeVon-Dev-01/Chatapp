package com.example.chatapp;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Provides centralized access to Firebase services.
 */
public class FirebaseHelper {

    private static FirebaseHelper instance;

    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;
    private final FirebaseDatabase realtimeDatabase;

    /**
     * Initializes Firebase service references.
     */
    private FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        realtimeDatabase = FirebaseDatabase.getInstance();
    }

    /**
     * Returns the singleton Firebase helper.
     */
    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    /** Returns Firebase Authentication. */
    public FirebaseAuth getAuth() {
        return auth;
    }

    /** Returns Cloud Firestore. */
    public FirebaseFirestore getFirestore() {
        return firestore;
    }

    /** Returns Firebase Realtime Database. */
    public FirebaseDatabase getRealtimeDatabase() {
        return realtimeDatabase;
    }

    /**
     * Generates a consistent conversation ID for two users.
     */
    public String getConversationId(String user1, String user2) {
        if (user1.compareTo(user2) < 0) {
            return user1 + "_" + user2;
        }
        return user2 + "_" + user1;
    }
}