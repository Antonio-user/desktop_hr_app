package com.miaratech.erp.hr;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class LeavesController {
    @FXML private TableView<LeaveRequest> table;
    @FXML private TableColumn<LeaveRequest, Integer> colId;
    @FXML private TableColumn<LeaveRequest, String> colEmployee;
    @FXML private TableColumn<LeaveRequest, String> colType;
    @FXML private TableColumn<LeaveRequest, LocalDate> colStart;
    @FXML private TableColumn<LeaveRequest, LocalDate> colEnd;
    @FXML private TableColumn<LeaveRequest, String> colStatus;
    @FXML private Button addBtn;
    @FXML private Button approveBtn;
    @FXML private Button denyBtn;
    @FXML private Button delBtn;

    private final LeaveRequestDao dao = new LeaveRequestDao();
    private final ObservableList<LeaveRequest> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEmployee.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.setItems(data);

        addBtn.setOnAction(e -> onAdd());
        approveBtn.setOnAction(e -> onChangeStatus("approved"));
        denyBtn.setOnAction(e -> onChangeStatus("denied"));
        delBtn.setOnAction(e -> onDelete());

        refresh();
    }

    private void refresh() {
        try {
            data.setAll(dao.findAll());
        } catch (SQLException ex) {
            showError("Erreur lors du chargement des congés: " + ex.getMessage());
        }
    }

    private void onAdd() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle demande de congé");
        dialog.setHeaderText(null);

        ComboBox<Employee> employee = new ComboBox<>();
        employee.setCellFactory(cb -> new ListCell<>(){
            @Override protected void updateItem(Employee item, boolean empty){
                super.updateItem(item, empty);
                setText(empty || item==null ? null : item.getFullName());
            }
        });
        employee.setButtonCell(new ListCell<>(){ @Override protected void updateItem(Employee item, boolean empty){ super.updateItem(item, empty); setText(empty || item==null ? null : item.getFullName()); }});
        DatePicker start = new DatePicker();
        DatePicker end = new DatePicker();
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("CP", "RTT", "Maladie", "Autre"));
        type.setValue("CP");

        try {
            employee.getItems().setAll(dao.findEmployees());
        } catch (SQLException ex) {
            showError("Impossible de charger les employés: " + ex.getMessage());
        }

        GridPane gp = new GridPane();
        gp.setHgap(10); gp.setVgap(10);
        gp.addRow(0, new Label("Employé"), employee);
        gp.addRow(1, new Label("Type"), type);
        gp.addRow(2, new Label("Début"), start);
        gp.addRow(3, new Label("Fin"), end);

        dialog.getDialogPane().setContent(gp);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (employee.getValue()==null || start.getValue()==null || end.getValue()==null) {
                showInfo("Employé, dates de début et de fin sont requis.");
                return;
            }
            LeaveRequest lr = new LeaveRequest();
            lr.setEmployeeId(employee.getValue().getId());
            lr.setType(type.getValue());
            lr.setStartDate(start.getValue());
            lr.setEndDate(end.getValue());
            lr.setStatus("pending");
            try {
                dao.save(lr);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur lors de l'enregistrement: " + ex.getMessage());
            }
        }
    }

    private void onChangeStatus(String status) {
        LeaveRequest sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { showInfo("Veuillez sélectionner une demande."); return; }
        try {
            dao.updateStatus(sel.getId(), status);
            refresh();
        } catch (SQLException ex) {
            showError("Erreur: " + ex.getMessage());
        }
    }

    private void onDelete() {
        LeaveRequest sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { showInfo("Veuillez sélectionner une demande."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la demande ?", ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                dao.delete(sel.getId());
                refresh();
            } catch (SQLException ex) {
                showError("Erreur: " + ex.getMessage());
            }
        }
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void showInfo(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
}
