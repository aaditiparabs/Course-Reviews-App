package edu.virginia.sde.reviews;

import java.io.IOException;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class MyReviewsController {

    @FXML
    private TableColumn<Review, String> commentColumn;

    @FXML
    private Label errorLabel;

    @FXML
    private TableColumn<Review, String> mnemonicColumn;

    @FXML
    private TableColumn<Review, String> numberColumn;

    @FXML
    private TableColumn<Review, Integer> ratingColumn;

    @FXML
    private TableView<Review> reviewsTable;

    @FXML
    private TableColumn<Review, String> titleColumn;

    @FXML
    private Label title;

    public EducationDatabase reviewsDatabase;

    public static String currentUser;
    
    public EducationDatabase coursesDatabase;

    public void initialize() {
        try {
            //initialize database
            coursesDatabase = EducationDatabase.getInstance();

            //set up table
            mnemonicColumn.setCellValueFactory(cellData -> {
                try {
                    Review review = cellData.getValue();
                    Course course = coursesDatabase.getCourseByID(review.getCourseID());
                    return course.mnemonicProperty();
                } catch (Exception e) {
                    System.out.println("loading table went wrong");
                    e.printStackTrace();
                    return null;
                }
                
            });
            
            numberColumn.setCellValueFactory(cellData -> {
                try {
                    Review review = cellData.getValue();
                    Course course = coursesDatabase.getCourseByID(review.getCourseID());
                    return course.courseNumberAsStringProperty();
                } catch (Exception e) {
                    System.out.println("loading table went wrong");
                    e.printStackTrace();
                    return null;
                }
                
            });

            titleColumn.setCellValueFactory(cellData -> {
                try{
                    Review review = cellData.getValue();
                    Course course = coursesDatabase.getCourseByID(review.getCourseID());
                    return course.titleProperty();
                } catch (SQLException e){
                    System.out.println("loading table went wrong");
                    e.printStackTrace();
                    return null;
                }
                
            });

            commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));
            ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));            

            //load all reviews of current user
            try {
                ObservableList<Review> reviews = null;
                reviews = FXCollections.observableArrayList(coursesDatabase.getReviewsByUser(currentUser));
                reviewsTable.setItems(reviews);
                setTitle();
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("Failed to getReviewsByCourse"+e.getMessage());
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Initialization failed unfortunately, here is the error message: " + e.getMessage());
        }
    }
    public void setTitle(){
        title.setText("My Reviews Page for: "+currentUser);
    }

    public static void setCurrentUser(String user){
        currentUser = user;

    }

    @FXML
    public void handleClose(){
        Stage stage = (Stage) reviewsTable.getScene().getWindow();
        stage.close();
    }

    @FXML
    void handleCourseSearchButton(ActionEvent event) throws SQLException{
        try {
            CourseSearchController.setCurrentUser(currentUser);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("courseSearchScene.fxml"));
            Parent root = loader.load();

            // Set the scene to the stage
            Scene scene = new Scene(root);
            Stage stage = (Stage) reviewsTable.getScene().getWindow(); // Get current stage
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Failed to load the course search screen.");
        }
    }

    @FXML
    void handleLogout(ActionEvent event) throws SQLException{
        try {
            // Load the login scene FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("loginscene.fxml"));
            Parent loginRoot = loader.load();

            // Set the login scene to the current stage
            Scene loginScene = new Scene(loginRoot);
            Stage stage = (Stage) reviewsTable.getScene().getWindow(); // Use any component to get the current stage
            stage.setScene(loginScene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Failed to log out and load login scene: " + e.getMessage());
        }
    }

    @FXML
    void handleReviewSelection(MouseEvent event){        
        Review review = reviewsTable.getSelectionModel().getSelectedItem();

        if(review==null){
            return;
        }

        try {
            Course currCourse = coursesDatabase.getCourseByID(review.getCourseID());

            ReviewsController.setCurrentUser(currentUser);

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("coursereviews.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            ReviewsController reviewsController = fxmlLoader.getController();
            reviewsController.setCurrCourse(currCourse, review.getCourseID());
            Stage stage = (Stage) reviewsTable.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        }
        catch (SQLException e) {
            errorLabel.setText("Failed to retrieve course ID: " + e.getMessage());
            e.printStackTrace();
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }

}
