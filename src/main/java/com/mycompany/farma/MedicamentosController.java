package com.mycompany.farma;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class MedicamentosController implements Initializable {

    
    @FXML private TableView<Medicamentos>            tablaM;
    @FXML private TableColumn<Medicamentos, Integer> colId;
    @FXML private TableColumn<Medicamentos, String>  colNombre;
    @FXML private TableColumn<Medicamentos, String>  colTipo;

    @FXML private TextField        txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField        txtGlobalSearch;

  
    private final ObservableList<Medicamentos> datos = FXCollections.observableArrayList();
    private final Clases.CConexion objetoConexion     = new Clases.CConexion();

    private static final ObservableList<String> TIPOS = FXCollections.observableArrayList(
        "analgésico", "analéptico", "anestésico",
        "antiácido",  "antidepresivo", "antibiótico"
    );

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        cmbTipo.setItems(TIPOS);
        cargarTabla();
        configurarBusqueda();
    }


    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        tablaM.setItems(datos);

        tablaM.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, sel) -> {
                if (sel != null) {
                    txtNombre.setText(sel.getNombre());
                    txtNombre.setStyle("");
                    cmbTipo.setValue(sel.getTipo());
                    cmbTipo.setStyle("");
                }
            }
        );
    }

    private void configurarBusqueda() {
        txtGlobalSearch.textProperty().addListener((obs, old, val) -> {
            if (val == null || val.isBlank()) cargarTabla();
            else buscarEnTabla(val.trim());
        });
    }

    private void cargarTabla() {
        datos.clear();
        String sql = "SELECT id, nombre, tipo FROM medicamentos ORDER BY id";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datos.add(new Medicamentos(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("tipo")
                ));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    private void buscarEnTabla(String filtro) {
        datos.clear();
        String sql = "SELECT id, nombre, tipo FROM medicamentos " +
                     "WHERE nombre LIKE ? OR tipo LIKE ? ORDER BY id";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            String like = "%" + filtro + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datos.add(new Medicamentos(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("tipo")
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Error al buscar: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

   
    private boolean existeMedicamento(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM medicamentos " +
                     "WHERE LOWER(nombre) = LOWER(?) AND id != ?";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.err.println("Error al verificar duplicado: " + e.getMessage());
            return false;
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

   
    @FXML
    private void agregarMedicamento(ActionEvent event) {
        if (!validar()) return;

        if (existeMedicamento(txtNombre.getText().trim(), -1)) {
            txtNombre.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return;
        }

        String sql = "INSERT INTO medicamentos (nombre, tipo) VALUES (?, ?)";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, cmbTipo.getValue());
            ps.executeUpdate();
            cargarTabla();
            limpiar();
        } catch (Exception e) {
            System.err.println("Error al agregar: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    @FXML
    private void editarMedicamento(ActionEvent event) {
        Medicamentos sel = tablaM.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (!validar()) return;

        if (existeMedicamento(txtNombre.getText().trim(), sel.getId())) {
            txtNombre.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return;
        }

        String sql = "UPDATE medicamentos SET nombre = ?, tipo = ? WHERE id = ?";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, cmbTipo.getValue());
            ps.setInt(3, sel.getId());
            ps.executeUpdate();
            cargarTabla();
            limpiar();
        } catch (Exception e) {
            System.err.println("Error al actualizar: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    @FXML
    private void eliminarMedicamento(ActionEvent event) {
        Medicamentos sel = tablaM.getSelectionModel().getSelectedItem();
        if (sel == null) return;

  
        Optional<ButtonType> res = new Alert(
            Alert.AlertType.CONFIRMATION,
            "¿Eliminar «" + sel.getNombre() + "»?",
            ButtonType.YES, ButtonType.NO
        ).showAndWait();

        if (res.isPresent() && res.get() == ButtonType.YES) {
            String sql = "DELETE FROM medicamentos WHERE id = ?";
            Connection cn = objetoConexion.estableConexion();
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
                cargarTabla();
                limpiar();
            } catch (Exception e) {
                System.err.println("Error al eliminar: " + e.getMessage());
            } finally {
                objetoConexion.cerrarConexion();
            }
        }
    }

   
    @FXML
    private void limpiarFormulario(ActionEvent event) { limpiar(); }

    private void limpiar() {
        txtNombre.clear();
        txtNombre.setStyle("");
        cmbTipo.setValue(null);
        cmbTipo.setStyle("");
        tablaM.getSelectionModel().clearSelection();
    }

    private boolean validar() {
        boolean ok = true;
        if (txtNombre.getText().isBlank()) {
            txtNombre.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            ok = false;
        } else {
            txtNombre.setStyle("");
        }
        if (cmbTipo.getValue() == null) {
            cmbTipo.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            ok = false;
        } else {
            cmbTipo.setStyle("");
        }
        return ok;
    }

    
    @FXML
    private void accion(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Main.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
    @FXML
    private void abrirMedicamentos(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Medicamentos.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
    @FXML
    private void abrirPedidos(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Pedidos.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
    @FXML
    private void abrirSucursales(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Sucursales.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
    @FXML
    private void abrirUsuarios(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Usuarios.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
    @FXML
    private void cerrarSesion(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        ((Node) event.getSource()).getScene().setRoot(root);
    }
}