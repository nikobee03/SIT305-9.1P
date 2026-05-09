package com.example.lostandfound;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity that shows the full details of one Lost/Found item.
 * It also allows the user to remove the item from the database.
 */
public class ItemDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        // Create a database helper so we can delete the selected item if needed
        DatabaseHelper dbHelper = new DatabaseHelper(this);

        // Connect the Java variables to the views in activity_item_detail.xml
        ImageView imageView = findViewById(R.id.detailImage);
        TextView title = findViewById(R.id.detailTitle);
        TextView info = findViewById(R.id.detailInfo);
        Button removeButton = findViewById(R.id.removeButton);

        // Read the item data passed from ItemAdapter through the Intent
        int id = getIntent().getIntExtra("id", -1);
        String type = getIntent().getStringExtra("type");
        String category = getIntent().getStringExtra("category");
        String name = getIntent().getStringExtra("name");
        String phone = getIntent().getStringExtra("phone");
        String description = getIntent().getStringExtra("description");
        String dateTime = getIntent().getStringExtra("dateTime");
        String location = getIntent().getStringExtra("location");
        String imagePath = getIntent().getStringExtra("imageUri");

        // Display the item type and category at the top of the screen
        title.setText(type + " | " + category);

        // Display the remaining item details in a formatted text block
        info.setText(
                "Name: " + name +
                        "\nPhone: " + phone +
                        "\nDescription: " + description +
                        "\nDate/Time: " + dateTime +
                        "\nLocation: " + location
        );

        // Load the image from the local file path saved in internal storage
        // This avoids using external gallery URIs that may cause permission errors
        if (imagePath != null && !imagePath.isEmpty()) {
            java.io.File imgFile = new java.io.File(imagePath);

            // Only try to show the image if the file still exists
            if (imgFile.exists()) {
                imageView.setImageURI(Uri.fromFile(imgFile));
            } else {
                // Show a placeholder image if the file is missing
                imageView.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            // Show a placeholder image if no image was saved
            imageView.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        // Remove the item from the database when the user taps the button
        removeButton.setOnClickListener(v -> {
            dbHelper.deleteItem(id);

            // Give the user feedback that the item was removed successfully
            Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();

            // Close this screen and return to the main list
            finish();
        });
    }
}