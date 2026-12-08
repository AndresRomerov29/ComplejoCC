package com.complejocc.controller;

import com.complejocc.model.Arrendatario;
import com.complejocc.repository.ComplejoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class ArrendatariosController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cbTipoCliente;

    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnLimpiar;

    @FXML private TableView<Arrendatario> tablaClientes;
    @FXML private TableColumn<Arrendatario, String> colRut;
    @FXML private TableColumn<Arrendatario, String> colNombre;
    @FXML private TableColumn<Arrendatario, String> colTelefono;
    @FXML private TableColumn<Arrendatario, String> colTipo;

    @FXML private Label lblMensaje;

    private final ComplejoRepository repository = new ComplejoRepository();
    private final ObservableList<Arrendatario> datos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        cbTipoCliente.setItems(FXCollections.observableArrayList("Ocasional", "Frecuente"));

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoCliente()));
        tablaClientes.setPlaceholder(new Label("No hay arrendatarios registrados."));

        tablaClientes.setItems(datos);
        refrescarTabla();
    }

    @FXML
    private void onRegistrar() {
        try {
            Arrendatario cliente = new Arrendatario(
                    txtRut.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    cbTipoCliente.getValue()
            );
            repository.registrarArrendatario(cliente);
            refrescarTabla();
            limpiar();
            mostrarExito("Arrendatario registrado: " + cliente.getNombreCompleto());
        } catch (IllegalArgumentException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        try {
            Arrendatario cliente = new Arrendatario(
                    txtRut.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    cbTipoCliente.getValue()
            );
            repository.actualizarArrendatario(cliente);
            refrescarTabla();
            limpiar();
            mostrarExito("Arrendatario actualizado: " + cliente.getRut());
        } catch (IllegalArgumentException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCargarSeleccion() {
        Arrendatario sel = tablaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione un arrendatario en la tabla.");
            return;
        }
        txtRut.setText(sel.getRut());
        txtNombre.setText(sel.getNombreCompleto());
        txtTelefono.setText(sel.getTelefono());
        cbTipoCliente.setValue(sel.getTipoCliente());
        mostrarInfo("Datos cargados en el formulario.");
    }

    @FXML
    private void onEliminar() {
        Arrendatario sel = tablaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Seleccione un arrendatario en la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarArrendatario(sel.getRut());
            refrescarTabla();
            limpiar();
            mostrarExito("Arrendatario eliminado: " + sel.getRut());
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiar();
        tablaClientes.getSelectionModel().clearSelection();
        mostrarInfo("Formulario limpio.");
    }

    private void refrescarTabla() {
        try {
            datos.setAll(repository.listarArrendatarios());
        } catch (SQLException e) {
            mostrarInfo("BD aún no conectada: " + e.getMessage());
        }
    }

    private void limpiar() {
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        cbTipoCliente.getSelectionModel().clearSelection();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}