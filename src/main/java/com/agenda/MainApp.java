package com.agenda;

import com.agenda.dao.IPersonaDAO;
import com.agenda.dao.PersonaDAO;
import com.agenda.ventana.AgendaVentanaGrafica;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        IPersonaDAO personaDAO = new PersonaDAO();
        AgendaVentanaGrafica ventanaGrafica = new AgendaVentanaGrafica(personaDAO);

        Scene scene = new Scene(ventanaGrafica.getView(), 900, 480);

        primaryStage.setTitle("Gestión de Agenda - MariaDB & JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}