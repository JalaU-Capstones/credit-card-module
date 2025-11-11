package org.jala.university.presentation.controllers;

import org.jala.university.application.dto.EvaluacionRequestDto;
import org.jala.university.application.usecases.EvaluarSolicitudUseCase;
import org.jala.university.presentation.viewmodels.SolicitudViewModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * HU7: Controlador principal de JavaFX.
 */
public final class EvaluacionSolicitudesController {

    private final EvaluarSolicitudUseCase evaluarSolicitudUseCase;
    private final String oficialActual;

    @FXML private TableView<SolicitudViewModel> tablaSolicitudes;
    @FXML private TableColumn<SolicitudViewModel, String> colId;
    @FXML private TableColumn<SolicitudViewModel, String> colCliente;
    @FXML private TableColumn<SolicitudViewModel, String> colFecha;
    @FXML private TableColumn<SolicitudViewModel, String> colEstado;

    @FXML private VBox panelDetalles;
    @FXML private Label lblIdSolicitud;
    @FXML private Label lblNombreCliente;
    @FXML private Label lblDni;
    @FXML private Label lblEmail;
    @FXML private Label lblTelefono;
    @FXML private Label lblDireccion;

    @FXML private Label lblEmpresa;
    @FXML private Label lblCargo;
    @FXML private Label lblAntiguedad;
    @FXML private Label lblTipoContrato;

    @FXML private Label lblIngresoMensual;
    @FXML private Label lblEgresoMensual;
    @FXML private Label lblOtrosIngresos;
    @FXML private Label lblCapacidadPago;
    @FXML private Label lblLimiteMaximo;

    @FXML private ListView<String> listaDocumentos;
    @FXML private Button btnAprobar;
    @FXML private Button btnRechazar;
    @FXML private ProgressIndicator progressIndicator;

    private SolicitudViewModel solicitudSeleccionada;
    private final NumberFormat currencyFormat;

    private static final int DEFAULT_HGAP = 10;
    private static final int DEFAULT_VGAP = 10;
    private static final int DIALOG_PADDING_TOP_BOTTOM = 20;
    private static final int DIALOG_PADDING_RIGHT = 150;
    private static final int DIALOG_PADDING_LEFT = 10;
    private static final int TEXT_AREA_PREF_ROW_COUNT = 5;

    public EvaluacionSolicitudesController(EvaluarSolicitudUseCase evaluarSolicitudUseCase,
                                           String oficialActual) {
        this.evaluarSolicitudUseCase = evaluarSolicitudUseCase;
        this.oficialActual = oficialActual;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("es", "BO"));
    }

    @FXML
    public void initialize() {
        configurarTabla();
        configurarEventos();
        cargarSolicitudes();

        panelDetalles.setDisable(true);
        progressIndicator.setVisible(false);
    }

    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaEnvioFormateada"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colEstado.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("En Revisión")) {
                        setStyle("-fx-background-color: #FFF3CD; -fx-text-fill: #856404; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void configurarEventos() {
        tablaSolicitudes.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        mostrarDetalles(newSel);
                    }
                }
        );
    }

    private void cargarSolicitudes() {
        progressIndicator.setVisible(true);

        evaluarSolicitudUseCase.obtenerSolicitudesEnRevision(oficialActual)
                .thenAccept(solicitudes -> Platform.runLater(() -> {
                    progressIndicator.setVisible(false);

                    var viewModels = solicitudes.stream()
                            .map(SolicitudViewModel::fromDto)
                            .toList();

                    tablaSolicitudes.setItems(FXCollections.observableArrayList(viewModels));

                    if (viewModels.isEmpty()) {
                        mostrarInfo("No hay solicitudes pendientes de revisión");
                    }
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        progressIndicator.setVisible(false);
                        mostrarError("Error al cargar solicitudes: " + ex.getMessage());
                    });
                    return null;
                });
    }

    private void mostrarDetalles(SolicitudViewModel solicitud) {
        this.solicitudSeleccionada = solicitud;
        panelDetalles.setDisable(false);

        lblIdSolicitud.setText(solicitud.getId());
        lblNombreCliente.setText(solicitud.getNombreCliente());
        lblDni.setText(solicitud.getDni());
        lblEmail.setText(solicitud.getEmail());
        lblTelefono.setText(solicitud.getTelefono());
        lblDireccion.setText(solicitud.getDireccion());

        lblEmpresa.setText(solicitud.getEmpresa());
        lblCargo.setText(solicitud.getCargo());
        lblAntiguedad.setText(solicitud.getAntiguedadMeses() + " meses");
        lblTipoContrato.setText(solicitud.getTipoContrato());

        lblIngresoMensual.setText(currencyFormat.format(solicitud.getIngresoMensual()));
        lblEgresoMensual.setText(currencyFormat.format(solicitud.getEgresoMensual()));
        lblOtrosIngresos.setText(currencyFormat.format(solicitud.getOtrosIngresos()));

        double capacidadPago = solicitud.getCapacidadPago();
        lblCapacidadPago.setText(currencyFormat.format(capacidadPago));
        lblCapacidadPago.setStyle(capacidadPago > 0
                ? "-fx-text-fill: green; -fx-font-weight: bold;"
                : "-fx-text-fill: red; -fx-font-weight: bold;");

        lblLimiteMaximo.setText(currencyFormat.format(solicitud.getLimiteCreditoMaximo()));

        listaDocumentos.setItems(FXCollections.observableArrayList(solicitud.getDocumentos()));
    }

    @FXML
    private void handleAprobar() {
        if (solicitudSeleccionada == null) {
            return;
        }

        Dialog<Double> dialog = crearDialogoLimiteCredito();
        Optional<Double> result = dialog.showAndWait();

        result.ifPresent(this::procesarAprobacion);
    }

    private Dialog<Double> crearDialogoLimiteCredito() {
        Dialog<Double> dialog = new Dialog<>();
        dialog.setTitle("Aprobar Solicitud");
        dialog.setHeaderText("Ingrese el límite de crédito a asignar\n"
                + "Límite máximo: " + currencyFormat.format(solicitudSeleccionada.getLimiteCreditoMaximo()));

        ButtonType aprobarBtn = new ButtonType("Aprobar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(aprobarBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(DEFAULT_HGAP);
        grid.setVgap(DEFAULT_VGAP);
        grid.setPadding(new Insets(DIALOG_PADDING_TOP_BOTTOM, DIALOG_PADDING_RIGHT, DEFAULT_VGAP, DIALOG_PADDING_LEFT));

        TextField txtLimite = new TextField();
        txtLimite.setPromptText("Ejemplo: 5000.00");

        grid.add(new Label("Límite de Crédito:"), 0, 0);
        grid.add(txtLimite, 1, 0);
        grid.add(new Label("Máximo: " + currencyFormat.format(solicitudSeleccionada.getLimiteCreditoMaximo())), 1, 1);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(txtLimite::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == aprobarBtn) {
                try {
                    double limite = Double.parseDouble(txtLimite.getText());
                    if (limite <= 0) {
                        mostrarError("El límite debe ser mayor a 0");
                        return null;
                    }
                    return limite;
                } catch (NumberFormatException e) {
                    mostrarError("Ingrese un monto válido");
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private void procesarAprobacion(double limiteCredito) {
        deshabilitarBotones(true);

        EvaluacionRequestDto request = new EvaluacionRequestDto(
                solicitudSeleccionada.getId(),
                oficialActual
        );
        request.setLimiteCredito(limiteCredito);

        evaluarSolicitudUseCase.aprobarSolicitud(request)
                .thenAccept(result -> Platform.runLater(() -> {
                    deshabilitarBotones(false);
                    mostrarExito("Solicitud aprobada exitosamente");
                    cargarSolicitudes();
                    limpiarDetalles();
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        deshabilitarBotones(false);
                        mostrarError("Error al aprobar: " + ex.getCause().getMessage());
                    });
                    return null;
                });
    }

    @FXML
    private void handleRechazar() {
        if (solicitudSeleccionada == null) {
            return;
        }

        Dialog<String> dialog = crearDialogoComentarios();
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(this::procesarRechazo);
    }

    private Dialog<String> crearDialogoComentarios() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Rechazar Solicitud");
        dialog.setHeaderText("Ingrese el motivo del rechazo");

        ButtonType rechazarBtn = new ButtonType("Rechazar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rechazarBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(DEFAULT_HGAP);
        grid.setVgap(DEFAULT_VGAP);
        grid.setPadding(new Insets(DIALOG_PADDING_TOP_BOTTOM, DIALOG_PADDING_RIGHT, DEFAULT_VGAP, DIALOG_PADDING_LEFT));

        TextArea txtComentarios = new TextArea();
        txtComentarios.setPromptText("Detalle las razones del rechazo...");
        txtComentarios.setPrefRowCount(TEXT_AREA_PREF_ROW_COUNT);
        txtComentarios.setWrapText(true);

        grid.add(new Label("Comentarios (obligatorio):"), 0, 0);
        grid.add(txtComentarios, 0, 1);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(txtComentarios::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == rechazarBtn) {
                String comentarios = txtComentarios.getText();
                if (comentarios == null || comentarios.trim().isEmpty()) {
                    mostrarError("Los comentarios son obligatorios");
                    return null;
                }
                return comentarios;
            }
            return null;
        });

        return dialog;
    }

    private void procesarRechazo(String comentarios) {
        deshabilitarBotones(true);

        EvaluacionRequestDto request = new EvaluacionRequestDto(
                solicitudSeleccionada.getId(),
                oficialActual
        );
        request.setComentarios(comentarios);

        evaluarSolicitudUseCase.rechazarSolicitud(request)
                .thenAccept(result -> Platform.runLater(() -> {
                    deshabilitarBotones(false);
                    mostrarExito("Solicitud rechazada exitosamente");
                    cargarSolicitudes();
                    limpiarDetalles();
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        deshabilitarBotones(false);
                        mostrarError("Error al rechazar: " + ex.getCause().getMessage());
                    });
                    return null;
                });
    }

    @FXML
    private void handleRefrescar() {
        cargarSolicitudes();
    }

    private void deshabilitarBotones(boolean deshabilitar) {
        btnAprobar.setDisable(deshabilitar);
        btnRechazar.setDisable(deshabilitar);
        progressIndicator.setVisible(deshabilitar);
    }

    private void limpiarDetalles() {
        solicitudSeleccionada = null;
        panelDetalles.setDisable(true);
    }

    private void mostrarExito(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Éxito");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
