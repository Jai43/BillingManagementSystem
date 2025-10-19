/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package billingmanagementsystemfx;

/**
 *
 * @author Jaijai
 */
import java.time.LocalDate;


    public class Billing {
        private int billingId;
        private String clientName, branch, origin, destination, plateNumber, truckType, remarks;
        private double tripCost;
        private LocalDate date;

            public Billing(int billingId, String clientName, String branch, String origin, String destination,
                           String plateNumber, String truckType, double tripCost, String remarks, LocalDate date) {
                this.billingId = billingId;
                this.clientName = clientName;
                this.branch = branch;
                this.origin = origin;
                this.destination = destination;
                this.plateNumber = plateNumber;
                this.truckType = truckType;
                this.tripCost = tripCost;
                this.remarks = remarks;
                this.date = date;
            }

            // ✅ Getters
            public int getBillingId() { return billingId; }
            public String getClientName() { return clientName; }
            public String getBranch() { return branch; }
            public String getOrigin() { return origin; }
            public String getDestination() { return destination; }
            public String getPlateNumber() { return plateNumber; }
            public String getTruckType() { return truckType; }
            public double getTripCost() { return tripCost; }
            public String getRemarks() { return remarks; }
            public String getDate() { return date.format(java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy")); }
            public LocalDate getLocalDate() { return date; }
    }