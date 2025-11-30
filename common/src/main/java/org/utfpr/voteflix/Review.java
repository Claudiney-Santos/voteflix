package org.utfpr.voteflix;

public class Review {
    protected String movieId;
    protected String userId;
    protected String username;
    protected double rating;
    protected String synopsis;
    protected String date;
    protected boolean wasEdited;

    public Review(String movieId, String userId, String username, int rating, String synopsis, String date, boolean wasEdited) {
        this.movieId = movieId;
        this.userId = userId;
        this.username = username;
        this.rating = rating;
        this.synopsis = synopsis;
        this.date = date;
        this.wasEdited = wasEdited;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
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

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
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
