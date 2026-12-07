package com.example.tayloriancampushub.models;

public class Event {
    private int eventId;
    private String title;
    private String description;
    private String category;
    private String location;
    private int boothCapacity;
    private int organizerId;

    public Event(int eventId, String title, String description, String category, String location, int boothCapacity, int organizerId) {
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.location = location;
        this.boothCapacity = boothCapacity;
        this.organizerId = organizerId;
    }

    public int getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public int getBoothCapacity() { return boothCapacity; }
    public int getOrganizerId() { return organizerId; }
}