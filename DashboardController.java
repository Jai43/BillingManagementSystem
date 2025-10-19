/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package billingmanagementsystemfx;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;

public class DashboardController implements Initializable {

    // === Clients Table ===
    @FXML private TableView<Client> dash_clienttable;
    
    @FXML private TableColumn<Client, Integer> col_clientId;
    @FXML private TableColumn<Client, String> col_clientName;
    @FXML private TableColumn<Client, String> col_clientAddress;

    // === Trucks Table ===
    @FXML private TableView<Truck> dash_trucktable;
    
    @FXML private TableColumn<Truck, Integer> col_truckId;
    @FXML private TableColumn<Truck, String> col_truckPlateNumber;
    @FXML private TableColumn<Truck, String> col_truckType;


    @FXML private Button dashboard_btn;
    
    @FXML private Button generateBilling_btn;
    
    @FXML private Button logOut_btn;
    
    @FXML private Button manageBilling_btn;
    
    @FXML private Button manageClient_btn;
    
    @FXML private Button manageTrucks_btn;

    @FXML private Label dashboard_date;
    
    @FXML private Label dashboard_totalClient;
    
    @FXML private Label dashboard_totalTrucks;
    
    @FXML private Label nav_adminID;
    
    @FXML private Label nav_username;
            
    @FXML private AnchorPane dashboard_form;
    
    @FXML private PieChart pieChart;

    
    private ObservableList<Client> clientList = FXCollections.observableArrayList();
    private ObservableList<Truck> truckList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        col_clientId.setCellValueFactory(new PropertyValueFactory<>("id"));
        col_clientName.setCellValueFactory(new PropertyValueFactory<>("name"));
        col_clientAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        
        col_truckId.setCellValueFactory(new PropertyValueFactory<>("id"));
        col_truckPlateNumber.setCellValueFactory(new PropertyValueFactory<>("plateNumber"));
        col_truckType.setCellValueFactory(new PropertyValueFactory<>("type"));
        
        
        // Wrap text for Name column
            col_clientName.setCellFactory(tc -> {
                TableCell<Client, String> cell = new TableCell<>();
                Text text = new Text();
                text.wrappingWidthProperty().bind(col_clientName.widthProperty().subtract(10));
                text.textProperty().bind(cell.itemProperty());
                cell.setGraphic(text);
                cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
                return cell;
            });

            // Wrap text for Address column
            col_clientAddress.setCellFactory(tc -> {
                TableCell<Client, String> cell = new TableCell<>();
                Text text = new Text();
                text.wrappingWidthProperty().bind(col_clientAddress.widthProperty().subtract(10));
                text.textProperty().bind(cell.itemProperty());
                cell.setGraphic(text);
                cell.setPrefHeight(Control.USE_COMPUTED_SIZE);
                return cell;
            });

            // Allow row height to expand
            dash_clienttable.setFixedCellSize(-1);

        // Load data into TableView
        loadClients();
        loadTrucks();
        loadClientCount();
        loadTruckCount();
        loadClientUsagePieChart();
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        dashboard_date.setText(today.format(formatter));
        
        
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
            dash_trucktable.setItems(truckList);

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
                dashboard_totalTrucks.setText(String.valueOf(count));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
        
    private void loadClients() {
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

            dash_clienttable.setItems(clientList);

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
                dashboard_totalClient.setText(String.valueOf(rs.getInt("total")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadClientUsagePieChart() {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();

        String sql = "SELECT c.clientName, COUNT(mb.billingId) AS total " +
                     "FROM tbl_ManageBilling mb " +
                     "JOIN tbl_Clients c ON mb.clientId = c.clientId " +
                     "GROUP BY c.clientName";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            int grandTotal = 0;
            List<String> clientNames = new ArrayList<>();
            List<Integer> totals = new ArrayList<>();

            // First pass: collect totals
            while (rs.next()) {
                String clientName = rs.getString("clientName");
                int total = rs.getInt("total");
                clientNames.add(clientName);
                totals.add(total);
                grandTotal += total;
            }

            // Second pass: compute percentages
            for (int i = 0; i < clientNames.size(); i++) {
                String clientName = clientNames.get(i);
                int total = totals.get(i);
                double percentage = (grandTotal > 0) ? ((double) total / grandTotal) * 100 : 0;

                // Label will look like: "Client A (45%)"
                String label = String.format("%s (%.1f%%)", clientName, percentage);
                pieData.add(new PieChart.Data(label, total));
            }

            pieChart.setData(pieData);
            pieChart.setTitle("Client's Service Monitoring");

        } catch (SQLException e) {
            e.printStackTrace();
        }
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
    

    // === Scene Switching ===
    @FXML
    private void switchForm(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        String btnId = clickedButton.getId();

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
