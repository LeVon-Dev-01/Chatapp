package com.example.chatapp;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides real-time messaging between two registered users.
 */
public class ChatActivity extends AppCompatActivity {

    private TextView chatTitle;
    private EditText messageInput;
    private RecyclerView messagesRecyclerView;

    private ImageButton sendButton;

    private FirebaseAuth auth;
    private FirebaseDatabase realtimeDatabase;
    private FirebaseFirestore firestore;

    private DatabaseReference messagesReference;
    private ValueEventListener messageListener;

    private String currentUserId;
    private String receiverId;
    private String receiverName;
    private String conversationId;

    private final List<Message> messages = new ArrayList<>();
    private MessageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        auth = FirebaseAuth.getInstance();
        realtimeDatabase = FirebaseDatabase.getInstance();
        firestore = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        currentUserId = auth.getCurrentUser().getUid();

        receiverId = getIntent().getStringExtra("receiverId");
        receiverName = getIntent().getStringExtra("receiverName");

        if (receiverId == null || receiverName == null) {
            Toast.makeText(this, "Invalid conversation",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        conversationId = FirebaseHelper.getInstance()
                .getConversationId(currentUserId, receiverId);

        chatTitle = findViewById(R.id.chatTitle);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        messagesRecyclerView = findViewById(R.id.messagesRecyclerView);

        chatTitle.setText(receiverName);

        messagesRecyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        adapter = new MessageAdapter(messages, currentUserId);
        messagesRecyclerView.setAdapter(adapter);

        messagesReference = realtimeDatabase
                .getReference("messages")
                .child(conversationId);

        sendButton.setOnClickListener(v -> sendMessage());

        createConversation();
        listenForMessages();
    }

    /**
     * Creates or updates the conversation document in Firestore.
     */
    private void createConversation() {

        Map<String, Object> conversation = new HashMap<>();

        List<String> participants = new ArrayList<>();
        participants.add(currentUserId);
        participants.add(receiverId);

        conversation.put("participants", participants);
        conversation.put("lastMessage", "");
        conversation.put("updatedAt", FieldValue.serverTimestamp());

        firestore.collection("conversations")
                .document(conversationId)
                .set(conversation, com.google.firebase.firestore.SetOptions.merge());
    }

    /**
     * Sends a message to Firebase Realtime Database.
     */
    private void sendMessage() {

        String text = messageInput.getText().toString().trim();

        if (text.isEmpty()) {
            return;
        }

        String messageId = messagesReference.push().getKey();

        if (messageId == null) {
            Toast.makeText(this, "Unable to create message",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Message message = new Message(
                messageId,
                currentUserId,
                receiverId,
                text,
                System.currentTimeMillis()
        );

        messagesReference.child(messageId)
                .setValue(message)
                .addOnSuccessListener(unused -> {

                    messageInput.setText("");

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("lastMessage", text);
                    updates.put("updatedAt", FieldValue.serverTimestamp());

                    firestore.collection("conversations")
                            .document(conversationId)
                            .set(updates,
                                    com.google.firebase.firestore.SetOptions.merge());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Message failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }

    /**
     * Listens for real-time message updates.
     */
    private void listenForMessages() {

        messageListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                messages.clear();

                for (DataSnapshot data : snapshot.getChildren()) {

                    Message message = data.getValue(Message.class);

                    if (message != null) {
                        messages.add(message);
                    }
                }

                messages.sort((first, second) ->
                        Long.compare(first.getTimestamp(),
                                second.getTimestamp()));

                adapter.notifyDataSetChanged();

                if (!messages.isEmpty()) {
                    messagesRecyclerView.scrollToPosition(
                            messages.size() - 1);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(ChatActivity.this,
                        "Unable to load messages: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        };

        messagesReference.addValueEventListener(messageListener);
    }

    /**
     * Removes the Firebase message listener when leaving the screen.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (messagesReference != null && messageListener != null) {
            messagesReference.removeEventListener(messageListener);
        }
    }
}