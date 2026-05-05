package com.mycompany.farma;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

public class UsuariosController implements Initializable {

    //  Tabla 
    @FXML
    private TableView<Usuario> tablaUsuarios;
    @FXML
    private TableColumn<Usuario, Integer> colId;
    @FXML
    private TableColumn<Usuario, String> colNombre;
    @FXML
    private TableColumn<Usuario, String> colCorreo;
    @FXML
    private TableColumn<Usuario, String> colUsuario;
    @FXML
    private TableColumn<Usuario, String> colSucursal;

    //  Formulario 
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TextField txtUsuario;
    @FXML
    private PasswordField txtContrasena;
    @FXML
    private PasswordField txtConfirmar;
    @FXML
    private ComboBox<Sucursales> cmbSucursal;

    //  Búsqueda 
    @FXML
    private TextField txtGlobalSearch;

    //  Info sesión 
    @FXML
    private Label lblUsuarioLogueado;

    //  Datos 
    private final ObservableList<Usuario> datos = FXCollections.observableArrayList();
    private final ObservableList<Sucursales> sucursales = FXCollections.observableArrayList();
    private final Clases.CConexion conexion = new Clases.CConexion();

    //  INICIALIZACIÓN
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (lblUsuarioLogueado != null) {
            lblUsuarioLogueado.setText("👤 " + Session.username);
        }
        configurarColumnas();
        cargarSucursales();
        cargarTabla();
        configurarBusqueda();
        configurarSeleccion();
    }

    @FXML
    private void testConexion(ActionEvent event) {
        Connection cn = conexion.estableConexion();
        try {
            PreparedStatement ps = cn.prepareStatement("SELECT * FROM usuarios");
            ResultSet rs = ps.executeQuery();
            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("Fila " + count + ": " + rs.getInt("id") + " | " + rs.getString("nombre"));
            }
            System.out.println("Total filas: " + count);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            conexion.cerrarConexion();
        }
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("usuario"));
        colSucursal.setCellValueFactory(new PropertyValueFactory<>("sucursalNombre"));
        tablaUsuarios.setItems(datos);
    }

    private void cargarSucursales() {
        sucursales.clear();
        // Opción vacía para "sin sucursal asignada"
        sucursales.add(new Sucursales(0, "— Sin asignar —", ""));
        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nombre, direccion FROM sucursales ORDER BY nombre"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sucursales.add(new Sucursales(
                        rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion")));
            }
        } catch (Exception e) {
            System.err.println("Error cargar sucursales: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }

        cmbSucursal.setItems(sucursales);
        cmbSucursal.setConverter(new StringConverter<>() {
            public String toString(Sucursales s) {
                return s == null ? "" : s.getNombre();
            }

            public Sucursales fromString(String s) {
                return null;
            }
        });
    }

    //  CARGA Y FILTRADO
    private void cargarTabla() {
        cargarTablaFiltrada(null);
    }

    private void cargarTablaFiltrada(String busqueda) {
        datos.clear();
        String sql
                = "SELECT u.id, u.nombre, u.correo, u.usuario, "
                + "       COALESCE(u.sucursales, 0) AS sucursal_id, "
                + "       COALESCE(s.nombre, '—') AS sucursal_nombre "
                + "FROM usuarios u "
                + "LEFT JOIN sucursales s ON u.sucursales = s.id";

        if (busqueda != null && !busqueda.isBlank()) {
            sql += " WHERE u.nombre LIKE ? OR u.usuario LIKE ? OR u.correo LIKE ?";
        }
        sql += " ORDER BY u.nombre";

        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            if (busqueda != null && !busqueda.isBlank()) {
                String like = "%" + busqueda + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datos.add(new Usuario(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("usuario"),
                            rs.getInt("sucursal_id"),
                            rs.getString("sucursal_nombre")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // cambiamos a printStackTrace para ver el error completo
        } finally {
            conexion.cerrarConexion();
        }
    }

    private void configurarBusqueda() {
        txtGlobalSearch.textProperty().addListener((obs, o, n) -> {
            String val = (n == null || n.isBlank()) ? null : n.trim();
            cargarTablaFiltrada(val);
        });
    }

    private void configurarSeleccion() {
        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel == null) {
                return;
            }
            txtNombre.setText(sel.getNombre());
            txtCorreo.setText(sel.getCorreo());
            txtUsuario.setText(sel.getUsuario());
            txtContrasena.clear();
            txtConfirmar.clear();
            cmbSucursal.setValue(
                    sucursales.stream().filter(s -> s.getId() == sel.getSucursalId())
                            .findFirst().orElse(sucursales.get(0)));
        });
    }

    //  CRUD
    @FXML
    private void agregarUsuario(ActionEvent event) {
        if (!validar(true)) {
            return;
        }

        Integer sucursalId = getSucursalId();
        String hash = Integer.toHexString(txtContrasena.getText().hashCode());

        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO usuarios (nombre, correo, usuario, contra, sucursales) VALUES (?,?,?,?,?)")) {
            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, txtCorreo.getText().trim());
            ps.setString(3, txtUsuario.getText().trim());
            ps.setString(4, hash);
            if (sucursalId == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, sucursalId);
            }
            ps.executeUpdate();
            cargarTabla();
            limpiar();
        } catch (Exception e) {
            System.err.println("Error agregar usuario: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
    }

    @FXML
    private void editarUsuario(ActionEvent event) {
        Usuario sel = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un usuario de la tabla.");
            return;
        }
        if (!validar(false)) {
            return;
        }

        // Si se dejó contraseña vacía, no se cambia
        boolean cambiarContra = !txtContrasena.getText().isBlank();
        if (cambiarContra && !txtContrasena.getText().equals(txtConfirmar.getText())) {
            alerta(Alert.AlertType.WARNING, "Las contraseñas no coinciden.");
            return;
        }

        Integer sucursalId = getSucursalId();
        Connection cn = conexion.estableConexion();
        try {
            String sql = cambiarContra
                    ? "UPDATE usuarios SET nombre=?, correo=?, usuario=?, contra=?, sucursales=? WHERE id=?"
                    : "UPDATE usuarios SET nombre=?, correo=?, usuario=?, sucursales=? WHERE id=?";

            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, txtNombre.getText().trim());
                ps.setString(2, txtCorreo.getText().trim());
                ps.setString(3, txtUsuario.getText().trim());
                if (cambiarContra) {
                    ps.setString(4, Integer.toHexString(txtContrasena.getText().hashCode()));
                    if (sucursalId == null) {
                        ps.setNull(5, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(5, sucursalId);
                    }
                    ps.setInt(6, sel.getId());
                } else {
                    if (sucursalId == null) {
                        ps.setNull(4, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(4, sucursalId);
                    }
                    ps.setInt(5, sel.getId());
                }
                ps.executeUpdate();
            }
            cargarTabla();
            limpiar();
        } catch (Exception e) {
            System.err.println("Error editar usuario: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
    }

    @FXML
    private void eliminarUsuario(ActionEvent event) {
        Usuario sel = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un usuario de la tabla.");
            return;
        }

        if (sel.getId() == Session.userId) {
            alerta(Alert.AlertType.WARNING, "No puedes eliminar tu propio usuario.");
            return;
        }

        Optional<ButtonType> res = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar al usuario \"" + sel.getUsuario() + "\"?",
                ButtonType.YES, ButtonType.NO).showAndWait();

        if (res.isPresent() && res.get() == ButtonType.YES) {
            Connection cn = conexion.estableConexion();
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM usuarios WHERE id = ?")) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
                cargarTabla();
                limpiar();
            } catch (Exception e) {
                System.err.println("Error eliminar usuario: " + e.getMessage());
            } finally {
                conexion.cerrarConexion();
            }
        }
    }

    //  HELPERS
    private Integer getSucursalId() {
        Sucursales s = cmbSucursal.getValue();
        return (s == null || s.getId() == 0) ? null : s.getId();
    }

    private boolean validar(boolean requiereContra) {
        boolean ok = true;
        String err = "-fx-border-color: #FF6B6B; -fx-border-width: 2;";

        if (txtNombre.getText().trim().isEmpty()) {
            txtNombre.setStyle(err);
            ok = false;
        } else {
            txtNombre.setStyle("");
        }
        if (txtCorreo.getText().trim().isEmpty()) {
            txtCorreo.setStyle(err);
            ok = false;
        } else {
            txtCorreo.setStyle("");
        }
        if (txtUsuario.getText().trim().isEmpty()) {
            txtUsuario.setStyle(err);
            ok = false;
        } else {
            txtUsuario.setStyle("");
        }

        if (requiereContra) {
            if (txtContrasena.getText().isBlank()) {
                txtContrasena.setStyle(err);
                ok = false;
            } else {
                txtContrasena.setStyle("");
            }
            if (!txtContrasena.getText().equals(txtConfirmar.getText())) {
                txtConfirmar.setStyle(err);
                ok = false;
            } else {
                txtConfirmar.setStyle("");
            }
        }
        return ok;
    }

    @FXML
    private void limpiarFormulario(ActionEvent event) {
        limpiar();
    }

    private void limpiar() {
        txtNombre.clear();
        txtNombre.setStyle("");
        txtCorreo.clear();
        txtCorreo.setStyle("");
        txtUsuario.clear();
        txtUsuario.setStyle("");
        txtContrasena.clear();
        txtContrasena.setStyle("");
        txtConfirmar.clear();
        txtConfirmar.setStyle("");
        cmbSucursal.setValue(sucursales.isEmpty() ? null : sucursales.get(0));
        tablaUsuarios.getSelectionModel().clearSelection();
    }

    private void alerta(Alert.AlertType tipo, String msg) {
        Alert a = new Alert(tipo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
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
