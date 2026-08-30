package com.agenda.dao;

import com.agenda.model.Persona;
import java.util.List;

public interface IPersonaDAO {
    boolean guardar(Persona persona);
    List<Persona> listarTodas();
    List<Persona> buscar(String criterio);
    boolean actualizar(Persona persona);
    boolean eliminar(int id);
}
