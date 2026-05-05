package com.mycompany.farma;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

public class MainController implements Initializable {

    @FXML
    private Label labelFecha;
    @FXML
    private Label labelHora;
    @FXML
    private Label labelGanancias;   // usaremos para: total pedidos
    @FXML
    private Label labelAgotados;    // usaremos para: pedidos pendientes
    @FXML
    private Label labelVentas;      // usaremos para: top medicamento
    @FXML
    private Label lblUsuario;       // nombre del usuario logueado
    @FXML
    private Pane contentPane;

    private final Clases.CConexion objetoConexion = new Clases.CConexion();

    //  INICIALIZACIÓN
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        iniciarReloj();
        cargarEstadisticas();

        if (lblUsuario != null) {
            lblUsuario.setText("👤 " + Session.username);
        }
    }

    // Reloj en tiempo real
    private void iniciarReloj() {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd 'de'\nMMMM \nyyyy");
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("hh:mm:ss a");

        labelFecha.setText(LocalDateTime.now().format(formatoFecha));

        Timeline reloj = new Timeline(
                new KeyFrame(Duration.seconds(0), e
                        -> labelHora.setText(LocalDateTime.now().format(formatoHora))),
                new KeyFrame(Duration.seconds(1))
        );
        reloj.setCycleCount(Animation.INDEFINITE);
        reloj.play();
    }

    // Estadísticas desde la BD
    private void cargarEstadisticas() {
        cargarTotalPedidos();
        cargarPedidosPendientes();
        cargarTopMedicamento();
    }

    private void cargarTotalPedidos() {
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT COUNT(*) AS total FROM pedidos"); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                labelGanancias.setText(String.valueOf(rs.getInt("total")));
            }
        } catch (Exception e) {
            System.err.println("Error total pedidos: " + e.getMessage());
            labelGanancias.setText("—");
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    private void cargarPedidosPendientes() {
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT COUNT(*) AS pendientes FROM pedidos WHERE estado = 'pendiente'"); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                labelAgotados.setText(String.valueOf(rs.getInt("pendientes")));
            }
        } catch (Exception e) {
            System.err.println("Error pedidos pendientes: " + e.getMessage());
            labelAgotados.setText("—");
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    private void cargarTopMedicamento() {
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT m.nombre, SUM(pm.cantidad) AS total "
                + "FROM pedido_medicamentos pm "
                + "JOIN medicamentos m ON pm.medicamento_id = m.id "
                + "GROUP BY pm.medicamento_id "
                + "ORDER BY total DESC "
                + "LIMIT 1"); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                labelVentas.setText(rs.getString("nombre")
                        + "\n(" + rs.getInt("total") + " uds.)");
            } else {
                labelVentas.setText("Sin datos");
            }
        } catch (Exception e) {
            System.err.println("Error top medicamento: " + e.getMessage());
            labelVentas.setText("—");
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    //  NAVEGACIÓN
    @FXML
    private void accion(ActionEvent e) throws IOException {
        nav(e, "Main.fxml");
    }

    @FXML
    private void abrirMedicamentos(ActionEvent e) throws IOException {
        nav(e, "Medicamentos.fxml");
    }

    @FXML
    private void abrirPedidos(ActionEvent e) throws IOException {
        nav(e, "Pedidos.fxml");
    }

    @FXML
    private void abrirSucursales(ActionEvent e) throws IOException {
        nav(e, "Sucursales.fxml");
    }

    @FXML
    private void abrirUsuarios(ActionEvent e) throws IOException {
        nav(e, "Usuarios.fxml");
    }

    @FXML
    private void cerrarSesion(ActionEvent e) throws IOException {
        Session.userId = 0;
        Session.username = null;
        nav(e, "Login.fxml");
    }

    private void nav(ActionEvent e, String fxml) throws IOException {
        ((Node) e.getSource()).getScene().setRoot(
                FXMLLoader.load(getClass().getResource(fxml)));
    }
}
