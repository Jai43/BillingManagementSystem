/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package billingmanagementsystemfx;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.net.URL;

public class SceneSwitcher {

    /**
     * Switch scene based on FXML file name and clicked button
     * @param fxmlFile the name of the FXML file (e.g., "Dashboard.fxml")
     * @param title the window title
     * @param button the button that triggered the scene switch
     */
    public static void switchScene(String fxmlFile, String title, Button button) {
        try {
            // Use absolute path from the root of src (adjust if your FXML is in a subfolder)
            URL fxmlPath = SceneSwitcher.class.getResource("/billingmanagementsystemfx/" + fxmlFile);

            if (fxmlPath == null) {
                System.err.println("FXML file not found: " + fxmlFile);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlPath);
            Parent root = loader.load();


            Stage stage = (Stage) button.getScene().getWindow();
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle(title);
            stage.setMaximized(true);
            stage.show();

        } catch (Exception e) {
            System.err.println(" Failed to load FXML: " + fxmlFile);
            e.printStackTrace();
        }
    }
}

