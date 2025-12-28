package edu.virginia.sde.reviews;

import java.io.IOException;
import java.sql.SQLException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.input.KeyCode;

public class SignUpController {

    @FXML
    private Button closeButton;

    @FXML
    private TextField signupUsername;

    @FXML
    private TextField signupPassword;

    @FXML
    private Button signUpButton;

    @FXML
    private Button logInButton;

    @FXML
    private Label statusMessage;

    public EducationDatabase educationDatabase;

    // do we need to initialize the data base again if we are using the same database?
    public SignUpController() throws SQLException{
        educationDatabase = EducationDatabase.getInstance();
    }

    // modified initialize method to work for the enter key
    public void initialize(){
        try {
            //userDatabase.connect();
            educationDatabase.createTablesIfNeeded();
            // this is for signing up with enter key!
            signupPassword.setOnKeyPressed(event -> {
                if (event.getCode().equals(KeyCode.ENTER)) {
                    try {
                        handleSignUp(null);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });

            signupUsername.setOnKeyPressed(event -> {
                if (event.getCode().equals(KeyCode.ENTER)) {
                    try {
                        handleSignUp(null);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void handleSignUp(ActionEvent event) throws SQLException{

        String username = signupUsername.getText();
        String password = signupPassword.getText();

        if (password.length() < 8) {
            statusMessage.setText("Password must be at least 8 characters.");
        }

        try {
            if (educationDatabase.isUserNameTaken(username)) {
                statusMessage.setText("Username already taken.");
            } else {
                educationDatabase.addNewUser(username, password);
                statusMessage.setText("Account created successfully!");

                //TO DO: transition to next part of the assignment

                


            }
        } catch (SQLException e) {
            e.printStackTrace();
            statusMessage.setText("Error: Could not create user.");
        }
    }

    public void handleLogIn() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("loginscene.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) logInButton.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            statusMessage.setText("Error loading login screen.");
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
}