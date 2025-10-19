/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package billingmanagementsystemfx;


import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextArea;
import javafx.scene.text.Text;



public class ManageClientController implements Initializable {

    @FXML
    private Button add_btn;

    @FXML
    private Button dashboard_btn;

    @FXML
    private AnchorPane dashboard_form;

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
    private Label manageclient_date;

    
    @FXML
    private Label manageclient_totalClients;
    
    @FXML
    private TableView<Client> manageclient_table;
    
    @FXML
    private TableColumn<Client, String> mc_clientAddress;

    @FXML
    private TableColumn<Client, Integer> mc_clientId;

    @FXML
    private TableColumn<Client, String> mc_clientName;

    @FXML
    private Label nav_adminID;

    @FXML
    private Label nav_username;

    @FXML
    private Button update_btn;
    
    @FXML
    private TextField tf_clientName;

    @FXML
    private TextField tf_clientAddress;

    

    
   private ObservableList<Client> clientList = FXCollections.observableArrayList();

    
   private int selectedClientId = -1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Setup table columns
        mc_clientId.setCellValueFactory(new PropertyValueFactory<>("id"));
        mc_clientName.setCellValueFactory(new PropertyValueFactory<>("name"));
        mc_clientAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        // Wrap text for Name column
        mc_clientName.setCellFactory(tc -> {
            TableCell<Client, String> cell = new TableCell<>();
            Text text = new Text();
            text.wrappingWidthProperty().bind(mc_clientName.widthProperty().subtract(10));
            text.textProperty().bind(cell.itemProperty());
            cell.setGraphic(text);
            cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
            return cell;
        });

        // Wrap text for Address column
        mc_clientAddress.setCellFactory(tc -> {
            TableCell<Client, String> cell = new TableCell<>();
            Text text = new Text();
            text.wrappingWidthProperty().bind(mc_clientAddress.widthProperty().subtract(10));
            text.textProperty().bind(cell.itemProperty());
            cell.setGraphic(text);
            cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
            return cell;
        });

        // Allow row height to expand
        manageclient_table.setFixedCellSize(-1);

        // Load clients on start
        loadClientsFromDatabase();
        loadClientCount();

        // Show today's date (MM/dd/yyyy)
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        manageclient_date.setText(today.format(formatter));

        // Row click event
        manageclient_table.setOnMouseClicked(e -> {
            Client selected = manageclient_table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectedClientId = selected.getId();
                tf_clientName.setText(selected.getName());
                tf_clientAddress.setText(selected.getAddress());
            }
        });
        
        nav_adminID.setText(String.valueOf(UserSession.getUserId()));  
        nav_username.setText(UserSession.getUserName());

    }
    
    
    private void loadClientsFromDatabase() {
        clientList.clear();
        String sql = "SELECT * FROM tbl_Clients";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                clientList.add(new Client(
                        rs.getInt("clientId"),
                        rs.getString("clientName"),
                        rs.getString("clientAddress")
                ));
            }

            manageclient_table.setItems(clientList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Count total clients */
    private void loadClientCount() {
        String sql = "SELECT COUNT(*) AS total FROM tbl_Clients";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                manageclient_totalClients.setText(String.valueOf(rs.getInt("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Add new client */
    @FXML
    private void addClient(ActionEvent event) {
        String name = tf_clientName.getText();
        String address = tf_clientAddress.getText();

        if (name.isEmpty() || address.isEmpty()) {
            showAlert("Validation Error", "Please enter client name and address.");
            return;
        }

        // Check duplicate name
        String checkSql = "SELECT COUNT(*) FROM tbl_Clients WHERE clientName = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement check = con.prepareStatement(checkSql)) {

            check.setString(1, name);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                showAlert("Duplicate Error", "Client is already exists!");
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String sql = "INSERT INTO tbl_Clients (clientName, clientAddress) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, address);
            pst.executeUpdate();

            loadClientsFromDatabase();
            loadClientCount();
            clearForm();
            showAlert("Success", "Client added successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Update client */
    @FXML
    private void updateClient(ActionEvent event) {
        if (selectedClientId == -1) {
            showAlert("Error", "Please select a client to update.");
            return;
        }

        String name = tf_clientName.getText();
        String address = tf_clientAddress.getText();

        if (name.isEmpty() || address.isEmpty()) {
            showAlert("Validation Error", "Please enter client name and address.");
            return;
        }

        String sql = "UPDATE tbl_Clients SET clientName = ?, clientAddress = ? WHERE clientId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.setString(2, address);
            pst.setInt(3, selectedClientId);
            pst.executeUpdate();

            loadClientsFromDatabase();
            clearForm();
            showAlert("Success", "Client updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Delete client */
    @FXML
    private void deleteClient(ActionEvent event) {
        if (selectedClientId == -1) {
            showAlert("Error", "Please select a client to delete.");
            return;
        }

        String sql = "DELETE FROM tbl_Clients WHERE clientId = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, selectedClientId);
            pst.executeUpdate();

            loadClientsFromDatabase();
            loadClientCount();
            clearForm();
            showAlert("Success", "Client deleted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Clear form */
    private void clearForm() {
        tf_clientName.clear();
        tf_clientAddress.clear();
        selectedClientId = -1;
    }

    /** Show alert */
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    /** Navigation switching */
 
    
    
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
