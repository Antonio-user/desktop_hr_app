package com.miaratech.erp.productivity;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.util.Optional;

public class WorkLogsController {
    @FXML private TableView<WorkLog> table;
    @FXML private TableColumn<WorkLog, Integer> colId;
    @FXML private TableColumn<WorkLog, String> colTaskTitle;
    @FXML private TableColumn<WorkLog, String> colEmployeeName;
    @FXML private TableColumn<WorkLog, Double> colHours;
    @FXML private TableColumn<WorkLog, String> colWorkDate;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button delBtn;

    private final WorkLogDao dao = new WorkLogDao();
    private final ObservableList<WorkLog> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTaskTitle.setCellValueFactory(new PropertyValueFactory<>("taskTitle"));
        colEmployeeName.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colHours.setCellValueFactory(new PropertyValueFactory<>("hours"));
        colWorkDate.setCellValueFactory(new PropertyValueFactory<>("workDate"));
        table.setItems(data);

        addBtn.setOnAction(e -> onAdd());
        editBtn.setOnAction(e -> onEdit());
        delBtn.setOnAction(e -> onDelete());

        refresh();
    }

    private void refresh() {
        try {
            data.setAll(dao.findAll());
        } catch (SQLException ex) {
            showError("Erreur chargement logs: " + ex.getMessage());
        }
    }

    private void onAdd() {
        WorkLog w = new WorkLog();
        if (showForm("Nouveau log", w)) {
            try {
                dao.save(w);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur ajout: " + ex.getMessage());
            }
        }
    }

    private void onEdit() {
        WorkLog selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez un log.");
            return;
        }
        WorkLog w = copyOf(selected);
        if (showForm("Modifier le log", w)) {
            try {
                w.setId(selected.getId());
                dao.update(w);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur modification: " + ex.getMessage());
            }
        }
    }

    private void onDelete() {
        WorkLog selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez un log.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce log ?", ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                dao.delete(selected.getId());
                refresh();
            } catch (SQLException ex) {
                showError("Erreur suppression: " + ex.getMessage());
            }
        }
    }

    private boolean showForm(String title, WorkLog w) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ComboBox<String> taskCombo = new ComboBox<>();
        ComboBox<String> employeeCombo = new ComboBox<>();
        TextField hours = new TextField(String.valueOf(w.getHours()));
        DatePicker workDate = new DatePicker(w.getWorkDate());

        try {
            taskCombo.getItems().setAll(dao.findTaskTitles());
            employeeCombo.getItems().setAll(dao.findEmployeeNames());
            if (w.getTaskTitle() != null) taskCombo.setValue(w.getTaskTitle());
            if (w.getEmployeeName() != null) employeeCombo.setValue(w.getEmployeeName());
        } catch (SQLException ex) {
            showError("Erreur chargement: " + ex.getMessage());
        }

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);
        gp.addRow(0, new Label("Tâche"), taskCombo);
        gp.addRow(1, new Label("Employé"), employeeCombo);
        gp.addRow(2, new Label("Heures"), hours);
        gp.addRow(3, new Label("Date"), workDate);

        dialog.getDialogPane().setContent(gp);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (taskCombo.getValue() == null || employeeCombo.getValue() == null) {
                showInfo("Tâche et employé requis.");
                return false;
            }
            try {
                w.setTaskId(dao.findTaskIdByTitle(taskCombo.getValue()));
                w.setEmployeeId(dao.findEmployeeIdByName(employeeCombo.getValue()));
                w.setHours(Double.parseDouble(hours.getText()));
                w.setWorkDate(workDate.getValue());
                w.setTaskTitle(taskCombo.getValue());
                w.setEmployeeName(employeeCombo.getValue());
                return true;
            } catch (Exception ex) {
                showError("Erreur validation: " + ex.getMessage());
                return false;
            }
        }
        return false;
    }

    private WorkLog copyOf(WorkLog original) {
        WorkLog w = new WorkLog();
        w.setTaskTitle(original.getTaskTitle());
        w.setEmployeeName(original.getEmployeeName());
        w.setHours(original.getHours());
        w.setWorkDate(original.getWorkDate());
        return w;
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
