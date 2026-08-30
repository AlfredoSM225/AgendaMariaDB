package com.agenda;

import com.agenda.model.Direccion;
import com.agenda.model.Telefono;

import java.util.ArrayList;
import java.util.List;

public class ConvertidorAgenda {

    public static List<Direccion> parsearDirecciones(String texto) {
        List<Direccion> lista = new ArrayList<>();
        if (texto != null && !texto.trim().isEmpty()) {
            for (String dir : texto.split(",")) {
                if (!dir.trim().isEmpty()) {
                    lista.add(new Direccion(dir.trim()));
                }
            }
        }
        return lista;
    }

    public static List<Telefono> parsearTelefonos(String texto) {
        List<Telefono> lista = new ArrayList<>();
        if (texto != null && !texto.trim().isEmpty()) {
            for (String tel : texto.split(",")) {
                if (!tel.trim().isEmpty()) {
                    lista.add(new Telefono(tel.trim()));
                }
            }
        }
        return lista;
    }
}
