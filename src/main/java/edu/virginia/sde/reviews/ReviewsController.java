//how to get the database values into the scene: https://stackoverflow.com/questions/11180884/how-to-populate-a-tableview-that-is-defined-in-an-fxml-file-that-is-designed-in
package edu.virginia.sde.reviews;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.Timestamp;

public class ReviewsController {
    @FXML
    private Label titleText;
    //    @FXML
//    private TextField averageRating;
    @FXML
    private Button backButton;
    //@FXML
    //private Button addReviewButton;
    @FXML
    private TableView<Review> reviewsTable;
    @FXML
    private TableColumn<Review, String> commentColumn;
    @FXML
    private TableColumn<Review, Double> ratingColumn;
    @FXML
    private TableColumn<Review, Timestamp> timeStampColumn;
    @FXML
    private Label errorLabel;
    @FXML
    private TextField ratingInput;
    @FXML
    private TextArea commentInput;
    @FXML
    private Button submitReviewButton;
    @FXML
    private Button deleteButton;


    private EducationDatabase db;

    public Course currCourse;
    public int currCourseId;
    public static String currentUser;
//    public static String currCourseName = currCourse.getName();
//    public static String currCourseMnemonic = currCourse.getMnemonic();
//    public static int currCourseNum = currCourse.getCourseNumber();

    public void setCurrCourse(Course course, int courseId) {
        this.currCourse = course;
        this.currCourseId = courseId;

        loadReviews();
        loadUserReview();
        setTitle();
        //refreshCourseDetails();
    }


    public static void setCurrentUser(String user){
        currentUser = user;
    }

    /*
    public void setTitle(){
        //titleText.setText("Course Reviews Page for "+currCourse.getMnemonic()+currCourse.getCourseNumber()+" "+currCourse.getName());
        titleText.setText(String.format("Course Reviews Page for %s %d: %s - Average Rating: %.2f",
                currCourse.getMnemonic(), currCourse.getCourseNumber(), currCourse.getName(), currCourse.getAverageRating()));
    }

     */

    public void setTitle(){
        try {
            double averageRating = db.getCourseAverageRating(currCourseId);
            titleText.setText(String.format("Course Reviews Page for %s %d: %s - Average Rating: %.2f",
                    currCourse.getMnemonic(), currCourse.getCourseNumber(), currCourse.getName(), averageRating));
        } catch (SQLException e) {
            System.out.println("Error retrieving average rating: " + e.getMessage());
            errorLabel.setText("Error retrieving average rating: " + e.getMessage());
        }
    }




    private void loadReviews(){
        //db = new EducationDatabase();
        //ObservableList<Review> reviews = null;
        try {
            db = EducationDatabase.getInstance();
            ObservableList<Review> reviews = null;
            System.out.println("collecting reviews for course:"+currCourse);
            reviews = FXCollections.observableArrayList(db.getReviewsByCourse(currCourseId));
            System.out.println("reviews for the current course were found");
            reviewsTable.setItems(reviews);
            System.out.println("reviews were added to the table");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to getReviewsByCourse"+e.getMessage());
        }
        //reviewsTable.setItems(reviews);
        //System.out.println("reviews were added to the table");
        //load reviews for the proper course

    }

    // load user review method
    public void loadUserReview() {
        try {
            Review review = db.getUserReview(currentUser, currCourseId);
            if (review != null) {
                ratingInput.setText(String.valueOf(review.getRating()));
                commentInput.setText(review.getComment());
            } else {
                ratingInput.clear();
                commentInput.clear();
            }
        } catch (SQLException e) {
            errorLabel.setText("Error loading review: " + e.getMessage());
        }
    }

    public void refreshCourseDetails() {
        try {
            this.currCourse = db.getCourseByID(currCourseId);
            loadReviews();
            loadUserReview();
            setTitle();  // Update the title with the refreshed course
        } catch (SQLException e) {
            errorLabel.setText("Error refreshing course data: " + e.getMessage());
        }
    }



    @FXML
    public void initialize() {
        //

        //ReviewsDatabase db = new ReviewsDatabase();
        try {
            System.out.println("attempting to initialize reviews table");
            timeStampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
            commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
            ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
            System.out.println("reviews table successfully initialized");
        } catch (Exception e) {
            System.out.println("Failed to initialize reviews table");
            e.printStackTrace();
        }
    }



    @FXML
    private void handleDeleteMyReview() {
        try {
            System.out.println("attempting to delete a review for the current course and user");
            db.deleteReview(currentUser, currCourseId);
            refreshCourseDetails();
            commentInput.clear();
            ratingInput.clear();
            errorLabel.setText("");


        }
        catch (Exception e) {
            System.out.println("Failed to delete a review for the current course and user");
            e.printStackTrace();
        }
        try {
            loadReviews();
        }
        catch (Exception e) {
            System.out.println("reviews were not reloaded correctly");
            e.printStackTrace();
        }

    }






    @FXML
    private void handleAddReview() {
        try {
            String comment = commentInput.getText().trim();
            String rating = ratingInput.getText().trim();

            if (!rating.matches("[1-5]")) {
                errorLabel.setText("Rating must be an integer between 1-5.");
                return;
            }

            int ratingNum = Integer.parseInt(rating);

            boolean reviewExists = db.checkIfUserReviewExists(currentUser, currCourseId);

            // Depending on whether the review exists, add new or update existing
            if (reviewExists) {
                db.editReview(currentUser, currCourseId, ratingNum, comment);
                errorLabel.setText("You may only have one review, and your review was updated successfully!");
            } else {
                db.addReview(currentUser, currCourseId, ratingNum, comment);
                errorLabel.setText("Your review was added successfully!");
            }

            // Clearing the input fields
            commentInput.clear();
            ratingInput.clear();
            refreshCourseDetails();
            //setTitle();
            //loadUserReview();
        } catch (SQLException e) {
            errorLabel.setText("Failed to process your review: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @FXML
    private void handleBackButton() {
        try {
            System.out.println("Back button clicked-going back to course search");
            // load course Search FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("courseSearchScene.fxml"));
            Parent courseSearchRoot = loader.load();
            Scene currentScene = backButton.getScene();
            currentScene.setRoot(courseSearchRoot);
        } catch (Exception e) {
            System.out.println("was not able to go back to course search page" + e.getMessage());
            e.printStackTrace();
        }
    }


}