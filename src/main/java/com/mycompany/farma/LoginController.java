/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.farma;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class LoginController implements Initializable {

    @FXML
    private TextField textUser;
    @FXML
    private PasswordField textPass;
    @FXML
    private Button btnSign;
    @FXML
    private Label lblMensaje;

    private final Clases.CConexion objetoConexion = new Clases.CConexion();

    @FXML
    public void abrirRecovery(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Recuperar.fxml"));
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
    }

    @FXML
    private void eventKey(KeyEvent event) {
        if (event.getCharacter() != null && event.getCharacter().equals(" ")) {
            event.consume();
        }
    }

    @FXML
    private void eventAction(ActionEvent event) {

        lblMensaje.setText("");

        if (textUser.getText().isEmpty() || textPass.getText().isEmpty()) {
            lblMensaje.setStyle("-fx-text-fill: red;");
            lblMensaje.setText("Debes llenar todos los campos.");
            return;
        }

        validarLogin();
    }

    private void validarLogin() {
        String user = textUser.getText();
        String pass = textPass.getText();

        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND contra = ?";

        Connection con = objetoConexion.estableConexion();
        System.out.println(con);

        // ✅ VALIDACIÓN AQUÍ
        if (con == null) {
            lblMensaje.setStyle("-fx-text-fill: red;");
            lblMensaje.setText("Error de conexión.");
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user);
            String hash = Integer.toHexString(pass.hashCode());
            ps.setString(2, hash);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                // ✅ GUARDAR SESIÓN
                Session.userId = rs.getInt("id");
                Session.username = rs.getString("usuario");

                abrirVentanaPrincipal();

                Stage stage = (Stage) btnSign.getScene().getWindow();
                stage.close();

            } else {
                textPass.getStyleClass().add("input-error");
                lblMensaje.setStyle("-fx-text-fill: red;");
                lblMensaje.setText("Usuario o contraseña incorrectos.");
            }

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Hubo un problema: " + e.getMessage());
        }
    }

    private void abrirVentanaPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/farma/Main.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Ventana Principal");
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana principal: " + e.getMessage());
        }
    }

    @FXML
    /*private void abrirRegistro(ActionEvent event) throws IOException {
        cambiarVista(event, "Registro.fxml");
    }*/

    private void cambiarVista(ActionEvent event, String vista) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(vista));
        Scene scene = ((Node) event.getSource()).getScene();
        scene.setRoot(root);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try (Connection con = objetoConexion.estableConexion()) {
            System.out.println(con != null ? " Conexión establecida" : " No se pudo conectar");
        } catch (Exception e) {
            System.out.println(" Error en la conexión: " + e.getMessage());
        }
    }

}
