package edu.virginia.sde.reviews;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class LogInController {

    @FXML
    private Button closeButton;

    @FXML
    private Button logInButton;

    @FXML
    private Button signUpButton;

    @FXML
    private TextField logInPassword;

    @FXML
    private TextField logInUsername;

    @FXML
    private Label statusMessage;

    public EducationDatabase educationDatabase;

    public LogInController() throws SQLException{
        educationDatabase = EducationDatabase.getInstance();
    }


    // modified initialize to make the log in work when you hit the enter button
    public void initialize(){
        try {
            educationDatabase.createTablesIfNeeded();

            // making it so someone can log in with enter! this was int eh course pack notes for us!
            logInPassword.setOnKeyPressed(event -> {
                if (event.getCode().equals(KeyCode.ENTER)) {
                    try {
                        handleLogin();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });

            logInUsername.setOnKeyPressed(event -> {
                if (event.getCode().equals(KeyCode.ENTER)) {
                    try {
                        handleLogin();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void handleLogin() throws SQLException {
        String username = this.logInUsername.getText();
        String password = this.logInPassword.getText();

        try {
            if (educationDatabase.authenticateUser(username, password)) {
                statusMessage.setText("Log In successful!");

                // Load the course search scene
                try {
                    CourseSearchController.setCurrentUser(username);
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("courseSearchScene.fxml"));
                    Parent root = loader.load();

                    Scene scene = new Scene(root);
                    Stage stage = (Stage) logInButton.getScene().getWindow();
                    stage.setScene(scene);
                    stage.show();
                } catch (IOException e) {
                    e.printStackTrace();
                    statusMessage.setText("Failed to load the course search screen.");
                }

            } else {
                statusMessage.setText("Invalid username or password. Please try again.");
            }
        } catch (UsernameNotFoundException e) {
            statusMessage.setText("Username not found. Please try again.");
        } catch (PasswordMismatchException e) {
            statusMessage.setText("Password does not match. Please try again.");
        }
    }


    public void handleSignUp() throws SQLException{
        try {
            //educationDatabase.disconnect();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("signupscene.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) signUpButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Course Reviews Sign Up");
            stage.show();

        } catch (IOException e){
            e.printStackTrace();
            statusMessage.setText("Error");
        }
    }

    public void handleClose(){
        Stage stage = (Stage) signUpButton.getScene().getWindow();
        try{
            educationDatabase.disconnect();
        } catch (SQLException e){
            e.printStackTrace();;
        }
        stage.close();
    }

    public void updateStatus(String string){
        statusMessage.setText(string);
    }
}
