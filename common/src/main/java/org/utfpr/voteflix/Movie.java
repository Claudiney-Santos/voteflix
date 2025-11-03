package org.utfpr.voteflix;

import java.util.ArrayList;

public class Movie {
    protected int id;
    protected String title;
    protected String director;
    protected int year;
    protected ArrayList<Genre> genres;
    protected String synopsis;
    protected int voteCount;
    protected double averageRating;

    public Movie(int id, String title, String director, int year, ArrayList<Genre> genres, String synopsis, int voteCount, double averageRating) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.year = year;
        this.genres = genres;
        this.synopsis = synopsis;
        this.voteCount = voteCount;
        this.averageRating = averageRating;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDirector() {
        return director;
    }

    public int getYear() {
        return year;
    }

    public ArrayList<Genre> getGenres() {
        return genres;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public double getAverageRating() {
        return averageRating;
    }
}
