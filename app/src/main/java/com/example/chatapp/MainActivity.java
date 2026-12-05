package com.example.chatapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Main screen of the Chat App.
 * Displays saved contacts and allows users to add contacts
 * and start conversations.
 */
public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView welcomeText;

    private Button logoutButton;
    private Button addContactButton;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private final List<User> users = new ArrayList<>();
    private UserAdapter adapter;

    /**
     * Initializes the main screen and Firebase services.
     *
     * @param savedInstanceState previously saved activity state
     */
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

        logoutButton = findViewById(R.id.logoutButton);
        addContactButton = findViewById(R.id.addContactButton);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new UserAdapter(users, this::openChat);
        recyclerView.setAdapter(adapter);

        logoutButton.setOnClickListener(v -> logout());

        addContactButton.setOnClickListener(
                v -> showAddContactDialog()
        );

        loadCurrentUser();
        loadContacts();
    }

    /**
     * Retrieves the current user's profile from Firestore.
     */
    private void loadCurrentUser() {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    User user = document.toObject(User.class);

                    if (user != null) {
                        welcomeText.setText(
                                "Welcome, " + user.getUsername()
                        );
                    } else {
                        welcomeText.setText("Welcome!");
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Could not load your profile: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    /**
     * Displays a dialog for entering a contact's email address.
     */
    private void showAddContactDialog() {

        EditText emailInput = new EditText(this);

        emailInput.setHint("Enter email address");

        emailInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        emailInput.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("Add Contact")
                .setMessage(
                        "Enter the email address of a registered user."
                )
                .setView(emailInput)
                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        "Search",
                        (dialog, which) -> {

                            String email = emailInput.getText()
                                    .toString()
                                    .trim()
                                    .toLowerCase(Locale.ROOT);

                            if (email.isEmpty()) {
                                Toast.makeText(
                                        this,
                                        "Please enter an email address.",
                                        Toast.LENGTH_SHORT
                                ).show();
                                return;
                            }

                            findContactByEmail(email);
                        }
                )
                .show();
    }

    /**
     * Searches Firestore for a registered user by email.
     * Normalizes the email to lowercase before searching.
     *
     * @param email email address to search for
     */
    private void findContactByEmail(String email) {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        db.collection("users")
                .whereEqualTo("email", normalizedEmail)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.isEmpty()) {

                        Toast.makeText(
                                this,
                                "No registered user found.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    DocumentSnapshot document =
                            snapshot.getDocuments().get(0);

                    User contact = document.toObject(User.class);

                    if (contact == null || contact.getUid() == null) {

                        Toast.makeText(
                                this,
                                "Could not read user profile.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    String currentUid =
                            auth.getCurrentUser().getUid();

                    if (contact.getUid().equals(currentUid)) {

                        Toast.makeText(
                                this,
                                "You cannot add yourself.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    saveContact(contact);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Search failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    /**
     * Saves a contact inside the current user's contacts collection.
     *
     * @param contact user profile to save
     */
    private void saveContact(User contact) {

        if (auth.getCurrentUser() == null) {
            return;
        }

        String currentUid = auth.getCurrentUser().getUid();

        Map<String, Object> contactData = new HashMap<>();

        contactData.put("uid", contact.getUid());
        contactData.put("username", contact.getUsername());
        contactData.put(
                "email",
                contact.getEmail() == null
                        ? ""
                        : contact.getEmail().trim().toLowerCase(Locale.ROOT)
        );

        db.collection("users")
                .document(currentUid)
                .collection("contacts")
                .document(contact.getUid())
                .get()
                .addOnSuccessListener(existingContact -> {

                    if (existingContact.exists()) {

                        Toast.makeText(
                                this,
                                "This contact is already added.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    db.collection("users")
                            .document(currentUid)
                            .collection("contacts")
                            .document(contact.getUid())
                            .set(contactData)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(
                                        this,
                                        contact.getUsername()
                                                + " added successfully!",
                                        Toast.LENGTH_SHORT
                                ).show();

                                loadContacts();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(
                                            this,
                                            "Could not add contact: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Could not check contact: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    /**
     * Loads the current user's saved contacts from Firestore.
     */
    private void loadContacts() {

        if (auth.getCurrentUser() == null || adapter == null) {
            return;
        }

        String currentUid = auth.getCurrentUser().getUid();

        db.collection("users")
                .document(currentUid)
                .collection("contacts")
                .get()
                .addOnSuccessListener(snapshot -> {

                    users.clear();

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {

                        User user = document.toObject(User.class);

                        if (user != null) {
                            users.add(user);
                        }
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                this,
                                "Could not load contacts: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    /**
     * Opens a conversation with the selected contact.
     *
     * @param user selected contact
     */
    private void openChat(User user) {

        Intent intent = new Intent(
                MainActivity.this,
                ChatActivity.class
        );

        intent.putExtra("receiverId", user.getUid());
        intent.putExtra("receiverName", user.getUsername());

        startActivity(intent);
    }

    /**
     * Signs out and returns to the login screen.
     */
    private void logout() {

        if (auth != null) {
            auth.signOut();
        }

        Intent intent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    /**
     * Refreshes the contact list when returning to this screen.
     */
    @Override
    protected void onResume() {
        super.onResume();

        if (auth != null
                && auth.getCurrentUser() != null
                && adapter != null) {

            loadContacts();
        }
    }
}
