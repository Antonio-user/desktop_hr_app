package com.miaratech.erp.projects;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.GridPane;
import com.miaratech.erp.hr.Employee;

public class KanbanController {
    @FXML private ComboBox<Project> projectCombo;
    @FXML private ListView<Task> todoList;
    @FXML private ListView<Task> inProgressList;
    @FXML private ListView<Task> doneList;
    @FXML private Button addTaskBtn;

    private final TaskDao taskDao = new TaskDao();
    private final ObservableList<Task> todo = FXCollections.observableArrayList();
    private final ObservableList<Task> inProgress = FXCollections.observableArrayList();
    private final ObservableList<Task> done = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        todoList.setItems(todo);
        inProgressList.setItems(inProgress);
        doneList.setItems(done);
        todoList.setCellFactory(v -> new SimpleTaskCell());
        inProgressList.setCellFactory(v -> new SimpleTaskCell());
        doneList.setCellFactory(v -> new SimpleTaskCell());

        // Drag & Drop across columns
        enableDnD(todoList, "todo");
        enableDnD(inProgressList, "in_progress");
        enableDnD(doneList, "done");

        if (addTaskBtn != null) { addTaskBtn.setOnAction(e -> onAddTask()); }
        // Double-click to edit task
        setupEditOnDoubleClick(todoList);
        setupEditOnDoubleClick(inProgressList);
        setupEditOnDoubleClick(doneList);

        try {
            projectCombo.getItems().setAll(taskDao.findProjects());
            if (!projectCombo.getItems().isEmpty()) {
                projectCombo.getSelectionModel().selectFirst();
                projectCombo.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refresh());
                refresh();
            }
        } catch (Exception ex) {
            showError("Erreur projets: " + ex.getMessage());
        }
    }

    private void refresh() {
        Project p = projectCombo.getValue();
        if (p == null) return;
        try {
            todo.setAll(taskDao.findByProjectAndStatus(p.getId(), "todo"));
            inProgress.setAll(taskDao.findByProjectAndStatus(p.getId(), "in_progress"));
            done.setAll(taskDao.findByProjectAndStatus(p.getId(), "done"));
        } catch (Exception ex) {
            showError("Erreur tâches: " + ex.getMessage());
        }
    }

    private static class SimpleTaskCell extends ListCell<Task> {
        @Override protected void updateItem(Task item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? null : item.getTitle());
        }
    }

    private void onAddTask() {
        Project p = projectCombo.getValue();
        if (p == null) { showError("Sélectionnez un projet."); return; }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle tâche");
        dialog.setHeaderText(null);

        TextField title = new TextField();
        TextArea desc = new TextArea();
        desc.setPrefRowCount(3);
        ComboBox<Employee> assignee = new ComboBox<>();
        assignee.setCellFactory(cb -> new ListCell<>(){
            @Override protected void updateItem(Employee item, boolean empty){
                super.updateItem(item, empty);
                setText(empty || item==null ? null : item.getFullName());
            }
        });
        assignee.setButtonCell(new ListCell<>(){ @Override protected void updateItem(Employee item, boolean empty){ super.updateItem(item, empty); setText(empty || item==null ? null : item.getFullName()); }});
        DatePicker deadline = new DatePicker();
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("todo","in_progress","done"));
        status.setValue("todo");

        try { assignee.getItems().setAll(taskDao.findEmployees()); } catch (Exception ignored) {}

        GridPane gp = new GridPane(); gp.setHgap(10); gp.setVgap(10);
        gp.addRow(0, new Label("Titre"), title);
        gp.addRow(1, new Label("Description"), desc);
        gp.addRow(2, new Label("Assigné à"), assignee);
        gp.addRow(3, new Label("Deadline"), deadline);
        gp.addRow(4, new Label("Statut"), status);

        dialog.getDialogPane().setContent(gp);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        var res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (title.getText()==null || title.getText().isBlank()) { showError("Titre requis."); return; }
            Task t = new Task();
            t.setProjectId(p.getId());
            t.setTitle(title.getText().trim());
            t.setDescription(desc.getText());
            t.setAssigneeId(assignee.getValue()==null? null : assignee.getValue().getId());
            t.setStatus(status.getValue());
            t.setDeadline(deadline.getValue());
            try {
                taskDao.save(t);
                refresh();
            } catch (Exception ex) {
                showError("Erreur enregistrement: " + ex.getMessage());
            }
        }
    }

    private void enableDnD(ListView<Task> list, String targetStatus) {
        list.setOnDragDetected(e -> {
            Task sel = list.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            Dragboard db = list.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent cc = new ClipboardContent();
            cc.putString(String.valueOf(sel.getId()));
            db.setContent(cc);
            e.consume();
        });
        list.setOnDragOver((DragEvent e) -> {
            if (e.getGestureSource() != list && e.getDragboard().hasString()) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });
        list.setOnDragDropped(e -> {
            Dragboard db = e.getDragboard();
            boolean success = false;
            if (db.hasString()) {
                try {
                    int id = Integer.parseInt(db.getString());
                    // Update DB status
                    taskDao.updateStatus(id, targetStatus);
                    // Update UI lists
                    moveTaskBetweenLists(id, targetStatus);
                    success = true;
                } catch (Exception ex) {
                    showError("Erreur mise à jour: " + ex.getMessage());
                }
            }
            e.setDropCompleted(success);
            e.consume();
        });
    }

    private void moveTaskBetweenLists(int id, String status) {
        Task t = removeFromAll(id);
        if (t == null) { refresh(); return; }
        t.setStatus(status);
        switch (status) {
            case "todo" -> todo.add(0, t);
            case "in_progress" -> inProgress.add(0, t);
            case "done" -> done.add(0, t);
        }
    }

    private Task removeFromAll(int id) {
        java.util.List<javafx.scene.control.ListView<Task>> lists =
                java.util.Arrays.asList(todoList, inProgressList, doneList);
        for (javafx.scene.control.ListView<Task> l : lists) {
            for (Task t : l.getItems()) {
                if (t != null && t.getId() != null && t.getId() == id) {
                    l.getItems().remove(t);
                    return t;
                }
            }
        }
        return null;
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private void setupEditOnDoubleClick(ListView<Task> list) {
        list.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Task sel = list.getSelectionModel().getSelectedItem();
                if (sel != null) editTask(sel);
            }
        });
    }

    private void editTask(Task t) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier la tâche");
        dialog.setHeaderText(null);
        TextField title = new TextField(t.getTitle());
        TextArea desc = new TextArea(t.getDescription()); desc.setPrefRowCount(3);
        DatePicker deadline = new DatePicker(t.getDeadline());
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("todo","in_progress","done"));
        status.setValue(t.getStatus());
        GridPane gp = new GridPane(); gp.setHgap(10); gp.setVgap(10);
        gp.addRow(0, new Label("Titre"), title);
        gp.addRow(1, new Label("Description"), desc);
        gp.addRow(2, new Label("Deadline"), deadline);
        gp.addRow(3, new Label("Statut"), status);
        dialog.getDialogPane().setContent(gp);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        var res = dialog.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            if (title.getText()==null || title.getText().isBlank()) { showError("Titre requis."); return; }
            t.setTitle(title.getText().trim());
            t.setDescription(desc.getText());
            t.setDeadline(deadline.getValue());
            t.setStatus(status.getValue());
            try { taskDao.update(t); refresh(); } catch (Exception ex) { showError("Erreur mise à jour: " + ex.getMessage()); }
        }
    }
}
