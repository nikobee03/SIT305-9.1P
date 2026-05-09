package com.example.lostandfound;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

/**
 * RecyclerView adapter responsible for displaying each Lost/Found item in the list.
 * It binds item data to the row layout and handles row click navigation to the detail screen.
 */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {

    // Context used to inflate layouts and start new activities
    private final Context context;

    // List of Item objects to display in the RecyclerView
    private final ArrayList<Item> items;

    /**
     * Constructor that receives the app context and the list of items to display.
     *
     * @param context the current activity context
     * @param items the list of items to show
     */
    public ItemAdapter(Context context, ArrayList<Item> items) {
        this.context = context;
        this.items = items;
    }

    /**
     * ViewHolder class that stores references to the row views.
     * This improves performance by avoiding repeated findViewById calls.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, subtitle, dateTime;
        ImageView image;

        /**
         * Connects Java variables to the views defined in item_row.xml.
         *
         * @param itemView the row layout view
         */
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.rowTitle);
            subtitle = itemView.findViewById(R.id.rowSubtitle);
            dateTime = itemView.findViewById(R.id.rowDateTime);
            image = itemView.findViewById(R.id.rowImage);
        }
    }

    /**
     * Called when the RecyclerView needs a new row view.
     * Inflates the item_row.xml layout and creates a ViewHolder for it.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_row, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Binds the item data to the row views at the given position.
     * This method sets the text values, image, and click behavior for each row.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Get the current item from the list
        Item item = items.get(position);

        // Set the main row title, showing whether it is Lost or Found and its category
        holder.title.setText(item.getType() + " - " + item.getCategory());

        // Set the subtitle to show the item/poster name and location
        holder.subtitle.setText(item.getName() + " | " + item.getLocation());

        // Show the date/time stamp under the row
        holder.dateTime.setText(item.getDateTime());

        // Load the image if a valid local file path exists
        if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
            java.io.File imgFile = new java.io.File(item.getImageUri());

            if (imgFile.exists()) {
                // Display the saved image from the app's internal storage
                holder.image.setImageURI(Uri.fromFile(imgFile));
            } else {
                // Fallback image if the file no longer exists
                holder.image.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            // Fallback image when no image is stored
            holder.image.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        // Open the detail screen when the user taps a row
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ItemDetailActivity.class);

            // Pass all item fields to the detail screen using intent extras
            intent.putExtra("id", item.getId());
            intent.putExtra("type", item.getType());
            intent.putExtra("category", item.getCategory());
            intent.putExtra("name", item.getName());
            intent.putExtra("phone", item.getPhone());
            intent.putExtra("description", item.getDescription());
            intent.putExtra("dateTime", item.getDateTime());
            intent.putExtra("location", item.getLocation());
            intent.putExtra("imageUri", item.getImageUri());

            // Start the ItemDetailActivity
            context.startActivity(intent);
        });
    }

    /**
     * Returns the number of rows in the RecyclerView.
     *
     * @return the total number of items to display
     */
    @Override
    public int getItemCount() {
        return items.size();
    }
}