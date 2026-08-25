package com.agenda;

import com.agenda.dao.PersonaDAO;
import com.agenda.model.Direccion;
import com.agenda.model.Persona;
import com.agenda.model.Telefono;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.stream.Collectors;

public class MainApp extends Application {
    private final PersonaDAO personaDAO = new PersonaDAO();
    private TableView<Persona> table = new TableView<>();
    private Persona personaSeleccionada = null;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestión de Agenda (Relación N:M Direcciones) - MariaDB & JavaFX");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre");

        TextField txtDirecciones = new TextField();
        txtDirecciones.setPromptText("Direcciones (separadas por coma)");

        TextField txtTelefonos = new TextField();
        txtTelefonos.setPromptText("Teléfonos (separados por coma)");

        TextField txtBuscar = new TextField();
        txtBuscar.setPromptText("🔍 Buscar por nombre, dirección o teléfono...");

        Button btnGuardar = new Button("Guardar / Actualizar");
        Button btnLimpiar = new Button("Limpiar Campos");
        Button btnEliminar = new Button("Eliminar Seleccionado");

        TableColumn<Persona, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Persona, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<Persona, String> colDirecciones = new TableColumn<>("Direcciones");
        colDirecciones.setCellValueFactory(cell -> {
            String dirs = cell.getValue().getDirecciones().stream()
                    .map(Direccion::getCalle)
                    .collect(Collectors.joining("; "));
            return new SimpleStringProperty(dirs);
        });

        TableColumn<Persona, String> colTelefonos = new TableColumn<>("Teléfonos");
        colTelefonos.setCellValueFactory(cell -> {
            String tels = cell.getValue().getTelefonos().stream()
                    .map(Telefono::getTelefono)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(tels);
        });

        table.getColumns().addAll(colId, colNombre, colDirecciones, colTelefonos);
        cargarDatos();

        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                cargarDatos();
            } else {
                table.setItems(FXCollections.observableArrayList(personaDAO.buscar(newValue.trim())));
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                personaSeleccionada = newVal;
                txtNombre.setText(newVal.getNombre());
                txtDirecciones.setText(newVal.getDirecciones().stream()
                        .map(Direccion::getCalle)
                        .collect(Collectors.joining(", ")));
                txtTelefonos.setText(newVal.getTelefonos().stream()
                        .map(Telefono::getTelefono)
                        .collect(Collectors.joining(", ")));
            }
        });

        btnGuardar.setOnAction(e -> {
            if (txtNombre.getText().trim().isEmpty()) {
                mostrarAlerta("Error", "El nombre es obligatorio.");
                return;
            }

            if (personaSeleccionada == null) {
                Persona p = new Persona(txtNombre.getText());
                agregarDireccionesDesdeTexto(p, txtDirecciones.getText());
                agregarTelefonosDesdeTexto(p, txtTelefonos.getText());
                personaDAO.guardar(p);
            } else {
                personaSeleccionada.setNombre(txtNombre.getText());
                personaSeleccionada.getDirecciones().clear();
                personaSeleccionada.getTelefonos().clear();
                agregarDireccionesDesdeTexto(personaSeleccionada, txtDirecciones.getText());
                agregarTelefonosDesdeTexto(personaSeleccionada, txtTelefonos.getText());
                personaDAO.actualizar(personaSeleccionada);
            }

            limpiarCampos(txtNombre, txtDirecciones, txtTelefonos);
            cargarDatos();
        });

        btnEliminar.setOnAction(e -> {
            Persona seleccionada = table.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                personaDAO.eliminar(seleccionada.getId());
                limpiarCampos(txtNombre, txtDirecciones, txtTelefonos);
                cargarDatos();
            } else {
                mostrarAlerta("Atención", "Selecciona una persona para eliminar.");
            }
        });

        btnLimpiar.setOnAction(e -> limpiarCampos(txtNombre, txtDirecciones, txtTelefonos));

        VBox layoutForm = new VBox(10,
                new Label("Datos de Persona:"),
                txtNombre, txtDirecciones, txtTelefonos,
                new HBox(10, btnGuardar, btnLimpiar),
                btnEliminar
        );
        layoutForm.setPadding(new Insets(10));
        layoutForm.setPrefWidth(260);

        VBox layoutTabla = new VBox(10, txtBuscar, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox mainLayout = new HBox(15, layoutForm, layoutTabla);
        mainLayout.setPadding(new Insets(15));
        HBox.setHgrow(layoutTabla, Priority.ALWAYS);

        Scene scene = new Scene(mainLayout, 900, 480);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void agregarDireccionesDesdeTexto(Persona persona, String texto) {
        if (texto != null && !texto.trim().isEmpty()) {
            for (String dir : texto.split(",")) {
                if (!dir.trim().isEmpty()) {
                    persona.getDirecciones().add(new Direccion(dir.trim()));
                }
            }
        }
    }

    private void agregarTelefonosDesdeTexto(Persona persona, String texto) {
        if (texto != null && !texto.trim().isEmpty()) {
            for (String tel : texto.split(",")) {
                if (!tel.trim().isEmpty()) {
                    persona.getTelefonos().add(new Telefono(tel.trim()));
                }
            }
        }
    }

    private void limpiarCampos(TextField txtNombre, TextField txtDirecciones, TextField txtTelefonos) {
        txtNombre.clear();
        txtDirecciones.clear();
        txtTelefonos.clear();
        personaSeleccionada = null;
        table.getSelectionModel().clearSelection();
    }

    private void cargarDatos() {
        table.setItems(FXCollections.observableArrayList(personaDAO.listarTodas()));
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
