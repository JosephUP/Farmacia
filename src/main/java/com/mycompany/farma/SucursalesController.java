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

public class SucursalesController implements Initializable {

   
    @FXML private TableView<Sucursales>            tablaSuc;
    @FXML private TableColumn<Sucursales, Integer> colSucId;
    @FXML private TableColumn<Sucursales, String>  colSucNombre;
    @FXML private TableColumn<Sucursales, String>  colSucDireccion;


    @FXML private TableView<Sucursales>            tablaDist;
    @FXML private TableColumn<Sucursales, Integer> colDistId;
    @FXML private TableColumn<Sucursales, String>  colDistNombre;

    @FXML private TextField txtNombreSuc;
    @FXML private TextField txtDireccion;


    @FXML private TextField txtNombreDist;


    @FXML private TextField txtGlobalSearch;

   
    private final ObservableList<Sucursales> datosSuc  = FXCollections.observableArrayList();
    private final ObservableList<Sucursales> datosDist = FXCollections.observableArrayList();
    private final Clases.CConexion objetoConexion       = new Clases.CConexion();

  
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTablas();
        cargarSucursales();
        cargarDistribuidores();
        configurarBusqueda();
    }


    private void configurarTablas() {
        colSucId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSucNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colSucDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        tablaSuc.setItems(datosSuc);

        tablaSuc.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, sel) -> {
                if (sel != null) {
                    txtNombreSuc.setText(sel.getNombre());
                    txtNombreSuc.setStyle("");
                    txtDireccion.setText(sel.getDireccion());
                    txtDireccion.setStyle("");
                }
            }
        );

 
        colDistId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDistNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        tablaDist.setItems(datosDist);

        tablaDist.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, sel) -> {
                if (sel != null) {
                    txtNombreDist.setText(sel.getNombre());
                    txtNombreDist.setStyle("");
                }
            }
        );
    }

    private void configurarBusqueda() {
        txtGlobalSearch.textProperty().addListener((obs, old, val) -> {
            if (val == null || val.isBlank()) {
                cargarSucursales();
                cargarDistribuidores();
            } else {
                buscarSucursales(val.trim());
                buscarDistribuidores(val.trim());
            }
        });
    }

  
    private void cargarSucursales() {
        datosSuc.clear();
        String sql = "SELECT id, nombre, direccion FROM sucursales ORDER BY id";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datosSuc.add(new Sucursales(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("direccion")
                ));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar sucursales: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    private void cargarDistribuidores() {
        datosDist.clear();
        String sql = "SELECT id, nombre FROM distribuidores ORDER BY id";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datosDist.add(new Sucursales(
                    rs.getInt("id"),
                    rs.getString("nombre")
                ));
            }
        } catch (Exception e) {
            System.err.println("Error al cargar distribuidores: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

  
    private void buscarSucursales(String filtro) {
        datosSuc.clear();
        String sql = "SELECT id, nombre, direccion FROM sucursales " +
                     "WHERE nombre LIKE ? OR direccion LIKE ? ORDER BY id";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            String like = "%" + filtro + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datosSuc.add(new Sucursales(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("direccion")
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Error al buscar sucursales: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    private void buscarDistribuidores(String filtro) {
        datosDist.clear();
        String sql = "SELECT id, nombre FROM distribuidores WHERE nombre LIKE ? ORDER BY id";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datosDist.add(new Sucursales(
                        rs.getInt("id"),
                        rs.getString("nombre")
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Error al buscar distribuidores: " + e.getMessage());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    private boolean existeSucursal(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM sucursales WHERE LOWER(nombre) = LOWER(?) AND id != ?";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre); ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) { return false; }
        finally { objetoConexion.cerrarConexion(); }
    }

    private boolean existeDistribuidor(String nombre, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM distribuidores WHERE LOWER(nombre) = LOWER(?) AND id != ?";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre); ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (Exception e) { return false; }
        finally { objetoConexion.cerrarConexion(); }
    }

 
    @FXML
    private void agregarSucursal(ActionEvent event) {
        if (!validarSuc()) return;
        if (existeSucursal(txtNombreSuc.getText().trim(), -1)) {
            txtNombreSuc.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return;
        }
        String sql = "INSERT INTO sucursales (nombre, direccion) VALUES (?, ?)";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, txtNombreSuc.getText().trim());
            ps.setString(2, txtDireccion.getText().trim());
            ps.executeUpdate();
            cargarSucursales();
            limpiarSucursal(null);
        } catch (Exception e) {
            System.err.println("Error al agregar sucursal: " + e.getMessage());
        } finally { objetoConexion.cerrarConexion(); }
    }

    @FXML
    private void editarSucursal(ActionEvent event) {
        Sucursales sel = tablaSuc.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (!validarSuc()) return;
        if (existeSucursal(txtNombreSuc.getText().trim(), sel.getId())) {
            txtNombreSuc.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return;
        }
        String sql = "UPDATE sucursales SET nombre = ?, direccion = ? WHERE id = ?";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, txtNombreSuc.getText().trim());
            ps.setString(2, txtDireccion.getText().trim());
            ps.setInt(3, sel.getId());
            ps.executeUpdate();
            cargarSucursales();
            limpiarSucursal(null);
        } catch (Exception e) {
            System.err.println("Error al editar sucursal: " + e.getMessage());
        } finally { objetoConexion.cerrarConexion(); }
    }

    @FXML
    private void eliminarSucursal(ActionEvent event) {
        Sucursales sel = tablaSuc.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Optional<ButtonType> res = new Alert(
            Alert.AlertType.CONFIRMATION,
            "¿Eliminar sucursal «" + sel.getNombre() + "»?",
            ButtonType.YES, ButtonType.NO
        ).showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            String sql = "DELETE FROM sucursales WHERE id = ?";
            Connection cn = objetoConexion.estableConexion();
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
                cargarSucursales();
                limpiarSucursal(null);
            } catch (Exception e) {
                System.err.println("Error al eliminar sucursal: " + e.getMessage());
            } finally { objetoConexion.cerrarConexion(); }
        }
    }


    private void limpiarSucursal(ActionEvent event) {
        txtNombreSuc.clear(); txtNombreSuc.setStyle("");
        txtDireccion.clear(); txtDireccion.setStyle("");
        tablaSuc.getSelectionModel().clearSelection();
    }

    
    @FXML
    private void agregarDistribuidor(ActionEvent event) {
        if (!validarDist()) return;
        if (existeDistribuidor(txtNombreDist.getText().trim(), -1)) {
            txtNombreDist.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return;
        }
        String sql = "INSERT INTO distribuidores (nombre) VALUES (?)";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, txtNombreDist.getText().trim());
            ps.executeUpdate();
            cargarDistribuidores();
            limpiarDistribuidor(null);
        } catch (Exception e) {
            System.err.println("Error al agregar distribuidor: " + e.getMessage());
        } finally { objetoConexion.cerrarConexion(); }
    }

    @FXML
    private void editarDistribuidor(ActionEvent event) {
        Sucursales sel = tablaDist.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (!validarDist()) return;
        if (existeDistribuidor(txtNombreDist.getText().trim(), sel.getId())) {
            txtNombreDist.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return;
        }
        String sql = "UPDATE distribuidores SET nombre = ? WHERE id = ?";
        Connection cn = objetoConexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, txtNombreDist.getText().trim());
            ps.setInt(2, sel.getId());
            ps.executeUpdate();
            cargarDistribuidores();
            limpiarDistribuidor(null);
        } catch (Exception e) {
            System.err.println("Error al editar distribuidor: " + e.getMessage());
        } finally { objetoConexion.cerrarConexion(); }
    }

    @FXML
    private void eliminarDistribuidor(ActionEvent event) {
        Sucursales sel = tablaDist.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Optional<ButtonType> res = new Alert(
            Alert.AlertType.CONFIRMATION,
            "¿Eliminar distribuidor «" + sel.getNombre() + "»?",
            ButtonType.YES, ButtonType.NO
        ).showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            String sql = "DELETE FROM distribuidores WHERE id = ?";
            Connection cn = objetoConexion.estableConexion();
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
                cargarDistribuidores();
                limpiarDistribuidor(null);
            } catch (Exception e) {
                System.err.println("Error al eliminar distribuidor: " + e.getMessage());
            } finally { objetoConexion.cerrarConexion(); }
        }
    }

    private void limpiarDistribuidor(ActionEvent event) {
        txtNombreDist.clear();
        txtNombreDist.setStyle("");
        tablaDist.getSelectionModel().clearSelection();
    }


    private boolean validarSuc() {
        boolean ok = true;
        if (txtNombreSuc.getText().isBlank()) {
            txtNombreSuc.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            ok = false;
        } else txtNombreSuc.setStyle("");
        if (txtDireccion.getText().isBlank()) {
            txtDireccion.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            ok = false;
        } else txtDireccion.setStyle("");
        return ok;
    }

    private boolean validarDist() {
        if (txtNombreDist.getText().isBlank()) {
            txtNombreDist.setStyle("-fx-border-color: #FF6B6B; -fx-border-width: 2;");
            return false;
        }
        txtNombreDist.setStyle("");
        return true;
    }


    @FXML private void accion(ActionEvent e) throws IOException {
        ((Node)e.getSource()).getScene().setRoot(FXMLLoader.load(getClass().getResource("Main.fxml")));
    }
    @FXML private void abrirMedicamentos(ActionEvent e) throws IOException {
        ((Node)e.getSource()).getScene().setRoot(FXMLLoader.load(getClass().getResource("Medicamentos.fxml")));
    }
    @FXML private void abrirPedidos(ActionEvent e) throws IOException {
        ((Node)e.getSource()).getScene().setRoot(FXMLLoader.load(getClass().getResource("Pedidos.fxml")));
    }
    @FXML private void abrirSucursales(ActionEvent e) throws IOException {
        ((Node)e.getSource()).getScene().setRoot(FXMLLoader.load(getClass().getResource("Sucursales.fxml")));
    }
    @FXML private void abrirUsuarios(ActionEvent e) throws IOException {
        ((Node)e.getSource()).getScene().setRoot(FXMLLoader.load(getClass().getResource("Usuarios.fxml")));
    }
    @FXML private void cerrarSesion(ActionEvent e) throws IOException {
        ((Node)e.getSource()).getScene().setRoot(FXMLLoader.load(getClass().getResource("Login.fxml")));
    }
}