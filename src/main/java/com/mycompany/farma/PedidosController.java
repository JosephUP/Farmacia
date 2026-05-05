package com.mycompany.farma;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.beans.property.SimpleStringProperty;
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

public class PedidosController implements Initializable {

    //  Tabla principal de pedidos 
    @FXML
    private TableView<Pedido> tablaPedidos;
    @FXML
    private TableColumn<Pedido, Integer> colId;
    @FXML
    private TableColumn<Pedido, String> colMedicamentos;
    @FXML
    private TableColumn<Pedido, String> colDistribuidor;
    @FXML
    private TableColumn<Pedido, String> colFecha;
    @FXML
    private TableColumn<Pedido, String> colEstado;
    @FXML
    private TableColumn<Pedido, String> colSucursales;

    //  Mini-tabla de medicamentos del pedido 
    @FXML
    private TableView<ItemPedido> tablaItems;
    @FXML
    private TableColumn<ItemPedido, String> colItemMedicamento;
    @FXML
    private TableColumn<ItemPedido, Integer> colItemCantidad;

    //  Formulario 
    @FXML
    private ComboBox<Medicamentos> cmbMedicamento;
    @FXML
    private TextField txtCantidad;
    @FXML
    private ComboBox<Sucursales> cmbDistribuidor;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ListView<Sucursales> listSucursales;

    // Búsqueda / filtro 
    @FXML
    private TextField txtGlobalSearch;
    @FXML
    private ComboBox<String> cmbFiltroEstado;

    //  Datos 
    private final ObservableList<Pedido> datos = FXCollections.observableArrayList();
    private final ObservableList<ItemPedido> items = FXCollections.observableArrayList();
    private final ObservableList<Medicamentos> medicamentos = FXCollections.observableArrayList();
    private final ObservableList<Sucursales> distribuidores = FXCollections.observableArrayList();
    private final ObservableList<Sucursales> sucursalesList = FXCollections.observableArrayList();

    private static final ObservableList<String> ESTADOS
            = FXCollections.observableArrayList("pendiente", "enviado", "cancelado");

    private static final DateTimeFormatter FMT
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Clases.CConexion conexion = new Clases.CConexion();

    //  INICIALIZACIÓN
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarTablaPrincipal();
        configurarTablaItems();
        configurarComboBoxes();
        cargarCombos();
        cargarTabla();
        configurarBusqueda();
        configurarSeleccion();
    }

    private void configurarTablaPrincipal() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colMedicamentos.setCellValueFactory(new PropertyValueFactory<>("medicamentosResumen"));
        colDistribuidor.setCellValueFactory(new PropertyValueFactory<>("distribuidorNombre"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colSucursales.setCellValueFactory(new PropertyValueFactory<>("sucursales"));

        colFecha.setCellValueFactory(data -> {
            if (data.getValue().getFechaPedido() != null) {
                return new SimpleStringProperty(data.getValue().getFechaPedido().format(FMT));
            }
            return new SimpleStringProperty("-");
        });

        tablaPedidos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Pedido item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                    return;
                }
                if (item.getEstado().equals("enviado")) {
                    setStyle("-fx-background-color: #e6f9ee;");
                } else if (item.getEstado().equals("cancelado")) {
                    setStyle("-fx-background-color: #ffeaea;");
                } else {
                    setStyle("");
                }
            }
        });

        tablaPedidos.setItems(datos);
    }

    private void configurarTablaItems() {
        colItemMedicamento.setCellValueFactory(new PropertyValueFactory<>("medicamentoNombre"));
        colItemCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        tablaItems.setItems(items);
    }

    private void configurarComboBoxes() {
        cmbMedicamento.setItems(medicamentos);
        cmbMedicamento.setConverter(new StringConverter<>() {
            public String toString(Medicamentos m) {
                return m == null ? "" : m.getNombre();
            }

            public Medicamentos fromString(String s) {
                return null;
            }
        });

        cmbDistribuidor.setItems(distribuidores);
        cmbDistribuidor.setConverter(new StringConverter<>() {
            public String toString(Sucursales s) {
                return s == null ? "" : s.getNombre();
            }

            public Sucursales fromString(String s) {
                return null;
            }
        });

        cmbEstado.setItems(ESTADOS);

        cmbFiltroEstado.setItems(FXCollections.observableArrayList(
                "Todos", "pendiente", "enviado", "cancelado"));
        cmbFiltroEstado.setValue("Todos");

        listSucursales.setItems(sucursalesList);
        listSucursales.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        listSucursales.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Sucursales item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null || empty ? null : item.getNombre());
            }
        });
    }

    private void cargarCombos() {
        medicamentos.clear();
        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nombre, tipo FROM medicamentos ORDER BY nombre"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                medicamentos.add(new Medicamentos(
                        rs.getInt("id"), rs.getString("nombre"), rs.getString("tipo")));
            }
        } catch (Exception e) {
            System.err.println("Error combo med: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }

        distribuidores.clear();
        cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nombre FROM distribuidores ORDER BY nombre"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                distribuidores.add(new Sucursales(rs.getInt("id"), rs.getString("nombre")));
            }
        } catch (Exception e) {
            System.err.println("Error combo dist: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }

        sucursalesList.clear();
        cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nombre, direccion FROM sucursales ORDER BY nombre"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sucursalesList.add(new Sucursales(
                        rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion")));
            }
        } catch (Exception e) {
            System.err.println("Error combo suc: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
    }

    //  CARGA Y FILTRADO
    private void cargarTabla() {
        cargarTablaFiltrada(null, null);
    }

    private void cargarTablaFiltrada(String busqueda, String estadoFiltro) {
        datos.clear();
        StringBuilder sql = new StringBuilder(
                "SELECT p.id, p.distribuidor_id, d.nombre AS dist_nombre, "
                + "       p.fecha_pedido, p.estado, "
                + "       GROUP_CONCAT(DISTINCT s.nombre ORDER BY s.nombre SEPARATOR ', ') AS sucursales, "
                + "       GROUP_CONCAT(m.nombre, ' x', pm.cantidad ORDER BY m.nombre SEPARATOR ' | ') AS meds "
                + "FROM pedidos p "
                + "JOIN distribuidores d ON p.distribuidor_id = d.id "
                + "LEFT JOIN pedido_sucursales ps ON p.id = ps.pedido_id "
                + "LEFT JOIN sucursales s ON ps.sucursal_id = s.id "
                + "LEFT JOIN pedido_medicamentos pm ON p.id = pm.pedido_id "
                + "LEFT JOIN medicamentos m ON pm.medicamento_id = m.id ");

        List<String> conds = new ArrayList<>();
        if (busqueda != null && !busqueda.isBlank()) {
            conds.add("(d.nombre LIKE ? OR p.estado LIKE ? OR m.nombre LIKE ?)");
        }
        if (estadoFiltro != null && !estadoFiltro.equals("Todos")) {
            conds.add("p.estado = ?");
        }
        if (!conds.isEmpty()) {
            sql.append("WHERE ").append(String.join(" AND ", conds));
        }
        sql.append(" GROUP BY p.id ORDER BY p.fecha_pedido DESC");

        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (busqueda != null && !busqueda.isBlank()) {
                String like = "%" + busqueda + "%";
                ps.setString(idx++, like);
                ps.setString(idx++, like);
                ps.setString(idx++, like);
            }
            if (estadoFiltro != null && !estadoFiltro.equals("Todos")) {
                ps.setString(idx, estadoFiltro);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datos.add(new Pedido(
                            rs.getInt("id"),
                            rs.getInt("distribuidor_id"),
                            rs.getString("dist_nombre"),
                            rs.getTimestamp("fecha_pedido") != null
                            ? rs.getTimestamp("fecha_pedido").toLocalDateTime() : null,
                            rs.getString("estado"),
                            rs.getString("sucursales") != null ? rs.getString("sucursales") : "-",
                            rs.getString("meds") != null ? rs.getString("meds") : "-"
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Error cargar pedidos: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
    }

    //  BÚSQUEDA Y SELECCIÓN
    private void configurarBusqueda() {
        txtGlobalSearch.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String b = txtGlobalSearch.getText();
        String e = cmbFiltroEstado.getValue();
        cargarTablaFiltrada((b == null || b.isBlank()) ? null : b.trim(), e);
    }

    private void configurarSeleccion() {
        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, o, sel) -> {
            if (sel == null) {
                return;
            }

            cmbDistribuidor.setValue(
                    distribuidores.stream().filter(d -> d.getId() == sel.getDistribuidorId())
                            .findFirst().orElse(null));
            cmbEstado.setValue(sel.getEstado());

            // Cargar sucursales
            listSucursales.getSelectionModel().clearSelection();
            List<Integer> idsSuc = obtenerSucursalesDePedido(sel.getId());
            for (int i = 0; i < sucursalesList.size(); i++) {
                if (idsSuc.contains(sucursalesList.get(i).getId())) {
                    listSucursales.getSelectionModel().select(i);
                }
            }

            // Cargar medicamentos en mini-tabla
            items.clear();
            cargarItemsDePedido(sel.getId());
        });
    }

    private void cargarItemsDePedido(int pedidoId) {
        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT pm.medicamento_id, m.nombre, pm.cantidad "
                + "FROM pedido_medicamentos pm "
                + "JOIN medicamentos m ON pm.medicamento_id = m.id "
                + "WHERE pm.pedido_id = ? ORDER BY m.nombre")) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new ItemPedido(
                            rs.getInt("medicamento_id"),
                            rs.getString("nombre"),
                            rs.getInt("cantidad")));
                }
            }
        } catch (Exception e) {
            System.err.println("Error items pedido: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
    }

    private List<Integer> obtenerSucursalesDePedido(int pedidoId) {
        List<Integer> ids = new ArrayList<>();
        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT sucursal_id FROM pedido_sucursales WHERE pedido_id = ?")) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("sucursal_id"));
                }
            }
        } catch (Exception e) {
            System.err.println("Error suc pedido: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }
        return ids;
    }

    //  GESTIÓN DE ITEMS (mini-tabla)
    @FXML
    private void agregarItem(ActionEvent event) {
        Medicamentos med = cmbMedicamento.getValue();
        String cantStr = txtCantidad.getText().trim();

        boolean ok = true;
        if (med == null) {
            cmbMedicamento.setStyle("-fx-border-color:#FF6B6B;-fx-border-width:2;");
            ok = false;
        } else {
            cmbMedicamento.setStyle("");
        }
        try {
            if (cantStr.isEmpty() || Integer.parseInt(cantStr) <= 0) {
                txtCantidad.setStyle("-fx-border-color:#FF6B6B;-fx-border-width:2;");
                ok = false;
            } else {
                txtCantidad.setStyle("");
            }
        } catch (NumberFormatException e) {
            txtCantidad.setStyle("-fx-border-color:#FF6B6B;-fx-border-width:2;");
            ok = false;
        }

        if (!ok) {
            return;
        }

        // Verificar duplicado en mini-tabla
        int finalMedId = med.getId();
        boolean yaExiste = items.stream().anyMatch(i -> i.getMedicamentoId() == finalMedId);
        if (yaExiste) {
            alerta(Alert.AlertType.WARNING, "Ese medicamento ya está en el pedido.");
            return;
        }

        items.add(new ItemPedido(med.getId(), med.getNombre(), Integer.parseInt(cantStr)));
        cmbMedicamento.setValue(null);
        txtCantidad.clear();
    }

    @FXML
    private void quitarItem(ActionEvent event) {
        ItemPedido sel = tablaItems.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un medicamento de la lista.");
            return;
        }
        items.remove(sel);
    }

    //  CRUD PEDIDOS
    @FXML
    private void agregarPedido(ActionEvent event) {
        if (!validarPedido()) {
            return;
        }

        Connection cn = conexion.estableConexion();
        try {
            cn.setAutoCommit(false);
            int pedidoId;

            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO pedidos (distribuidor_id, estado) VALUES (?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, cmbDistribuidor.getValue().getId());
                ps.setString(2, cmbEstado.getValue());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    pedidoId = rs.getInt(1);
                }
            }

            insertarItems(cn, pedidoId);
            insertarSucursales(cn, pedidoId);
            cn.commit();
            cargarTabla();
            limpiar();
        } catch (Exception e) {
            try {
                cn.rollback();
            } catch (Exception ignored) {
            }
            System.err.println("Error agregar pedido: " + e.getMessage());
        } finally {
            try {
                cn.setAutoCommit(true);
            } catch (Exception ignored) {
            }
            conexion.cerrarConexion();
        }
    }

    @FXML
    private void editarPedido(ActionEvent event) {
        Pedido sel = tablaPedidos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un pedido.");
            return;
        }
        if (!validarPedido()) {
            return;
        }

        Connection cn = conexion.estableConexion();
        try {
            cn.setAutoCommit(false);

            try (PreparedStatement ps = cn.prepareStatement(
                    "UPDATE pedidos SET distribuidor_id=?, estado=? WHERE id=?")) {
                ps.setInt(1, cmbDistribuidor.getValue().getId());
                ps.setString(2, cmbEstado.getValue());
                ps.setInt(3, sel.getId());
                ps.executeUpdate();
            }

            // Borrar y reinsertar items
            try (PreparedStatement ps = cn.prepareStatement(
                    "DELETE FROM pedido_medicamentos WHERE pedido_id=?")) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "DELETE FROM pedido_sucursales WHERE pedido_id=?")) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
            }

            insertarItems(cn, sel.getId());
            insertarSucursales(cn, sel.getId());
            cn.commit();
            cargarTabla();
            limpiar();
        } catch (Exception e) {
            try {
                cn.rollback();
            } catch (Exception ignored) {
            }
            System.err.println("Error editar pedido: " + e.getMessage());
        } finally {
            try {
                cn.setAutoCommit(true);
            } catch (Exception ignored) {
            }
            conexion.cerrarConexion();
        }
    }

    @FXML
    private void eliminarPedido(ActionEvent event) {
        Pedido sel = tablaPedidos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un pedido.");
            return;
        }

        Optional<ButtonType> res = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido #" + sel.getId() + "?",
                ButtonType.YES, ButtonType.NO).showAndWait();

        if (res.isPresent() && res.get() == ButtonType.YES) {
            Connection cn = conexion.estableConexion();
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM pedidos WHERE id=?")) {
                ps.setInt(1, sel.getId());
                ps.executeUpdate();
                cargarTabla();
                limpiar();
            } catch (Exception e) {
                System.err.println("Error eliminar: " + e.getMessage());
            } finally {
                conexion.cerrarConexion();
            }
        }
    }

    private void insertarItems(Connection cn, int pedidoId) throws Exception {
        if (items.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO pedido_medicamentos (pedido_id, medicamento_id, cantidad) VALUES (?,?,?)")) {
            for (ItemPedido item : items) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, item.getMedicamentoId());
                ps.setInt(3, item.getCantidad());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void insertarSucursales(Connection cn, int pedidoId) throws Exception {
        List<Sucursales> sel = listSucursales.getSelectionModel().getSelectedItems();
        if (sel.isEmpty()) {
            return;
        }
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO pedido_sucursales (pedido_id, sucursal_id) VALUES (?,?)")) {
            for (Sucursales s : sel) {
                ps.setInt(1, pedidoId);
                ps.setInt(2, s.getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    //  VALIDACIÓN Y LIMPIEZA
    private boolean validarPedido() {
        boolean ok = true;
        String err = "-fx-border-color:#FF6B6B;-fx-border-width:2;";

        if (items.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Agrega al menos un medicamento al pedido.");
            ok = false;
        }
        if (cmbDistribuidor.getValue() == null) {
            cmbDistribuidor.setStyle(err);
            ok = false;
        } else {
            cmbDistribuidor.setStyle("");
        }
        if (cmbEstado.getValue() == null) {
            cmbEstado.setStyle(err);
            ok = false;
        } else {
            cmbEstado.setStyle("");
        }

        return ok;
    }

    @FXML
    private void limpiarFormulario(ActionEvent event) {
        limpiar();
    }

    private void limpiar() {
        items.clear();
        cmbMedicamento.setValue(null);
        cmbMedicamento.setStyle("");
        txtCantidad.clear();
        txtCantidad.setStyle("");
        cmbDistribuidor.setValue(null);
        cmbDistribuidor.setStyle("");
        cmbEstado.setValue(null);
        cmbEstado.setStyle("");
        listSucursales.getSelectionModel().clearSelection();
        tablaPedidos.getSelectionModel().clearSelection();
    }

    private void alerta(Alert.AlertType tipo, String msg) {
        Alert a = new Alert(tipo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void verDetalle(ActionEvent event) {
        Pedido sel = tablaPedidos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Selecciona un pedido.");
            return;
        }

        // Cargar medicamentos del pedido
        StringBuilder medicamentosStr = new StringBuilder();
        Connection cn = conexion.estableConexion();
        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT m.nombre, pm.cantidad "
                + "FROM pedido_medicamentos pm "
                + "JOIN medicamentos m ON pm.medicamento_id = m.id "
                + "WHERE pm.pedido_id = ? ORDER BY m.nombre")) {
            ps.setInt(1, sel.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medicamentosStr.append("• ")
                            .append(rs.getString("nombre"))
                            .append("  —  ")
                            .append(rs.getInt("cantidad"))
                            .append(" uds.\n");
                }
            }
        } catch (Exception e) {
            System.err.println("Error detalle: " + e.getMessage());
        } finally {
            conexion.cerrarConexion();
        }

        String fecha = sel.getFechaPedido() != null
                ? sel.getFechaPedido().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "-";

        String contenido
                = "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n"
                + "  PEDIDO #" + sel.getId() + "\n"
                + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n"
                + "📅 Fecha:        " + fecha + "\n"
                + "🚚 Distribuidor: " + sel.getDistribuidorNombre() + "\n"
                + "📋 Estado:       " + sel.getEstado().toUpperCase() + "\n"
                + "🏥 Sucursales:   " + sel.getSucursales() + "\n\n"
                + "💊 Medicamentos:\n"
                + medicamentosStr.toString()
                + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━";

        Alert detalle = new Alert(Alert.AlertType.INFORMATION);
        detalle.setTitle("Detalle del Pedido #" + sel.getId());
        detalle.setHeaderText(null);
        detalle.setContentText(contenido);

        // Hacer la ventana más ancha
        detalle.getDialogPane().setMinWidth(420);
        detalle.showAndWait();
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
        nav(e, "Login.fxml");
    }

    private void nav(ActionEvent e, String fxml) throws IOException {
        ((Node) e.getSource()).getScene().setRoot(
                FXMLLoader.load(getClass().getResource(fxml)));
    }
}
