package com.complejocc.controller;

import com.complejocc.model.Arrendatario;
import com.complejocc.model.ArriendoCancha;
import com.complejocc.model.CanchaBasquetbol;
import com.complejocc.model.CanchaFutbol7;
import com.complejocc.model.CanchaPadel;
import com.complejocc.repository.ComplejoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class MainController {

    @FXML private Button btnVentanaArrendatarios;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtRut;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNumeroCancha;
    @FXML private TextField txtHoras;
    @FXML private DatePicker dpFecha;

    @FXML private ComboBox<String> cbSuperficie;
    @FXML private TextField txtJugadores;

    @FXML private ComboBox<String> cbCierre;
    @FXML private TextField txtPalas;

    @FXML private ComboBox<String> cbPiso;
    @FXML private CheckBox chkIluminacion;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<ArriendoCancha> tabla;
    @FXML private TableColumn<ArriendoCancha, String> colCodigo;
    @FXML private TableColumn<ArriendoCancha, String> colTipo;
    @FXML private TableColumn<ArriendoCancha, String> colCliente;
    @FXML private TableColumn<ArriendoCancha, String> colCancha;
    @FXML private TableColumn<ArriendoCancha, String> colHoras;
    @FXML private TableColumn<ArriendoCancha, String> colEstado;
    @FXML private TableColumn<ArriendoCancha, String> colTotal;

    @FXML private Label lblMensaje;

    private final ComplejoRepository repository = new ComplejoRepository();
    private final ObservableList<ArriendoCancha> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Fútbol 7", "Pádel", "Básquetbol"));
        cbSuperficie.setItems(FXCollections.observableArrayList("Pasto Sintético", "Pasto Natural"));
        cbCierre.setItems(FXCollections.observableArrayList("Vidrio", "Reja"));
        cbPiso.setItems(FXCollections.observableArrayList("Sintético", "Madera"));
        dpFecha.setValue(LocalDate.now());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoArriendo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoCancha()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArrendatario().getNombreCompleto()));
        colCancha.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNumeroCancha())));
        colHoras.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidadHoras())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularTotal())));

        tabla.setItems(datosTabla);
        refrescarTabla();
    }

    @FXML
    private void onRegistrar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String rut = txtRut.getText().trim();
            String disciplina = cbTipo.getValue();
            int numeroCancha = Integer.parseInt(txtNumeroCancha.getText().trim());
            int horas = Integer.parseInt(txtHoras.getText().trim());
            LocalDate fecha = dpFecha.getValue();

            if (disciplina == null || disciplina.isBlank()) {
                throw new IllegalArgumentException("Debe seleccionar una disciplina.");
            }

            Arrendatario cliente = repository.buscarArrendatarioPorRut(rut);
            if (cliente == null) {
                throw new IllegalArgumentException("No existe un arrendatario con el RUT " + rut + ". Regístrelo primero.");
            }

            ArriendoCancha nuevo = switch (disciplina) {
                case "Fútbol 7" -> {
                    String superficie = cbSuperficie.getValue();
                    int jugadores = Integer.parseInt(txtJugadores.getText().trim());
                    yield new CanchaFutbol7(codigo, cliente, numeroCancha, horas, fecha, "Agendada", superficie, jugadores);
                }
                case "Pádel" -> {
                    String cierre = cbCierre.getValue();
                    int palas = Integer.parseInt(txtPalas.getText().trim());
                    yield new CanchaPadel(codigo, cliente, numeroCancha, horas, fecha, "Agendada", cierre, palas);
                }
                case "Básquetbol" -> {
                    String piso = cbPiso.getValue();
                    boolean luz = chkIluminacion.isSelected();
                    yield new CanchaBasquetbol(codigo, cliente, numeroCancha, horas, fecha, "Agendada", piso, luz);
                }
                default -> throw new IllegalArgumentException("Disciplina no soportada: " + disciplina);
            };

            repository.registrarArriendo(nuevo);
            refrescarTabla();
            limpiarFormulario();
            lblMensaje.setText("Arriendo registrado correctamente: " + codigo);
        } catch (NumberFormatException e) {
            lblMensaje.setText("Error: verifique que cancha, horas, jugadores o palas sean números válidos.");
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        tabla.getSelectionModel().clearSelection();
        lblMensaje.setText("Formulario limpiado.");
    }

    @FXML
    private void onAvanzarEstado() {
        ArriendoCancha seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un arriendo en la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstadoArriendo(seleccionado.getCodigoArriendo());
            refrescarTabla();
            lblMensaje.setText("Estado actualizado para " + seleccionado.getCodigoArriendo() + ".");
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            lblMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void onComprobante() {
        ArriendoCancha seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un arriendo en la tabla para ver su comprobante.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Comprobante de Arriendo");
        alert.setHeaderText("Detalle de pago — " + seleccionado.getCodigoArriendo());
        alert.setContentText(seleccionado.generarComprobante());
        alert.showAndWait();
    }

    @FXML
    private void onEliminar() {
        ArriendoCancha seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Seleccione un arriendo en la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarArriendo(seleccionado.getCodigoArriendo());
            refrescarTabla();
            lblMensaje.setText("Arriendo " + seleccionado.getCodigoArriendo() + " eliminado.");
        } catch (SQLException e) {
            lblMensaje.setText("Error al eliminar: " + e.getMessage());
        }
    }

    @FXML
    private void onAbrirArrendatarios() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/complejocc/ArrendatariosView.fxml"));
            Stage stage = new Stage();
            stage.setTitle("ComplejoCC — Gestión de arrendatarios");
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            lblMensaje.setText("Error al abrir ventana de arrendatarios: " + e.getMessage());
        }
    }

    private void refrescarTabla() {
        try {
            datosTabla.setAll(repository.listarArriendos());
        } catch (SQLException e) {
            lblMensaje.setText("Aviso BD: no se pudieron cargar arriendos (" + e.getMessage() + ").");
        }
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        txtRut.clear();
        cbTipo.getSelectionModel().clearSelection();
        txtNumeroCancha.clear();
        txtHoras.clear();
        dpFecha.setValue(LocalDate.now());
        cbSuperficie.getSelectionModel().clearSelection();
        txtJugadores.clear();
        cbCierre.getSelectionModel().clearSelection();
        txtPalas.clear();
        cbPiso.getSelectionModel().clearSelection();
        chkIluminacion.setSelected(false);
    }
}