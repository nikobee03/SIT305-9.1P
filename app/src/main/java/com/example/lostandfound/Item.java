package com.example.lostandfound;

/**
 * Model class that represents one Lost/Found item in the app.
 * Each object stores the data for a single listing.
 */
public class Item {

    // Unique database ID for this item
    private int id;

    // Indicates whether the item is "Lost" or "Found"
    private String type;

    // Category of the item, such as Electronics, Pets, Wallets, etc.
    private String category;

    // Name of the item or the person posting the item
    private String name;

    // Contact phone number for the poster
    private String phone;

    // Description of the item and any identifying details
    private String description;

    // Date and time the item was posted
    private String dateTime;

    // Textual location value saved with the listing
    private String location;

    // Local path or URI string for the saved image
    private String imageUri;

    // Latitude coordinate for map display and radius filtering
    private double latitude;

    // Longitude coordinate for map display and radius filtering
    private double longitude;

    /**
     * Creates a new Item object containing all fields for one listing.
     *
     * @param id database row ID
     * @param type lost or found
     * @param category item category
     * @param name item name or poster name
     * @param phone contact number
     * @param description item description
     * @param dateTime posting date/time
     * @param location location text
     * @param imageUri image file path or URI
     * @param latitude item latitude
     * @param longitude item longitude
     */
    public Item(int id, String type, String category, String name, String phone, String description,
                String dateTime, String location, String imageUri, double latitude, double longitude) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.imageUri = imageUri;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Returns the database ID
    public int getId() { return id; }

    // Returns whether the item is Lost or Found
    public String getType() { return type; }

    // Returns the category name
    public String getCategory() { return category; }

    // Returns the item/poster name
    public String getName() { return name; }

    // Returns the contact phone number
    public String getPhone() { return phone; }

    // Returns the description text
    public String getDescription() { return description; }

    // Returns the date/time text
    public String getDateTime() { return dateTime; }

    // Returns the saved location text
    public String getLocation() { return location; }

    // Returns the image path or URI
    public String getImageUri() { return imageUri; }

    // Returns the saved latitude value
    public double getLatitude() { return latitude; }

    // Returns the saved longitude value
    public double getLongitude() { return longitude; }
}