/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.farma;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author valen
 */
public class CambiarContraController implements Initializable {

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtUsuario;
    @FXML
    private TextField txtSucursal;
    @FXML
    private PasswordField txtNuevaPass;
    @FXML
    private Label lblMensaje;
    @FXML
    private PasswordField txtConfirmPass;

    private int id;

    private final Clases.CConexion conexion = new Clases.CConexion();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtNombre.setEditable(false);
        txtCorreo.setEditable(false);
        txtUsuario.setEditable(false);
        txtSucursal.setEditable(false);
    }

    public void cargarUsuario(int id, String nombre, String correo, String usuario, String sucursales) {
        this.id = id;
        txtNombre.setText(nombre);
        txtCorreo.setText(correo);
        txtUsuario.setText(usuario);
        txtSucursal.setText(sucursales);
    }

    @FXML
    private void guardar() throws IOException {

        lblMensaje.setStyle("-fx-text-fill: red;");
        lblMensaje.setText("");

        String nuevaPass = txtNuevaPass.getText();

        // ❌ VALIDACIONES (SI FALLAN, SALE DEL MÉTODO)
        if (nuevaPass.isEmpty()) {
            lblMensaje.setText("Debes ingresar una contraseña.");
            return;
        }

        if (nuevaPass.length() < 6) {
            lblMensaje.setText("La contraseña debe tener mínimo 6 caracteres.");
            return;
        }

        if (!nuevaPass.equals(txtConfirmPass.getText())) {
            lblMensaje.setText("Las contraseñas no coinciden.");
            return;
        }

        Connection con = conexion.estableConexion();

        if (con == null) {
            lblMensaje.setText("Error de conexión.");
            return;
        }

        String sql = "UPDATE usuarios SET contra = ? WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            String hash = Integer.toHexString(nuevaPass.hashCode());
            ps.setString(1, hash);
            ps.setInt(2, id);

            int filas = ps.executeUpdate();

            // ✅ SOLO AQUÍ CAMBIAS DE PANTALLA
            if (filas > 0) {
                lblMensaje.setStyle("-fx-text-fill: green;");
                lblMensaje.setText("Contraseña actualizada correctamente");

                Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
                Stage stage = (Stage) txtNombre.getScene().getWindow();
                stage.setScene(new Scene(root));
            } else {
                lblMensaje.setText("No se pudo actualizar.");
            }

        } catch (Exception e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    public void volverLogin(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
    }
}
