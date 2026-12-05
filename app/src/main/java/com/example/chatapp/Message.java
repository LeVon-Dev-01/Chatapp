package com.example.chatapp;

/**
 * Represents an individual message exchanged between two users.
 */
public class Message {

    private String messageId;
    private String senderId;
    private String receiverId;
    private String message;
    private long timestamp;

    public Message() {
        // Required empty constructor for Firebase.
    }

    /**
     * Creates a new chat message.
     */
    public Message(String messageId, String senderId,
                   String receiverId, String message,
                   long timestamp) {

        this.messageId = messageId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.timestamp = timestamp;
    }

    /** Returns the message ID. */
    public String getMessageId() {
        return messageId;
    }

    /** Sets the message ID. */
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    /** Returns the sender ID. */
    public String getSenderId() {
        return senderId;
    }

    /** Sets the sender ID. */
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    /** Returns the receiver ID. */
    public String getReceiverId() {
        return receiverId;
    }

    /** Sets the receiver ID. */
    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    /** Returns the message text. */
    public String getMessage() {
        return message;
    }

    /** Sets the message text. */
    public void setMessage(String message) {
        this.message = message;
    }

    /** Returns the message timestamp. */
    public long getTimestamp() {
        return timestamp;
    }

    /** Sets the message timestamp. */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}