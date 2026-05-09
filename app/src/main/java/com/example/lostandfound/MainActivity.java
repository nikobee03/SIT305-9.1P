package com.example.lostandfound;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;

/**
 * Main screen of the app.
 * Shows all lost/found items in a RecyclerView, lets the user filter by category,
 * open the map, and optionally filter items by distance from the current location.
 */
public class MainActivity extends AppCompatActivity {

    // Database helper used to read and filter saved items from SQLite
    private DatabaseHelper dbHelper;

    // Adapter that binds Item objects to the RecyclerView rows
    private ItemAdapter adapter;

    // RecyclerView that displays the item list
    private RecyclerView recyclerView;

    // Spinner used to filter items by category
    private Spinner filterSpinner;

    // Text input for radius search in kilometres
    private EditText radiusInput;

    // Used to access the device's location services
    private FusedLocationProviderClient fusedLocationClient;

    // Stores the user's current location for radius-based filtering
    private Location currentLocation;

    // Tracks the currently selected category filter
    private String currentFilter = "All";

    // Prevents the spinner listener from firing too early during initial setup
    private boolean spinnerInitialized = false;

    /**
     * Opens AddItemActivity and reloads the list when that screen closes.
     */
    private final ActivityResultLauncher<Intent> addItemLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> loadItems());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create helper for database access
        dbHelper = new DatabaseHelper(this);

        // Create location client used for getting current location
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Connect UI elements from the layout
        recyclerView = findViewById(R.id.recyclerView);
        filterSpinner = findViewById(R.id.filterSpinner);
        radiusInput = findViewById(R.id.radiusInput);
        Button addButton = findViewById(R.id.addButton);
        Button mapButton = findViewById(R.id.mapButton);
        Button useRadiusButton = findViewById(R.id.useRadiusButton);

        // Use a vertical list layout for the RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Category values shown in the spinner
        String[] categories = {"All", "Electronics", "Pets", "Wallets", "Keys", "Documents"};

        // Attach the category list to the spinner
        filterSpinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        ));

        // Delay the first selection callback until the spinner is fully ready
        filterSpinner.post(() -> {
            spinnerInitialized = true;
            filterSpinner.setSelection(0);
        });

        // Respond when the user selects a category from the spinner
        filterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                // Store the selected category
                currentFilter = categories[position];

                // Reload items only after the spinner has finished initializing
                if (spinnerInitialized) {
                    loadItems();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Default back to showing all items
                currentFilter = "All";
            }
        });

        // Open the add-item screen
        addButton.setOnClickListener(v ->
                addItemLauncher.launch(new Intent(this, AddItemActivity.class))
        );

        // Open the map and pass the user's current location
        mapButton.setOnClickListener(v -> {
            // Make sure location permission has been granted
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                        2002
                );
                return;
            }

            // Request a fresh current location fix
            fusedLocationClient.getCurrentLocation(
                    new com.google.android.gms.location.CurrentLocationRequest.Builder()
                            .setPriority(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY)
                            .build(),
                    null
            ).addOnSuccessListener(location -> {
                Intent intent = new Intent(MainActivity.this, MapActivity.class);

                // Pass the user's coordinates to the map screen if available
                if (location != null) {
                    intent.putExtra("userLat", location.getLatitude());
                    intent.putExtra("userLng", location.getLongitude());
                }

                startActivity(intent);
            });
        });

        // Reload the list when the radius button is pressed
        useRadiusButton.setOnClickListener(v -> {
            getCurrentLocation();
            loadItems();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh the list whenever the activity becomes visible again
        loadItems();
    }

    /**
     * Gets the user's current location using the older last-known-location method.
     * This method currently stores the result in currentLocation for radius filtering.
     */
    private void getCurrentLocation() {
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
        ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                    2001
            );
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;
                loadItems();
            }
        });
    }

    /**
     * Loads items from the database, applies category filtering,
     * and optionally applies radius filtering if a current location is available.
     */
    private void loadItems() {
        ArrayList<Item> items;

        // First apply category filter
        if (currentFilter == null || currentFilter.equals("All")) {
            items = dbHelper.getAllItems();
        } else {
            items = dbHelper.getItemsByCategory(currentFilter);
        }

        // Then apply radius filter if the user entered a radius and a location exists
        String radiusText = radiusInput.getText().toString().trim();
        if (currentLocation != null && !radiusText.isEmpty()) {
            try {
                double radiusKm = Double.parseDouble(radiusText);
                ArrayList<Item> filtered = new ArrayList<>();

                for (Item item : items) {
                    if (!Double.isNaN(item.getLatitude()) && !Double.isNaN(item.getLongitude())) {
                        double distance = GeoUtils.distanceKm(
                                currentLocation.getLatitude(),
                                currentLocation.getLongitude(),
                                item.getLatitude(),
                                item.getLongitude()
                        );

                        if (distance <= radiusKm) {
                            filtered.add(item);
                        }
                    }
                }

                items = filtered;
            } catch (Exception ignored) {
            }
        }

        // Show the final list in the RecyclerView
        adapter = new ItemAdapter(this, items);
        recyclerView.setAdapter(adapter);
    }
}