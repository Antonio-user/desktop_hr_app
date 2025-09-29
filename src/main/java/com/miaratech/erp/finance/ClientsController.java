package com.miaratech.erp.finance;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.util.Optional;

public class ClientsController {
    @FXML private TableView<Client> table;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colName;
    @FXML private TableColumn<Client, String> colContact;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button delBtn;

    private final ClientDao dao = new ClientDao();
    private final ObservableList<Client> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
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
            showError("Erreur chargement clients: " + ex.getMessage());
        }
    }

    private void onAdd() {
        Client c = new Client();
        if (showForm("Nouveau client", c)) {
            try {
                dao.save(c);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur ajout: " + ex.getMessage());
            }
        }
    }

    private void onEdit() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez un client.");
            return;
        }
        Client c = copyOf(selected);
        if (showForm("Modifier le client", c)) {
            try {
                c.setId(selected.getId());
                dao.update(c);
                refresh();
            } catch (SQLException ex) {
                showError("Erreur modification: " + ex.getMessage());
            }
        }
    }

    private void onDelete() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez un client.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer '" + selected.getName() + "' ?", ButtonType.OK, ButtonType.CANCEL);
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

    private boolean showForm(String title, Client c) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(null);

        TextField name = new TextField(c.getName());
        TextField contact = new TextField(c.getContact());
        TextField email = new TextField(c.getEmail());
        TextField phone = new TextField(c.getPhone());

        GridPane gp = new GridPane();
        gp.setHgap(10);
        gp.setVgap(10);
        gp.addRow(0, new Label("Nom"), name);
        gp.addRow(1, new Label("Contact"), contact);
        gp.addRow(2, new Label("Email"), email);
        gp.addRow(3, new Label("Téléphone"), phone);

        dialog.getDialogPane().setContent(gp);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (name.getText() == null || name.getText().isBlank()) {
                showInfo("Le nom est requis.");
                return false;
            }
            c.setName(name.getText().trim());
            c.setContact(contact.getText());
            c.setEmail(email.getText());
            c.setPhone(phone.getText());
            return true;
        }
        return false;
    }

    private Client copyOf(Client original) {
        Client c = new Client();
        c.setName(original.getName());
        c.setContact(original.getContact());
        c.setEmail(original.getEmail());
        c.setPhone(original.getPhone());
        return c;
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
