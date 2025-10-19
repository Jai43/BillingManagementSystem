/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package billingmanagementsystemfx;

    public class UserSession {

        private static int userId;
        private static String userName;

        // prevent instantiation
        private UserSession() {}

        public static void setUser(int id, String name) {
            userId = id;
            userName = name;
        }

        public static int getUserId() {
            return userId;
        }

        public static String getUserName() {
            return userName;
        }

        public static void clearSession() {
            userId = 0;
            userName = null;
        }
    }
