package edu.virginia.sde.reviews;
// resources: how to get the database values into the scene:
// https://stackoverflow.com/questions/11180884/how-to-populate-a-tableview-that-is-defined-in-an-fxml-file-that-is-designed-in
// this my controller class for course search screen
// these are all the imports-----------------
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.ResultSet;

// linked this to the scenebuilder FXLA
public class CourseSearchController {
    // here are all of my FXML elements!
    // here are all the elements on our scenebuilder!
    @FXML
    private Label errorLabel;
    @FXML
    private TextField mnemonicField;
    @FXML
    private TextField numberField;
    @FXML
    private TextField titleField;
    @FXML
    private Button addButton;
    @FXML
    private Button searchButton;
    @FXML
    private TableView<Course> coursesTable;
    @FXML
    private TableColumn<Course, String> mnemonicColumn;
    @FXML
    private TableColumn<Course, Integer> numberColumn;
    @FXML
    private TableColumn<Course, String> titleColumn;
    @FXML
    private TableColumn<Course, Double> averageRatingColumn;

    private EducationDatabase coursesDatabase;
    // i am keeping track of the current user
    public static String currentUser = "";

    // this is the initialize method and its the first thing I go! I am using a lot of print statements here for debugging
    // but the print statements aren't needed and I will likly comment out during submission!
    public void initialize() {
        System.out.println("Initializing our controller for course search screen, printing this!");
        try {
            // initialzing database
            coursesDatabase = EducationDatabase.getInstance();
            // letting me know its initilized
            System.out.println("Database initialized here!");
            // setting up the table!
            setupTheCourseTable();
            // letting me know that was successful
            System.out.println("Course table setup complete!");
            // load all the courses
            loadAllCourses();
            // letting me know thats done!
            System.out.println("Courses loaded in to table!");
        } catch (SQLException e) {
            // catching SQL error
            e.printStackTrace();
            System.out.println("Initialization failed unfortunately, here is the error message: " + e.getMessage());
        }
    }
    // this method sets the current user
    public static void setCurrentUser(String user){
        // setting current user so we can pass it along to the next scenes
        currentUser = user;
    }

    // This is a HELPER method for the setting up the course table!
    private void setupTheCourseTable() {
        // using the JAVA FX property stuff for getting the values into each columns
        mnemonicColumn.setCellValueFactory(cellData -> cellData.getValue().mnemonicProperty());
        numberColumn.setCellValueFactory(cellData -> cellData.getValue().courseNumberProperty().asObject());
        titleColumn.setCellValueFactory(cellData -> cellData.getValue().titleProperty());
        averageRatingColumn.setCellValueFactory(cellData -> cellData.getValue().averageRatingProperty().asObject());
    }

    // Here is the method to load all the courses
    private void loadAllCourses() {
        // we are going to use soemething from FXcollections called an observableList
        ObservableList<Course> allCourses = FXCollections.observableArrayList();
        try {
            // ill search  ALL ccourses
            ResultSet allResults = coursesDatabase.searchCourses("", "", "");
            // counter for the counter
            int countOfEntries = 0;
            // go through each
            while (allResults.next()) {
                Course course = new Course(
                        allResults.getString("subject_mnemonic"),
                        allResults.getInt("course_number"),
                        allResults.getString("course_title"),
                        allResults.getDouble("average_rating")
                );
                // For debugging what course i loaded
                System.out.println("Loaded this course: " + course.toString());
                countOfEntries++; // incrementing entries
                // add course
                allCourses.add(course);
            }
            // For the sake of it printing out the total courses I loaded
            System.out.println("Total courses loaded: " + countOfEntries);
            //clearing hold datiting and setting need (need this for example after adding course or searching a course)
            Platform.runLater(() -> {
                coursesTable.getItems().clear();
                coursesTable.setItems(allCourses);
            });
        } catch (SQLException e) {
            // catching SQL exception
            e.printStackTrace();
            System.out.println("Failed to load all/some courses, here is the error: " + e.getMessage());
        }
    }

    // this is the handle method for the add course button!
    @FXML
    private void handleAddCourse() {
        try {
            // first i am getting the field inputs
            String theMnemonic = mnemonicField.getText().trim().toUpperCase();
            String theNumberForCourse = numberField.getText().trim();
            String theTitle = titleField.getText().trim();

            // then I am validating each of them as wanted by the instructions!
            if (!theMnemonic.matches("^[A-Z]{2,4}$")) {
                // if not i am showing an error message in the app as said my instructions!
                errorLabel.setText("Subject mnemonic must be 2-4 uppercase letters!");
                return;
            }
            // validating that the number is 4 digits
            if (!theNumberForCourse.matches("\\d{4}")) {
                // showing error message
                errorLabel.setText("Course number must be exactly 4 digits!");
                return;
            }
            // if there is no title or its more the 50 characters
            if (theTitle.isEmpty() || theTitle.length() > 50) {
                // I am showing error message
                errorLabel.setText("Title must be 1-50 characters long!");
                return;
            }

            // number is converted to int
            int numberRn = Integer.parseInt(theNumberForCourse);

            // Attempt to add the course using the database add method
            coursesDatabase.addCourse(theMnemonic, numberRn, theTitle);

            // Reload all courses to display the newly added course
            loadAllCourses();

            // Clear any existing error message
            errorLabel.setText("The course added successfully!");
        } catch (SQLException e) {
            // catch the SQL exception
            // if the exception thrown is Course already exists that means we are adding a duplicate course
            // so we don't want to so that and we are going to print it saying that
            if (e.getMessage().contains("Course already exists!")) {
                errorLabel.setText("This course is already available in database.");
            } else {
                // otherwise it was just a failure to add the course!
                errorLabel.setText("Sorry, we failed to add this course unfortunately: " + e.getMessage());
            }
        }
    }

    // this makes each course clickable!
    public void handleCourseSelection(MouseEvent event) throws IOException {
        //  this gets the selection of the course! what ever you click si the selected course
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        // if nothing then nothing lol
        if(selectedCourse==null){
            return;
        }

        try {
            // this is all based on the courseID
            int courseID = coursesDatabase.getCourseID(
                    selectedCourse.getMnemonic(),
                    selectedCourse.getCourseNumber(),
                    selectedCourse.getTitle()
            );
            // get user so when we go tot eh course reviews page we have the user there!
            ReviewsController.setCurrentUser(currentUser);

            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("coursereviews.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            ReviewsController reviewsController = fxmlLoader.getController();
            reviewsController.setCurrCourse(selectedCourse, courseID);
            Stage stage = (Stage) coursesTable.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        }
        catch (SQLException e) {
            errorLabel.setText("Failed to retrieve the course ID here, printing error message right now: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // HANDLING THE SEARCH BUTTON
    @FXML
    private void handleSearch() {
        // getting everything from the field
        String theMnemonic = mnemonicField.getText().trim().toUpperCase();
        String theNumber = numberField.getText().trim();
        String theTitle = titleField.getText().trim();

        ObservableList<Course> allCourses = FXCollections.observableArrayList(); // Prepare an observable list to hold the search results

        try {
            // searchCourses
            ResultSet rs = coursesDatabase.searchCourses(theMnemonic, theNumber, theTitle);
            while (rs.next()) {
                // adding every course
                allCourses.add(new Course(
                        rs.getString("subject_mnemonic"),
                        rs.getInt("course_number"),
                        rs.getString("course_title"),
                        rs.getDouble("average_rating")
                ));
            }
            //clearing and set courses!
            Platform.runLater(() -> {
                coursesTable.getItems().clear();
                coursesTable.setItems(allCourses);
                // if nothing is matching then I want to show that nothing is matching
                if (allCourses.isEmpty()) {
                    errorLabel.setText("No courses found matching the search criteria.");
                } else {
                    // otherwise its nothing there
                    errorLabel.setText("");
                }
            });
        } catch (SQLException ex) {
            // If a SQL error occurs, update the UI to show the error message
            Platform.runLater(() -> {
                errorLabel.setText("Failed to fetch courses: " + ex.getMessage());
            });
            ex.printStackTrace();
        }
    }


    // now we want to handle the MyReviews button

    @FXML
    private void handleMyReviews() throws SQLException{
        // here we have put the code to switch to the myReviews page!
        try {
            MyReviewsController.setCurrentUser(currentUser);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("myreviewsscene.fxml"));
            Parent root = loader.load();

            // Set the scene to the stage
            Scene scene = new Scene(root);
            Stage stage = (Stage) errorLabel.getScene().getWindow(); // Get current stage
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            // printing for debugging
            System.out.println("Failed to switch scenes");
        }
    }

    // this is for the button to log out so it should take us back to the log in screen
    @FXML
    private void handleLogout() throws SQLException{
        try {
            // Load the login scene FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("loginscene.fxml"));
            Parent loginRoot = loader.load();

            // Set the login scene to the current stage
            Scene loginScene = new Scene(loginRoot);
            Stage stage = (Stage) errorLabel.getScene().getWindow();
            stage.setScene(loginScene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            // otherwise print the following
            errorLabel.setText("Failed to log out and load login scene, unfortunately: " + e.getMessage());
        }
    }
}