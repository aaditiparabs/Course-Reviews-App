package edu.virginia.sde.reviews;

import java.sql.Timestamp;

public class Review {
    private String username;
    private int courseID;
    private int rating;
    private String comment;
    private Timestamp timestamp;

    public Review(String username, int courseID, int rating, String comment, Timestamp timestamp) {
        this.username = username;
        this.courseID = courseID;
        this.rating = rating;
        this.comment = comment;
        this.timestamp = timestamp;
    }

    public String getUsername(){
        return username;
    }
    public int getCourseID(){
        return courseID;
    }
    public int getRating(){
        return rating;
    }
    public String getComment(){
        return comment;
    }
    public Timestamp getTimestamp(){
        return timestamp;
    }
}
