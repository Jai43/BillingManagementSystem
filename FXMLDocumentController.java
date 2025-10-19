/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML2.java to edit this template
 */
package billingmanagementsystemfx;


import java.sql.PreparedStatement;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;


/**
 *
 * @author Jaijai
 */
public class FXMLDocumentController implements Initializable {
    
@FXML
    private Button close;

    @FXML
    private AnchorPane close_form;

    @FXML
    private Label edit_label;

    @FXML
    private Button eye_button;

    @FXML
    private Button eye_button1;

    @FXML
    private AnchorPane login_form;

    @FXML
    private FontAwesomeIcon logo;

    @FXML
    private AnchorPane main_form;

    @FXML
    private Button si_loginBtn;

    @FXML
    private PasswordField si_password;

    @FXML
    private TextField si_username;

    @FXML
    private AnchorPane signup_form;

    @FXML
    private TextField su_email;

    @FXML
    private PasswordField su_password;

    @FXML
    private Button su_signupBtn;

    @FXML
    private AnchorPane sub_form;

    @FXML
    private Button subform_loginBtn;

    @FXML
    private Button subform_signupBtn;



    
    //Database Connection 
    private Connection connect;
    private PreparedStatement prepare;
    private ResultSet result;

    


    
    
    public void login() {
        String sql = "SELECT * FROM tbl_SignUp WHERE userName = ? AND userPassword = ?";

        try {
            // 1. Check if fields are empty
            if (si_username.getText().isEmpty() || si_password.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("All fields must be filled!");
                alert.showAndWait();
                return; // stop here, don’t go to database
            }

            // 2. Connect to database
            connect = DBConnection.getConnection();
            prepare = connect.prepareStatement(sql);

            // Correct order: username first, password second
            prepare.setString(1, si_username.getText());
            prepare.setString(2, si_password.getText());

            result = prepare.executeQuery();

            // 3. Check login result
            if (result.next()) {
                //  Get user details from DB
                int userId = result.getInt("userId");
                String userName = result.getString("userName");

                // Save into session
                UserSession.setUser(userId, userName);

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Information Message");
                alert.setHeaderText(null);
                alert.setContentText("Successfully Logged In!");
                alert.showAndWait();

                //  Load dashboard
                Parent root = FXMLLoader.load(getClass().getResource("/billingmanagementsystemfx/Dashboard.fxml"));
                Stage stage = (Stage) si_username.getScene().getWindow();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.setTitle("Dashboard");
                stage.show();

            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Message");
                alert.setHeaderText(null);
                alert.setContentText("Wrong Username or Password!");
                alert.showAndWait();
            }

        } catch (Exception e) {
            e.printStackTrace(); // If dashboard fails to load, check the error here
        } finally {
            // 4. Always close resources to prevent leaks
            try {
                if (result != null) result.close();
                if (prepare != null) prepare.close();
                if (connect != null) connect.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }


    
    
    public void signup() {
    String sqlCheck = "SELECT * FROM tbl_SignUp WHERE userName = ?";
    String sqlInsert = "INSERT INTO tbl_SignUp(userName, userPassword) VALUES(?, ?)";

            try {
                // 1. Check if fields are empty
                if (su_email.getText().isEmpty() || su_password.getText().isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText(null);
                    alert.setContentText("All fields must be filled!");
                    alert.showAndWait();
                    return;
                }

                // 2. Connect to DB
                connect = DBConnection.getConnection();

                // 3. Check if username already exists
                prepare = connect.prepareStatement(sqlCheck);
                prepare.setString(1, su_email.getText());
                result = prepare.executeQuery();

                if (result.next()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error Message");
                    alert.setHeaderText(null);
                    alert.setContentText("Username already taken!");
                    alert.showAndWait();
                    return;
                }

                // 4. Insert new account
                prepare = connect.prepareStatement(sqlInsert);
                prepare.setString(1, su_email.getText());
                prepare.setString(2, su_password.getText());
                prepare.executeUpdate();

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Information Message");
                alert.setHeaderText(null);
                alert.setContentText("Account created successfully!");
                alert.showAndWait();

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                // 5. Close resources
                try {
                    if (result != null) result.close();
                    if (prepare != null) prepare.close();
                    if (connect != null) connect.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

    public void signupSlider(){
        
        TranslateTransition slider1 = new TranslateTransition();
        slider1.setNode(sub_form);
        slider1.setToX(300);
        slider1.setDuration(Duration.seconds(.3));
        slider1.play();
        
        slider1.setOnFinished((ActionEvent event) -> {
            edit_label.setText("Already have Account?");
            
            subform_signupBtn.setVisible(false);
            subform_loginBtn.setVisible(true);
            
        });
        
    }
    
    public void loginSlider(){
        TranslateTransition slider1 = new TranslateTransition();
        slider1.setNode(sub_form);
        slider1.setToX(0);
        slider1.setDuration(Duration.seconds(.3));
        slider1.play();
        
        slider1.setOnFinished((ActionEvent event) -> {
            edit_label.setText("Create an Account");
            
            subform_signupBtn.setVisible(true);
            subform_loginBtn.setVisible(false);
            
            
        });
    
    }
      
    public void close(){
        javafx.application.Platform.exit();
    }
            
            
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
