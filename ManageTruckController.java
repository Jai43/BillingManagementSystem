/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package billingmanagementsystemfx;


import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * FXML Controller class
 *
 * @author Jaijai
 */
public class ManageTruckController implements Initializable {

    @FXML
    private Label dashboard_TP;

    @FXML
    private Button dashboard_btn;

    @FXML
    private AnchorPane dashboard_form;

    @FXML
    private Button generateBilling_btn;

    @FXML
    private Button logOut_btn;

    @FXML
    private Button manageBilling_btn;

    @FXML
    private Button manageClient_btn;

    @FXML
    private Button manageTrucks_btn;

    @FXML
    private Label nav_adminID;
    
   @FXML
    private Label managetruck_date;

    @FXML
    private Label nav_username;
    
    @FXML
    private ComboBox<String> comb_truckType;
    
    @FXML
    private TextField textfielld_plateNumber;

    @FXML
    private TableColumn<Truck, Integer> col_id;

    @FXML
    private TableColumn<Truck, String> col_plateNumber;

    @FXML
    private TableColumn<Truck, String> col_trucktype;
    
    @FXML
     private TableView<Truck> table_trucks; 
   
    @FXML
    private Button addTruck_btn;
    
    @FXML
    private Button updateTruck_btn;
    
    @FXML
    private Button deleteTruck_btn;
    
    private ObservableList<Truck> truckList = FXCollections.observableArrayList();
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        comb_truckType.setItems(FXCollections.observableArrayList("6 Wheeler", "10 Wheeler", "12 Wheeler"));
        
        col_id.setCellValueFactory(new PropertyValueFactory<>("id"));
        col_plateNumber.setCellValueFactory(new PropertyValueFactory<>("plateNumber"));
        col_trucktype.setCellValueFactory(new PropertyValueFactory<>("type"));

        loadTrucks();
        loadTruckCount();
        
        
        // Show today's date (MM/dd/yyyy)
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        managetruck_date.setText(today.format(formatter));

        
       
        table_trucks.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
        if (newSelection != null) {
            textfielld_plateNumber.setText(newSelection.getPlateNumber());
            comb_truckType.setValue(newSelection.getType());
        }
    });
        
       nav_adminID.setText(String.valueOf(UserSession.getUserId()));  
       nav_username.setText(UserSession.getUserName());  
    }    

    private void loadTrucks() {
        truckList.clear();
        String sql = "SELECT * FROM tbl_Trucks";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                truckList.add(new Truck(
                        rs.getInt("truckId"),
                        rs.getString("truckPlateNumber"),
                        rs.getString("truckType")
                ));
            }
            table_trucks.setItems(truckList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
        private void loadTruckCount() {
        String sql = "SELECT COUNT(*) AS total FROM tbl_trucks"; // your table name

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                int count = rs.getInt("total");
                dashboard_TP.setText(String.valueOf(count));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ADD truck
   @FXML
    private void addTruck(ActionEvent event) {
        String plate = textfielld_plateNumber.getText().trim();
        String type = comb_truckType.getValue();

        if (plate.isEmpty() || type == null) {
            showAlert("Validation Error", "Please enter Plate Number and select Truck Type.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            // 🔹 Check if Plate Number already exists
            String checkSql = "SELECT COUNT(*) FROM tbl_Trucks WHERE truckPlateNumber = ?";
            try (PreparedStatement checkPst = con.prepareStatement(checkSql)) {
                checkPst.setString(1, plate);
                ResultSet rs = checkPst.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    showAlert("Duplicate Error", "Truck Plate Number already exists!");
                    return; // stop execution here
                }
            }

            // 🔹 If not duplicate → Insert new truck
            String sql = "INSERT INTO tbl_Trucks (truckPlateNumber, truckType) VALUES (?, ?)";
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, plate);
                pst.setString(2, type);
                pst.executeUpdate();
            }

            // 🔹 Refresh UI
            loadTrucks();
            loadTruckCount();
            clearForm();
            showAlert("Success", "Truck added successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Error adding truck: " + e.getMessage());
        }
    }

    
    // UPDATE truck
    @FXML
    private void updateTruck(ActionEvent event) {
        Truck selected = table_trucks.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a truck to update.");
            return;
        }

        String sql = "UPDATE tbl_Trucks SET truckPlateNumber=?, truckType=? WHERE truckId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, textfielld_plateNumber.getText());
            pst.setString(2, comb_truckType.getValue());
            pst.setInt(3, selected.getId());

            pst.executeUpdate();
            loadTrucks();
            loadTruckCount();
            clearForm();
            showAlert("Success", "Truck updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE truck
    @FXML
    private void deleteTruck(ActionEvent event) {
        Truck selected = table_trucks.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a truck to delete.");
            return;
        }

        String sql = "DELETE FROM tbl_Trucks WHERE truckId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, selected.getId());
            pst.executeUpdate();

            loadTrucks();
            loadTruckCount();
            clearForm();
            showAlert("Success", "Truck deleted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearForm() {
        textfielld_plateNumber.clear();
        comb_truckType.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    
    @FXML
    private void logOut(ActionEvent event) {
        // Create a confirmation alert
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to log out?");

        // Show the alert and wait for a response
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // User confirmed logout
                Button clickedButton = (Button) event.getSource();

                // Switch to login scene
                SceneSwitcher.switchScene("FXMLDocument.fxml", "Login", clickedButton);
            }
            // else do nothing (user cancelled)
        });
    }
    
    @FXML
    private void switchForm(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        String btnId = clickedButton.getId(); // gets fx:id from FXML

        switch (btnId) {
            case "dashboard_btn":
                SceneSwitcher.switchScene("Dashboard.fxml", "Dashboard", clickedButton);
                break;
            case "manageClient_btn":
                SceneSwitcher.switchScene("ManageClient.fxml", "Manage Client", clickedButton);
                break;
            case "manageTrucks_btn":
                SceneSwitcher.switchScene("ManageTruck.fxml", "Manage Truck", clickedButton);
                break;
            case "manageBilling_btn":
                SceneSwitcher.switchScene("ManageBilling.fxml", "Manage Billing", clickedButton);
                break;
            case "generateBilling_btn":
                SceneSwitcher.switchScene("GenerateBilling.fxml", "Generate Billing", clickedButton);
                break;
            default:
                System.out.println("Unknown button: " + btnId);
        }
    }


}
