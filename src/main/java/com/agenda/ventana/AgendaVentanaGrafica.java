package com.agenda.ventana;

import com.agenda.dao.IPersonaDAO;
import com.agenda.ConvertidorAgenda;
import com.agenda.model.Direccion;
import com.agenda.model.Persona;
import com.agenda.model.Telefono;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.stream.Collectors;

public class AgendaVentanaGrafica {

    private final IPersonaDAO personaDAO;
    private final TableView<Persona> table = new TableView<>();
    private Persona personaSeleccionada = null;

    public AgendaVentanaGrafica(IPersonaDAO personaDAO) {
        this.personaDAO = personaDAO;
    }

    public Parent getView() {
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

        table.getColumns().clear();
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
                p.setDirecciones(ConvertidorAgenda.parsearDirecciones(txtDirecciones.getText()));
                p.setTelefonos(ConvertidorAgenda.parsearTelefonos(txtTelefonos.getText()));
                personaDAO.guardar(p);
            } else {
                personaSeleccionada.setNombre(txtNombre.getText());
                personaSeleccionada.setDirecciones(ConvertidorAgenda.parsearDirecciones(txtDirecciones.getText()));
                personaSeleccionada.setTelefonos(ConvertidorAgenda.parsearTelefonos(txtTelefonos.getText()));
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

        return mainLayout;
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
}
