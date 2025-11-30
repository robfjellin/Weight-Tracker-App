package com.example.weighttracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class WeightHistoryAdapter extends RecyclerView.Adapter<WeightHistoryAdapter.ViewHolder> {

    // List to store our weight entries
    private List<WeightEntry> weightEntries = new ArrayList<>();
    private Context context;
    private DatabaseHelper databaseHelper;

    // Sort tracking
    public enum SortField {DATE, WEIGHT, NONE}
    public enum SortOrder {ASCENDING, DESCENDING}
    private SortField currentSortField = SortField.NONE;
    private SortOrder currentSortOrder = SortOrder.DESCENDING;

    // Constructor
    public WeightHistoryAdapter(Context context) {
        this.context = context;
        this.databaseHelper = new DatabaseHelper(context);
    }

    // Sort by date
    public void sortByDate() {
        if (currentSortField == SortField.DATE) {
            // Change order if already sorting by date
            currentSortOrder = (currentSortOrder == SortOrder.ASCENDING)
                    ? SortOrder.DESCENDING
                    : SortOrder.ASCENDING;
        } else {
            // Default to sorting by descending date when first sorting by date
            currentSortField = SortField.DATE;
            currentSortOrder = SortOrder.DESCENDING;
        }

        Collections.sort(weightEntries, (entry1, entry2) -> {
            int comparison = entry1.getDate().compareTo(entry2.getDate());
            return currentSortOrder == SortOrder.ASCENDING ? comparison : -comparison;
        });

        notifyDataSetChanged();
    }

    // Sort by weight
    public void sortByWeight() {
        if (currentSortField == SortField.WEIGHT) {
            // Change order if already sorting by weight
            currentSortOrder = (currentSortOrder == SortOrder.ASCENDING)
                    ? SortOrder.DESCENDING
                    : SortOrder.ASCENDING;
        } else {
            // Default to sorting by descending weight when first sorting by weight
            currentSortField = SortField.WEIGHT;
            currentSortOrder = SortOrder.DESCENDING;
        }

        Collections.sort(weightEntries, (entry1, entry2) -> {
            int comparison = Double.compare(entry1.getWeight(), entry2.getWeight());
            return currentSortOrder == SortOrder.ASCENDING ? comparison : -comparison;
        });

        notifyDataSetChanged();
    }

    // Get current sort field
    public SortField getCurrentSortField() {
        return currentSortField;
    }

    // Get current sort order
    public SortOrder getCurrentSortOrder() {
        return currentSortOrder;
    }

    // Set the weight entries data
    public void setWeightEntries(List<WeightEntry> entries) {
        weightEntries = entries;
        // Reset sort when new data is loaded
        currentSortField = SortField.NONE;
        notifyDataSetChanged();
    }

    // Create new views
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Create a new view
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.weight_history_item, parent, false);

        return new ViewHolder(view);
    }

    // Replace the contents of a view
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        // Get item from our list
        WeightEntry entry = weightEntries.get(position);

        // Format the date nicely
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateFormatted = dateFormat.format(entry.getDate());

        // Set the date text
        holder.dateTextView.setText(dateFormatted);

        // Set the weight text with one decimal place
        holder.weightTextView.setText(String.format("%.1f lbs", entry.getWeight()));

        // Show notes if they exist
        if (entry.hasNotes()) {
            holder.notesTextView.setText("Notes: " + entry.getNotes());
            holder.notesTextView.setVisibility(View.VISIBLE);
        } else {
            holder.notesTextView.setVisibility(View.GONE);
        }

        // Make the rows alternate colors
        if (position % 2 == 0) {
            // Even rows are white
            holder.itemView.setBackgroundColor(0xFFFFFFFF);
        } else {
            // Odd rows are light gray
            holder.itemView.setBackgroundColor(0xFFF5F5F5);
        }

        // Set up delete button click
        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Delete this entry
                int entryPosition = holder.getAdapterPosition();
                deleteWeight(entryPosition);
            }
        });
    }

    // Return the size of the dataset
    @Override
    public int getItemCount() {
        return weightEntries.size();
    }

    // Delete a weight entry
    private void deleteWeight(int position) {
        // Get the entry to delete
        WeightEntry entry = weightEntries.get(position);

        // Try to delete from database
        boolean success = databaseHelper.deleteWeightEntry(entry.getId());

        if (success) {
            // Remove from our list
            weightEntries.remove(position);

            // Update the view
            notifyItemRemoved(position);

            // Show success message
            Toast.makeText(context, "Weight deleted!", Toast.LENGTH_SHORT).show();

            // Update main screen
            if (context instanceof MainActivity) {
                ((MainActivity) context).loadWeightEntries();
            }
        } else {
            // Show error message
            Toast.makeText(context, "Could not delete weight", Toast.LENGTH_SHORT).show();
        }
    }

    // View holder class to hold UI elements
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView dateTextView;
        public TextView weightTextView;
        public TextView notesTextView;
        public ImageButton deleteButton;

        public ViewHolder(View view) {
            super(view);
            // Find all our views
            dateTextView = view.findViewById(R.id.dateTextView);
            weightTextView = view.findViewById(R.id.weightTextView);
            notesTextView = view.findViewById(R.id.notesTextView);
            deleteButton = view.findViewById(R.id.deleteButton);
        }
    }
}