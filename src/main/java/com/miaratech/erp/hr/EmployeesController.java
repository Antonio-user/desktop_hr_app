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

public class EmployeesController {
    @FXML private TableView<Employee> table;
    @FXML private TableColumn<Employee, Integer> colId;
    @FXML private TableColumn<Employee, String> colFirstName;
    @FXML private TableColumn<Employee, String> colLastName;
    @FXML private TableColumn<Employee, String> colPosition;
    @FXML private TableColumn<Employee, String> colContract;
    @FXML private TableColumn<Employee, LocalDate> colHireDate;
    @FXML private TableColumn<Employee, String> colStatus;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button delBtn;

    private final EmployeeDao dao = new EmployeeDao();
    private final ObservableList<Employee> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colPosition.setCellValueFactory(new PropertyValueFactory<>("position"));
        colContract.setCellValueFactory(new PropertyValueFactory<>("contractType"));
        colHireDate.setCellValueFactory(new PropertyValueFactory<>("hireDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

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
            showError("Erreur lors du chargement des employés: " + ex.getMessage());
        }
    }

    private void onAdd() {
        Employee e = new Employee();
        if (showFormDialog("Nouvel employé", e)) {
            try {
                if (e.getStatus() == null || e.getStatus().isBlank()) e.setStatus("active");
                dao.save(e);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur lors de l'ajout: " + ex.getMessage());
            }
        }
    }

    private void onEdit() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Veuillez sélectionner un employé.");
            return;
        }
        Employee copy = copyOf(selected);
        if (showFormDialog("Modifier l'employé", copy)) {
            try {
                copy.setId(selected.getId());
                dao.update(copy);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur lors de la modification: " + ex.getMessage());
            }
        }
    }

    private void onDelete() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Veuillez sélectionner un employé.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer l'employé " + selected.getFullName() + " ?");
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                dao.delete(selected.getId());
                refresh();
            } catch (SQLException ex) {
                showError("Erreur lors de la suppression: " + ex.getMessage());
            }
        }
    }

    private boolean showFormDialog(String title, Employee e) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        TextField firstName = new TextField(e.getFirstName());
        TextField lastName = new TextField(e.getLastName());
        TextField position = new TextField(e.getPosition());
        TextField contract = new TextField(e.getContractType());
        DatePicker hireDate = new DatePicker(e.getHireDate());
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("active", "inactive"));
        status.setValue(e.getStatus() != null ? e.getStatus() : "active");

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);
        gp.addRow(0, new Label("Prénom"), firstName);
        gp.addRow(1, new Label("Nom"), lastName);
        gp.addRow(2, new Label("Poste"), position);
        gp.addRow(3, new Label("Contrat"), contract);
        gp.addRow(4, new Label("Embauche"), hireDate);
        gp.addRow(5, new Label("Statut"), status);

        dialog.getDialogPane().setContent(gp);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (firstName.getText().isBlank() || lastName.getText().isBlank()) {
                showInfo("Prénom et Nom sont requis.");
                return false;
            }
            e.setFirstName(firstName.getText().trim());
            e.setLastName(lastName.getText().trim());
            e.setPosition(position.getText().trim());
            e.setContractType(contract.getText().trim());
            e.setHireDate(hireDate.getValue());
            e.setStatus(status.getValue());
            return true;
        }
        return false;
    }

    private Employee copyOf(Employee s) {
        Employee e = new Employee();
        e.setFirstName(s.getFirstName());
        e.setLastName(s.getLastName());
        e.setPosition(s.getPosition());
        e.setContractType(s.getContractType());
        e.setHireDate(s.getHireDate());
        e.setStatus(s.getStatus());
        return e;
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void showInfo(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
}
