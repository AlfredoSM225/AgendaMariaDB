package com.agenda;

import com.agenda.dao.PersonaDAO;
import com.agenda.model.Direccion;
import com.agenda.model.Persona;
import com.agenda.model.Telefono;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PersonaDAOTest {

    private static PersonaDAO personaDAO;
    private static int idGenerado;

    @BeforeAll
    static void setUp() {
        personaDAO = new PersonaDAO();
    }

    @Test
    @Order(1)
    @DisplayName("Prueba de Integración: Crear Persona con Direcciones y Teléfonos")
    void testGuardar() {
        Persona p = new Persona("Persona Pruebas JUnit");
        p.getDirecciones().add(new Direccion("Calle Test 123"));
        p.getDirecciones().add(new Direccion("Av. Secundaria 456"));
        p.getTelefonos().add(new Telefono("111-222333"));
        p.getTelefonos().add(new Telefono("444-555666"));

        boolean resultado = personaDAO.guardar(p);
        assertTrue(resultado, "La persona debe guardarse correctamente en MariaDB.");
        assertTrue(p.getId() > 0, "El ID retornado debe ser mayor a 0.");

        idGenerado = p.getId();
    }

    @Test
    @Order(2)
    @DisplayName("Prueba de Unidad: Listar Personas desde la BD")
    void testListarTodas() {
        List<Persona> personas = personaDAO.listarTodas();
        assertNotNull(personas, "La lista devuelta no debe ser nula.");
        assertFalse(personas.isEmpty(), "Debe haber al menos un registro en la BD.");
    }

    @Test
    @Order(3)
    @DisplayName("Prueba de Integración: Actualizar Persona")
    void testActualizar() {
        Persona p = new Persona(idGenerado, "Persona Modificada");
        p.getDirecciones().add(new Direccion("Nueva Direccion 789"));
        p.getTelefonos().add(new Telefono("999-000000"));

        boolean actualizado = personaDAO.actualizar(p);
        assertTrue(actualizado, "El registro debe ser actualizado correctamente.");
    }

    @Test
    @Order(4)
    @DisplayName("Prueba de Integración: Eliminar Persona")
    void testEliminar() {
        boolean eliminado = personaDAO.eliminar(idGenerado);
        assertTrue(eliminado, "La persona debe ser eliminada de MariaDB.");
    }
}
