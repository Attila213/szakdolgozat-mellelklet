package com.example.concert_follower_copy;

public class Event {
    private String title;
    private String location;
    private int day;
    private int month;
    private int year;
    private String url;
    private boolean new_event;

    public Event() {
        // Default constructor required for Firebase
    }

    public Event(String title, String location, int day, int month, int year,String url,boolean new_event) {
        this.title = title;
        this.location = location;
        this.day = day;
        this.month = month;
        this.year = year;
        this.url = url;
        this.new_event = new_event;

    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public boolean isNew(){
        return new_event;
    }

    public String getUrl() {
        return url;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }
}
