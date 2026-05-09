package com.example.lostandfound;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

/**
 * Screen that lets the user search for a location and convert it into coordinates.
 * The selected address and coordinates are returned to AddItemActivity.
 */
public class LocationPickerActivity extends AppCompatActivity {

    // Search field with dropdown suggestions
    private AutoCompleteTextView searchBox;

    // Stores the latitude of the selected place
    private double pickedLat = Double.NaN;

    // Stores the longitude of the selected place
    private double pickedLng = Double.NaN;

    // Stores the readable address that will be returned to the previous screen
    private String pickedAddress = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_picker);

        // Connect UI elements from the layout
        searchBox = findViewById(R.id.searchBox);
        Button searchButton = findViewById(R.id.searchButton);
        Button useButton = findViewById(R.id.useButton);

        // Sample suggestions shown in the dropdown list
        String[] hints = {"Melbourne Central", "Federation Square", "Flinders Street Station", "RMIT City Campus"};

        // Attach autocomplete suggestions to the search box
        searchBox.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                hints
        ));

        // Search for the typed location when the user taps the search button
        searchButton.setOnClickListener(v -> geocodeAndPreview());

        // Return the selected location to AddItemActivity
        useButton.setOnClickListener(v -> {
            // Make sure a location has been selected before returning
            if (pickedAddress == null) {
                Toast.makeText(this, "Search for a location first", Toast.LENGTH_SHORT).show();
                return;
            }

            // Package the chosen address and coordinates into an Intent
            Intent data = new Intent();
            data.putExtra("address", pickedAddress);
            data.putExtra("lat", pickedLat);
            data.putExtra("lng", pickedLng);

            // Return the data to the previous activity
            setResult(RESULT_OK, data);
            finish();
        });
    }

    /**
     * Uses Geocoder to convert the entered place name into a real address and coordinates.
     * If found, the first matching address is saved and shown in the search box.
     */
    private void geocodeAndPreview() {
        // Read the user's search text
        String query = searchBox.getText().toString().trim();

        // Prevent empty searches
        if (query.isEmpty()) {
            Toast.makeText(this, "Enter a location first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a Geocoder for the current locale
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        try {
            // Ask Geocoder for matching addresses from the entered text
            List<Address> addresses = geocoder.getFromLocationName(query, 5);

            // Check that at least one match was found
            if (addresses != null && !addresses.isEmpty()) {
                Address a = addresses.get(0);

                // Save the latitude and longitude of the first match
                pickedLat = a.getLatitude();
                pickedLng = a.getLongitude();

                // Save the full formatted address line
                pickedAddress = a.getAddressLine(0);

                // If the address line is missing, fall back to the typed query
                if (pickedAddress == null || pickedAddress.isEmpty()) {
                    pickedAddress = query;
                }

                // Update the text box to show the matched address
                searchBox.setText(pickedAddress);

                // Tell the user the location was found
                Toast.makeText(this, "Location found", Toast.LENGTH_SHORT).show();
            } else {
                // No match found for the search text
                Toast.makeText(this, "No matching location found", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            // Show an error if geocoding fails
            Toast.makeText(this, "Location search failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}