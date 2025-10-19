/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package billingmanagementsystemfx;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;

/**
 * FXML Controller class
 *
 * @author Jaijai
 */
public class GenerateBillingController implements Initializable {
    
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
    private ComboBox<Client> comb_client;

    @FXML
    private Button dashboard_btn;

    @FXML
    private AnchorPane dashboard_form;

    @FXML
    private Button findDetails_btn;

    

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
    private Label nav_username;

    @FXML
    private Button print_btn;

    @FXML
    private DatePicker to_date;
    
    @FXML
    private DatePicker from_date;

    @FXML
    private Label generatebilling_date;

    
  
    
    private ObservableList<Billing> billingList = FXCollections.observableArrayList();
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Set up table columns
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

        // Load data
        loadClientsIntoComboBox();  // fill client ComboBox
        loadBilling(null, null, null); 
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        generatebilling_date.setText(today.format(formatter));
        
        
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
            comb_client.setItems(clients);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
   private void loadBilling(Client clientFilter, java.time.LocalDate fromDate, java.time.LocalDate toDate) {
        billingList.clear();

        StringBuilder sql = new StringBuilder(
            "SELECT mb.billingId, mb.branchName, mb.origin, mb.destination, " +
            "mb.tripCost, mb.remarks, mb.dateId, " +
            "c.clientName, t.truckPlateNumber, t.truckType " +
            "FROM tbl_ManageBilling mb " +
            "JOIN tbl_Clients c ON mb.clientId = c.clientId " +
            "JOIN tbl_Trucks t ON mb.truckId = t.truckId WHERE 1=1"
        );

        // Dynamically add filters
        if (clientFilter != null) {
            sql.append(" AND mb.clientId = ?");
        }
        if (fromDate != null && toDate != null) {
            sql.append(" AND mb.dateId BETWEEN ? AND ?");
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql.toString())) {

            int index = 1;
            if (clientFilter != null) {
                pst.setInt(index++, clientFilter.getId());
            }
            if (fromDate != null && toDate != null) {
                pst.setDate(index++, java.sql.Date.valueOf(fromDate));
                pst.setDate(index++, java.sql.Date.valueOf(toDate));
            }

            ResultSet rs = pst.executeQuery();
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
            showAlert("Failed to load billing details.");
        }
    }


    
    @FXML
    private void findDetails(ActionEvent event) {
        Client selectedClient = comb_client.getValue();
        java.time.LocalDate fromDate = from_date.getValue();
        java.time.LocalDate toDate = to_date.getValue();

        // Validate dates if one is set
        if ((fromDate != null && toDate == null) || (fromDate == null && toDate != null)) {
            showAlert("Please select both From and To dates!");
            return;
        }

        // Optional: Validate that fromDate <= toDate
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            showAlert("From date cannot be after To date!");
            return;
        }

        loadBilling(selectedClient, fromDate, toDate); // filtered or full table
    }

    
   @FXML
    private void printBilling(ActionEvent event) {
        if (billingList.isEmpty()) {
            showAlert("No data available to print.");
            return;
        }

        java.time.LocalDate fromDate = from_date.getValue();
        java.time.LocalDate toDate = to_date.getValue();
        Client selectedClient = comb_client.getValue();

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Billing PDF");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("PDF Files", "*.pdf")
        );

        String defaultName = "BillingSummary.pdf";
        if (selectedClient != null) {
            defaultName = selectedClient.getName().replaceAll("\\s+", "_") + "_BillingSummary.pdf";
        }
        fileChooser.setInitialFileName(defaultName);

        File file = fileChooser.showSaveDialog(((Node) event.getSource()).getScene().getWindow());
        if (file == null) return;

        try (com.lowagie.text.Document document =
                     new com.lowagie.text.Document(com.lowagie.text.PageSize.A4.rotate(), 36, 36, 54, 36)) {
            com.lowagie.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // ==== FONTS ====
            com.lowagie.text.Font titleFont = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 18, com.lowagie.text.Font.BOLD);
            com.lowagie.text.Font subFont = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 12);
            com.lowagie.text.Font boldFont = new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 12, com.lowagie.text.Font.BOLD);

            // ==== HEADER ====
            com.lowagie.text.Paragraph header = new com.lowagie.text.Paragraph("SUMMARY OF BILLING", titleFont);
            header.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            document.add(header);

            if (selectedClient != null) {
                com.lowagie.text.Paragraph clientName = new com.lowagie.text.Paragraph("For " + selectedClient.getName(), subFont);
                clientName.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                document.add(clientName);
            }

            if (fromDate != null && toDate != null) {
                java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy");
                String period = "from " + fromDate.format(fmt) + " to " + toDate.format(fmt);

                com.lowagie.text.Paragraph dateRange = new com.lowagie.text.Paragraph(period, subFont);
                dateRange.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                document.add(dateRange);
            }

            document.add(new com.lowagie.text.Paragraph(" ")); // spacing

            // ==== TABLE ====
            com.lowagie.text.pdf.PdfPTable table = new com.lowagie.text.pdf.PdfPTable(
                    new float[]{1.2f, 1.5f, 1.5f, 2f, 2f, 1.8f, 1.8f, 1.5f, 2f}
            );
            table.setWidthPercentage(100);

            // Styled header cells
            String[] headers = {"Billing ID", "Date", "Branch", "Origin", "Destination", "Plate No.", "Truck Type", "Trip Cost", "Remarks"};
            for (String col : headers) {
                com.lowagie.text.pdf.PdfPCell cell = new com.lowagie.text.pdf.PdfPCell(new com.lowagie.text.Phrase(col, boldFont));
                cell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                cell.setBackgroundColor(new java.awt.Color(220, 220, 220)); // light gray
                cell.setPadding(5);
                table.addCell(cell);
            }

            double totalCost = 0;

            // Rows
            for (Billing b : billingList) {
                table.addCell(new com.lowagie.text.Phrase(String.valueOf(b.getBillingId()), subFont));
                table.addCell(new com.lowagie.text.Phrase(b.getDate().toString(), subFont));
                table.addCell(new com.lowagie.text.Phrase(b.getBranch(), subFont));
                table.addCell(new com.lowagie.text.Phrase(b.getOrigin(), subFont));
                table.addCell(new com.lowagie.text.Phrase(b.getDestination(), subFont));
                table.addCell(new com.lowagie.text.Phrase(b.getPlateNumber(), subFont));
                table.addCell(new com.lowagie.text.Phrase(b.getTruckType(), subFont));

                com.lowagie.text.pdf.PdfPCell costCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Phrase("₱ " + String.format("%,.2f", b.getTripCost()), subFont)
                );
                costCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_RIGHT);
                table.addCell(costCell);

                table.addCell(new com.lowagie.text.Phrase(b.getRemarks(), subFont));

                totalCost += b.getTripCost();
            }

            document.add(table);
            document.add(new com.lowagie.text.Paragraph(" "));

            // ==== TOTAL SECTION ====
            com.lowagie.text.Paragraph total = new com.lowagie.text.Paragraph(
                    "TOTAL TRIP COST: ₱ " + String.format("%,.2f", totalCost), boldFont);
            total.setAlignment(com.lowagie.text.Element.ALIGN_RIGHT);
            document.add(total);

            // Footer line
            document.add(new com.lowagie.text.Paragraph("\nGenerated on: " +
                    java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy")),
                    subFont));

            document.close();
            showAlert("PDF saved successfully:\n" + file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to save PDF.");
        }
    }




    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Infromation");
        alert.setHeaderText(null);
        alert.setContentText(message);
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
