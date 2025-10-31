package org.jala.university.presentation.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import org.jala.university.ServiceFactory;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.AttachedDocumentService;
import org.jala.university.application.service.AttachedDocumentServiceImpl;
import org.jala.university.commons.presentation.BaseController;
import org.jala.university.domain.entity.DocumentType;
import org.jala.university.infrastructure.persistance.AttachedDocumentRepositoryImpl;
import org.jala.university.infrastructure.persistance.storage.LocalDocumentStorage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.UUID;

public class AttachedDocumentController extends BaseController implements Initializable {

    @FXML
    private HBox seccionIdentificacion;

    @FXML
    private HBox seccionComprobante;

    @FXML
    private HBox seccionReporte;

    @FXML
    private ListView<String> listaIdentificacion;

    @FXML
    private ListView<String> listaComprobante;

    @FXML
    private ListView<String> listaReporte;

    private final AttachedDocumentService attachedDocumentService;
    private final UUID clienteId = UUID.randomUUID();

    private String tipoSolicitud;


    public AttachedDocumentController(){
        this.attachedDocumentService = ServiceFactory.getAttachedDocumentService();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        tipoSolicitud = "CREDITO";
        configurarSeccionesPorSolicitud();
    }

    private void configurarSeccionesPorSolicitud(){
        boolean esCredito = "Credito".equalsIgnoreCase(tipoSolicitud);
        seccionIdentificacion.setVisible(true);
        seccionComprobante.setVisible(esCredito);
        seccionReporte.setVisible(esCredito);
    }



    @FXML
    private void onSubirIdentifiacion(){
        subirDocumento(DocumentType.IDENTIFICACION, listaIdentificacion);
    }

    @FXML
    private void onSubirComprobante(){
        subirDocumento(DocumentType.COMPROBANTE_INGRESOS, listaComprobante);
    }

    @FXML
    private void onSubirReporte(){
        subirDocumento(DocumentType.REPORTE_CENTRAL_RIESGO, listaReporte);
    }

    private void subirDocumento(DocumentType type, ListView<String> lista){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar "+ type.name());
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF", "*.pdf"),
                new FileChooser.ExtensionFilter("Imagenes JPG/PNG ", "*.jpg", "*.png")
        );
        File archivo = fileChooser.showOpenDialog(null);
        if(archivo != null){
            try {
                AttachedDocumentDto resultado = attachedDocumentService.uploadDocument(clienteId, type, archivo);
                lista.getItems().add(resultado.getDocumentType() + " - " + archivo.getName());
            } catch (Exception e) {
                mostrarAlerta("Error al subir el documento: " + e.getMessage());
            }

        }
    }

    private void mostrarAlerta(String mensaje){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
