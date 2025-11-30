package org.utfpr.voteflix;

public class Review {
    protected int movieId;
    protected int userId;
    protected String username;
    protected double rating;
    protected String title;
    protected String description;
    protected String date;
    protected boolean wasEdited;

    public Review(int movieId, int userId, String username, double rating, String title, String description, String date, boolean wasEdited) {
        this.movieId = movieId;
        this.userId = userId;
        this.username = username;
        this.rating = rating;
        this.title = title;
        this.description = description;
        this.date = date;
        this.wasEdited = wasEdited;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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
        this.date = date;
    }

    public boolean getWasEdited() {
        return wasEdited;
    }

    public void setWasEdited(boolean wasEdited) {
        this.wasEdited = wasEdited;
    }
}
