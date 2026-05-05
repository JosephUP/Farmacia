/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Clases;

import java.sql.Connection;
import java.sql.DriverManager;

import javafx.scene.control.Alert;

public class CConexion {

    Connection conectar = null;

    String usuario = "root";
    String contrasenia = "0737";
    String bd = "farmacia_pedidos";
    String ip = "localhost";
    String puerto = "3306";

    String cadena = "jdbc:mysql://" + ip + ":" + puerto + "/" + bd;

    public Connection estableConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String cadena = "jdbc:mysql://" + ip + ":" + puerto + "/" + bd
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

            conectar = DriverManager.getConnection(cadena, usuario, contrasenia);
            //showAlert("Mensaje","conectado");

            System.out.println("✅ Conexión exitosa");

        } catch (Exception e) {
            System.out.println("❌ Error de conexión:");
            e.printStackTrace();
            //showAlert("Mensaje","no conectado"+e.toString());
        }
        return conectar;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        alert.showAndWait();
    }

    public void cerrarConexion() {
        try {
            if (conectar != null && !conectar.isClosed()) {
                conectar.close();
            }
        } catch (Exception e) {
            showAlert("Mensaje", "Error al cerrar" + e.toString());
        }
    }
}
