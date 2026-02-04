package com.diagnostics.network;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.diagnostics.network.model.NetworkEvent;
import com.diagnostics.network.utils.Logger;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for displaying network event logs
 */
public class EventLogAdapter extends RecyclerView.Adapter<EventLogAdapter.EventViewHolder> {
    private List<NetworkEvent> events = new ArrayList<>();
    private final Logger logger = Logger.getInstance();

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event_log, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        NetworkEvent event = events.get(position);
        holder.bind(event);
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public void updateEvents(List<NetworkEvent> newEvents) {
        this.events = new ArrayList<>(newEvents);
        notifyDataSetChanged();
    }

    public void addEvent(NetworkEvent event) {
        events.add(0, event); // Add to top
        notifyItemInserted(0);
    }

    class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView eventTime;
        private final TextView eventType;
        private final TextView eventDescription;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            eventTime = itemView.findViewById(R.id.eventTime);
            eventType = itemView.findViewById(R.id.eventType);
            eventDescription = itemView.findViewById(R.id.eventDescription);
        }

        public void bind(NetworkEvent event) {
            eventTime.setText(logger.formatTimestamp(event.getTimestamp()));
            eventType.setText(event.getEventType().name());
            eventDescription.setText(event.getDescription());

            // Color code by event type
            int color;
            switch (event.getEventType()) {
                case PACKET_LOSS:
                case CONNECTION_LOST:
                    color = itemView.getContext().getColor(R.color.error);
                    break;
                case CONNECTION_RESTORED:
                    color = itemView.getContext().getColor(R.color.success);
                    break;
                case NETWORK_CHANGED:
                    color = itemView.getContext().getColor(R.color.warning);
                    break;
                default:
                    color = itemView.getContext().getColor(R.color.primary);
            }
            eventType.setTextColor(color);
        }
    }
}
