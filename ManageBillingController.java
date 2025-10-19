/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package billingmanagementsystemfx;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ButtonType;


/**
 * FXML Controller class
 *
 * @author Jaijai
 */
public class ManageBillingController implements Initializable {

      @FXML
    private Button add_btn;

    @FXML
    private TableView<Billing> billing_table;

    @FXML
    private TableColumn<Billing, Integer> col_billingId;

    @FXML
    private TableColumn<Billing, String> col_branch;

    @FXML
    private TableColumn<Billing, String> col_clientName;

    @FXML
    private TableColumn<Billing, String> col_date;

    @FXML
    private TableColumn<Billing, String> col_destination;

    @FXML
    private TableColumn<Billing, String> col_origin;

    @FXML
    private TableColumn<Billing, String> col_plateNumber;

    @FXML
    private TableColumn<Billing, String> col_remarks;

    @FXML
    private TableColumn<Billing, Double> col_tripCost;

    @FXML
    private TableColumn<Billing, String> col_truckType;

    @FXML
    private ComboBox<Client> comb_clientID;

    @FXML
    private ComboBox<Truck> comb_truckID;

    @FXML
    private Button dashboard_btn;

    @FXML
    private AnchorPane dashboard_form;

    @FXML
    private DatePicker date_picker;

    @FXML
    private Button delete_btn;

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
    private Label managebilling_date;

    @FXML
    private Label nav_username;

    @FXML
    private TextField tf_Origin;
    
    @FXML
    private TextField tf_Destination;
    
    @FXML
    private TextField tf_Remarks;

    @FXML
    private TextField tf_Tripcost;

    @FXML
    private TextField tf_branch;

    @FXML
    private Button update_btn;

    
    private ObservableList<Billing> billingList = FXCollections.observableArrayList();

  
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        // set up table
        col_billingId.setCellValueFactory(new PropertyValueFactory<>("billingId"));
        col_clientName.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        col_branch.setCellValueFactory(new PropertyValueFactory<>("branch"));
        col_origin.setCellValueFactory(new PropertyValueFactory<>("origin"));
        col_destination.setCellValueFactory(new PropertyValueFactory<>("destination"));
        col_plateNumber.setCellValueFactory(new PropertyValueFactory<>("plateNumber"));
        col_truckType.setCellValueFactory(new PropertyValueFactory<>("truckType"));
        col_tripCost.setCellValueFactory(new PropertyValueFactory<>("tripCost"));
        col_remarks.setCellValueFactory(new PropertyValueFactory<>("remarks"));
        col_date.setCellValueFactory(new PropertyValueFactory<>("date"));

        loadClientsIntoComboBox();
        loadTrucksIntoComboBox();
        loadBilling();
        
        // Show today's date (MM/dd/yyyy)
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        managebilling_date.setText(today.format(formatter));

        // populate fields when row is selected
        billing_table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                tf_branch.setText(newSel.getBranch());
                tf_Origin.setText(newSel.getOrigin());
                tf_Destination.setText(newSel.getDestination());
                tf_Remarks.setText(newSel.getRemarks());
                tf_Tripcost.setText(String.valueOf(newSel.getTripCost()));
                date_picker.setValue(newSel.getLocalDate());

                //  also select Client & Truck in ComboBoxes
                comb_clientID.getItems().stream()
                    .filter(c -> c.getName().equals(newSel.getClientName()))
                    .findFirst()
                    .ifPresent(c -> comb_clientID.setValue(c));

                comb_truckID.getItems().stream()
                    .filter(t -> t.getPlateNumber().equals(newSel.getPlateNumber()))
                    .findFirst()
                    .ifPresent(t -> comb_truckID.setValue(t));
            }
        });
        
        nav_adminID.setText(String.valueOf(UserSession.getUserId()));  
        nav_username.setText(UserSession.getUserName());
        
    }    

    private void loadClientsIntoComboBox() {
        ObservableList<Client> clients = FXCollections.observableArrayList();
        String sql = "SELECT clientId, clientName, clientAddress FROM tbl_Clients";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                clients.add(new Client(
                        rs.getInt("clientId"),
                        rs.getString("clientName"),
                        rs.getString("clientAddress")
                ));
            }
            comb_clientID.setItems(clients);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void loadTrucksIntoComboBox() {
        ObservableList<Truck> trucks = FXCollections.observableArrayList();
        String sql = "SELECT * FROM tbl_Trucks";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                trucks.add(new Truck(
                        rs.getInt("truckId"),
                        rs.getString("truckPlateNumber"),
                        rs.getString("truckType")
                ));
            }
            comb_truckID.setItems(trucks);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
  
    
    

    // 🔹 Load Billing from DB
    private void loadBilling() {
     billingList.clear();

     String sql = "SELECT mb.billingId, mb.branchName, mb.origin, mb.destination, " +
                  "mb.tripCost, mb.remarks, mb.dateId, " +
                  "c.clientName, t.truckPlateNumber, t.truckType " +
                  "FROM tbl_ManageBilling mb " +
                  "JOIN tbl_Clients c ON mb.clientId = c.clientId " +
                  "JOIN tbl_Trucks t ON mb.truckId = t.truckId";

     try (Connection con = DBConnection.getConnection();
          PreparedStatement pst = con.prepareStatement(sql);
          ResultSet rs = pst.executeQuery()) {

         while (rs.next()) {
             billingList.add(new Billing(
                 rs.getInt("billingId"),
                 rs.getString("clientName"),
                 rs.getString("branchName"),
                 rs.getString("origin"),
                 rs.getString("destination"),
                 rs.getString("truckPlateNumber"),
                 rs.getString("truckType"),
                 rs.getDouble("tripCost"),
                 rs.getString("remarks"),
                 rs.getDate("dateId").toLocalDate()
             ));
         }
         billing_table.setItems(billingList);
     } catch (Exception e) {
         e.printStackTrace();
     }
 }


    @FXML
    private void addBilling(ActionEvent event) {
        String branch = tf_branch.getText().trim();
        String origin = tf_Origin.getText().trim();
        String destination = tf_Destination.getText().trim();
        String remarks = tf_Remarks.getText().trim();
        String tripCostStr = tf_Tripcost.getText().trim();
        Client selectedClient = comb_clientID.getValue();
        Truck selectedTruck = comb_truckID.getValue();

        // 🔹 Validation
        if (branch.isEmpty() || origin.isEmpty() || destination.isEmpty() ||
            tripCostStr.isEmpty() || date_picker.getValue() == null ||
            selectedClient == null || selectedTruck == null) {
            showAlert("Validation Error", "Please fill all required fields.");
            return;
        }

        double tripCost;
        try {
            tripCost = Double.parseDouble(tripCostStr);
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Trip Cost must be a valid number.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            // 🔹 Check for duplicate billing for same date, client, and truck
            String checkSql = "SELECT COUNT(*) FROM tbl_ManageBilling WHERE dateId = ? AND clientId = ? AND truckId = ?";
            try (PreparedStatement checkPst = con.prepareStatement(checkSql)) {
                checkPst.setDate(1, java.sql.Date.valueOf(date_picker.getValue()));
                checkPst.setInt(2, selectedClient.getId());
                checkPst.setInt(3, selectedTruck.getId());
                ResultSet rs = checkPst.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    showAlert("Duplicate Error", "A billing for this client, truck, and date already exists!");
                    return; // stop execution here
                }
            }

            // 🔹 Insert new billing
            String insertSql = "INSERT INTO tbl_ManageBilling " +
                               "(dateId, branchName, truckId, clientId, tripCost, Origin, Destination, Remarks) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pst = con.prepareStatement(insertSql)) {
                pst.setDate(1, java.sql.Date.valueOf(date_picker.getValue()));
                pst.setString(2, branch);
                pst.setInt(3, selectedTruck.getId());
                pst.setInt(4, selectedClient.getId());
                pst.setDouble(5, tripCost);
                pst.setString(6, origin);
                pst.setString(7, destination);
                pst.setString(8, remarks);
                pst.executeUpdate();
            }

            // 🔹 Refresh table and clear form
            loadBilling();
            clearForm();
            showAlert("Success", "Billing added successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to add billing: " + e.getMessage());
        }
    }



    @FXML
    private void updateBilling(ActionEvent event) {
        Billing selected = billing_table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a billing record to update.");
            return;
        }

        String sql = "UPDATE tbl_ManageBilling SET branchName=?, origin=?, destination=?, " +
                "tripCost=?, remarks=?, dateId=? WHERE billingId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, tf_branch.getText());
            pst.setString(2, tf_Origin.getText());
            pst.setString(3, tf_Destination.getText()); // ✅ include destination
            pst.setDouble(4, Double.parseDouble(tf_Tripcost.getText()));
            pst.setString(5, tf_Remarks.getText());
            pst.setDate(6, java.sql.Date.valueOf(date_picker.getValue()));
            pst.setInt(7, selected.getBillingId());

            pst.executeUpdate();
            loadBilling();
            clearForm();
            showAlert("Success", "Billing updated successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void deleteBilling(ActionEvent event) {
        Billing selected = billing_table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a billing record to delete.");
            return;
        }
        String sql = "DELETE FROM tbl_ManageBilling WHERE billingId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, selected.getBillingId());
            pst.executeUpdate();
            loadBilling();
            clearForm();
            showAlert("Success", "Billing deleted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearForm() {
        tf_branch.clear();
        tf_Origin.clear();
        tf_Destination.clear(); // ✅ added
        tf_Remarks.clear();
        tf_Tripcost.clear();
        date_picker.setValue(null);
        comb_clientID.getSelectionModel().clearSelection();
        comb_truckID.getSelectionModel().clearSelection();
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
