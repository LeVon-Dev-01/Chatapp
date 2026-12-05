package com.example.chatapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays available users and allows users to start conversations.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView welcomeText;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private final List<User> users = new ArrayList<>();
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() == null) {
            logout();
            return;
        }

        recyclerView = findViewById(R.id.usersRecyclerView);
        welcomeText = findViewById(R.id.welcomeText);

        Button logoutButton = findViewById(R.id.logoutButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserAdapter(users, this::openChat);
        recyclerView.setAdapter(adapter);

        logoutButton.setOnClickListener(v -> logout());

        loadCurrentUser();
        loadUsers();
    }

    /**
     * Retrieves the current user's profile.
     */
    private void loadCurrentUser() {

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    User user = document.toObject(User.class);

                    if (user != null) {
                        welcomeText.setText(
                                "Welcome, " + user.getUsername());
                    }
                });
    }

    /**
     * Retrieves all registered users except the current user.
     */
    private void loadUsers() {

        String currentUid = auth.getCurrentUser().getUid();

        db.collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {

                    users.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot document
                            : snapshot.getDocuments()) {

                        User user = document.toObject(User.class);

                        if (user != null &&
                                !user.getUid().equals(currentUid)) {
                            users.add(user);
                        }
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load users",
                                Toast.LENGTH_SHORT).show());
    }

    /**
     * Opens a conversation with the selected user.
     */
    private void openChat(User user) {

        Intent intent = new Intent(this, ChatActivity.class);

        intent.putExtra("receiverId", user.getUid());
        intent.putExtra("receiverName", user.getUsername());

        startActivity(intent);
    }

    /**
     * Signs out and returns to the login screen.
     */
    private void logout() {

        auth.signOut();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    /**
     * Refreshes the available user list when returning to this screen.
     */
    @Override
    protected void onResume() {
        super.onResume();

        if (auth.getCurrentUser() != null && adapter != null) {
            loadUsers();
        }
    }
}