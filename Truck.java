/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package billingmanagementsystemfx;

    public class Truck {
        private int id;
        private String plateNumber;
        private String type;

        public Truck(int id, String plateNumber, String type) {
            this.id = id;
            this.plateNumber = plateNumber;
            this.type = type;
        }

        // Getters & setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getPlateNumber() { return plateNumber; }
        public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        @Override
        public String toString() {
            return plateNumber + " (" + type + ")"; // 👈 shows "ABC123 (10 Wheeler)" in ComboBox
        }
    }
