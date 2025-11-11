package org.jala.university.presentation.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.springframework.stereotype.Controller;

@Controller
public final class CreditOfficerViewController {

    @FXML
    private TableView<CreditCardApplication> applicationsTable;

    @FXML
    private TableColumn<CreditCardApplication, String> fullNameColumn;

    @FXML
    private TableColumn<CreditCardApplication, String> statusColumn;

    @FXML
    private TableColumn<CreditCardApplication, String> requestNumberColumn;

    @FXML
    private Button approveButton;

    @FXML
    private Button rejectButton;

    private final CreditCardApplicationDAO dao;

    public CreditOfficerViewController(CreditCardApplicationDAO dao) {
        this.dao = dao;
    }

    @FXML
    public void initialize() {
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        requestNumberColumn.setCellValueFactory(new PropertyValueFactory<>("requestNumber"));

        loadApplications();
    }

    private void loadApplications() {
        ObservableList<CreditCardApplication> data =
                FXCollections.observableArrayList(dao.findAllSentApplications());
        applicationsTable.setItems(data);
    }

    @FXML
    private void onApproveApplication() {
        CreditCardApplication selected = applicationsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            dao.updateApplicationStatus(selected.getRequestId(), "APPROVED");
            loadApplications();
        }
    }

    @FXML
    private void onRejectApplication() {
        CreditCardApplication selected = applicationsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            dao.updateApplicationStatus(selected.getRequestId(), "REJECTED");
            loadApplications();
        }
    }
}
