/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.farma;

import java.io.IOException;
import java.lang.ModuleLayer.Controller;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author valen
 */
public class RecuperarController implements Initializable {

    @FXML
    private TextField txtDato;

    private final Clases.CConexion conexion = new Clases.CConexion();

    @FXML
    public void volverLogin(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
    }

    @FXML
    private void verificarUsuario() throws IOException {

        String dato = txtDato.getText().trim();

        if (dato.isEmpty()) {
            return;
        }

        String sql = "SELECT * FROM usuarios WHERE correo = ?";

        try (Connection con = conexion.estableConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dato);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/farma/CambiarContra.fxml"));
                Parent root = loader.load();

                CambiarContraController controller = loader.getController();

                controller.cargarUsuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("correo"),
                        rs.getString("usuario"),
                        rs.getString("sucursales")
                );

                Stage stage = (Stage) txtDato.getScene().getWindow();
                stage.setScene(new Scene(root));

            } else {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR
                );
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Credenciales incorrectas");
                alert.showAndWait();
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }
}
