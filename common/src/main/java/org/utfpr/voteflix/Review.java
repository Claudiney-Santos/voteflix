package org.utfpr.voteflix;

public class Review {
    protected int id;
    protected int movieId;
    protected String username;
    protected double rating;
    protected String title;
    protected String description;
    protected String date;
    protected boolean wasEdited;

    public Review(int id, int movieId, String username, double rating, String title, String description, String date, boolean wasEdited) {
        this.movieId = movieId;
        this.id = id;
        this.username = username;
        this.rating = rating;
        this.title = title;
        this.description = description;
        setDate(date);
        this.wasEdited = wasEdited;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public double getRating() {
        return this.rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        if(date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            String[] parts = date.split("-");
            date = parts[2] + "/" + parts[1] + "/" + parts[0];
        }
        this.date = date;
    }

    public boolean getWasEdited() {
        return wasEdited;
    }

    public void setWasEdited(boolean wasEdited) {
        this.wasEdited = wasEdited;
    }
}
