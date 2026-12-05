package com.example.chatapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Handles account registration using Firebase Authentication
 * and stores user information in Firestore.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText emailInput;
    private EditText passwordInput;

    private Button registerButton;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    /**
     * Initializes the registration screen and Firebase services.
     *
     * @param savedInstanceState previously saved activity state
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        usernameInput = findViewById(R.id.usernameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> registerUser());
    }

    /**
     * Validates input and creates a Firebase Authentication account.
     * Email addresses are normalized to lowercase before saving.
     */
    private void registerUser() {

        String username = usernameInput.getText()
                .toString()
                .trim();

        String email = emailInput.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = passwordInput.getText()
                .toString()
                .trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please fill in all fields.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (password.length() < 6) {

            Toast.makeText(
                    this,
                    "Password must be at least 6 characters.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        registerButton.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        if (auth.getCurrentUser() == null) {
                            registerButton.setEnabled(true);
                            return;
                        }

                        String uid = auth.getCurrentUser().getUid();

                        Map<String, Object> user = new HashMap<>();

                        user.put("uid", uid);
                        user.put("username", username);
                        user.put("email", email);

                        firestore.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(
                                            this,
                                            "Registration successful!",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    Intent intent = new Intent(
                                            RegisterActivity.this,
                                            MainActivity.class
                                    );

                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {

                                    registerButton.setEnabled(true);

                                    Toast.makeText(
                                            this,
                                            "Failed to save user: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                });

                    } else {

                        registerButton.setEnabled(true);

                        String errorMessage = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown registration error.";

                        Toast.makeText(
                                this,
                                "Registration failed: " + errorMessage,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
