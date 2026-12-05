package com.example.chatapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

/**
 * Displays chat messages with different layouts for each sender.
 */
public class MessageAdapter
        extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private static final int SENT = 1;
    private static final int RECEIVED = 2;

    private final List<Message> messages;
    private final String currentUserId;

    /**
     * Initializes the message adapter.
     */
    public MessageAdapter(List<Message> messages, String currentUserId) {
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    /**
     * Determines whether a message was sent or received.
     */
    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getSenderId().equals(currentUserId)
                ? SENT : RECEIVED;
    }

    /**
     * Creates the appropriate message layout.
     */
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        int layout = viewType == SENT
                ? R.layout.item_message_sent
                : R.layout.item_message_received;

        View view = LayoutInflater.from(parent.getContext())
                .inflate(layout, parent, false);

        return new MessageViewHolder(view);
    }

    /**
     * Displays message content and timestamp.
     */
    @Override
    public void onBindViewHolder(
            @NonNull MessageViewHolder holder, int position) {

        Message message = messages.get(position);

        holder.messageText.setText(message.getMessage());

        String time = DateFormat.getTimeInstance(DateFormat.SHORT)
                .format(new Date(message.getTimestamp()));

        holder.timeText.setText(time);
    }

    /**
     * Returns the total number of messages.
     */
    @Override
    public int getItemCount() {
        return messages.size();
    }

    /**
     * Holds message layout references.
     */
    static class MessageViewHolder extends RecyclerView.ViewHolder {

        TextView messageText;
        TextView timeText;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);

            messageText = itemView.findViewById(R.id.messageText);
            timeText = itemView.findViewById(R.id.timeText);
        }
    }
}