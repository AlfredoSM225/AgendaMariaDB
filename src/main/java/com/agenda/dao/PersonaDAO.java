package com.agenda.dao;

import com.agenda.db.DatabaseConnection;
import com.agenda.model.Persona;
import com.agenda.model.Telefono;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    //Guardar Persona con sus Teléfonos
    public boolean guardar(Persona persona) {
        String sqlPersona = "INSERT INTO Personas (nombre, direccion) VALUES (?, ?)";
        String sqlTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Inicio de transacción

            try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, persona.getNombre());
                pstmt.setString(2, persona.getDireccion());
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int personaId = rs.getInt(1);
                    persona.setId(personaId);

                    try (PreparedStatement pstmtTel = conn.prepareStatement(sqlTelefono)) {
                        for (Telefono t : persona.getTelefonos()) {
                            pstmtTel.setInt(1, personaId);
                            pstmtTel.setString(2, t.getTelefono());
                            pstmtTel.addBatch();
                        }
                        pstmtTel.executeBatch();
                    }
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //Listar todas las Personas con sus Teléfonos
    public List<Persona> listarTodas() {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT * FROM Personas";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion"));
                p.setTelefonos(obtenerTelefonosPorPersona(p.getId()));
                personas.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return personas;
    }

    private List<Telefono> obtenerTelefonosPorPersona(int personaId) {
        List<Telefono> telefonos = new ArrayList<>();
        String sql = "SELECT * FROM Telefonos WHERE personaId = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                telefonos.add(new Telefono(rs.getInt("id"), rs.getInt("personaId"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return telefonos;
    }

    //Actualizar datos de Persona y sus Teléfonos
    public boolean actualizar(Persona persona) {
        String sqlPersona = "UPDATE Personas SET nombre = ?, direccion = ? WHERE id = ?";
        String sqlDeleteTel = "DELETE FROM Telefonos WHERE personaId = ?";
        String sqlInsertTel = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtP = conn.prepareStatement(sqlPersona)) {
                pstmtP.setString(1, persona.getNombre());
                pstmtP.setString(2, persona.getDireccion());
                pstmtP.setInt(3, persona.getId());
                pstmtP.executeUpdate();

                // Reemplazamos teléfonos existentes por los nuevos
                try (PreparedStatement pstmtDel = conn.prepareStatement(sqlDeleteTel)) {
                    pstmtDel.setInt(1, persona.getId());
                    pstmtDel.executeUpdate();
                }

                try (PreparedStatement pstmtIns = conn.prepareStatement(sqlInsertTel)) {
                    for (Telefono t : persona.getTelefonos()) {
                        pstmtIns.setInt(1, persona.getId());
                        pstmtIns.setString(2, t.getTelefono());
                        pstmtIns.addBatch();
                    }
                    pstmtIns.executeBatch();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //Eliminar Persona por ID (los teléfonos se eliminan solos por ON DELETE CASCADE)
    public boolean eliminar(int id) {
        String sql = "DELETE FROM Personas WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //Filtrar personas por nombre, dirección o teléfono
    public List<Persona> buscar(String criterio) {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT DISTINCT p.* FROM Personas p " +
                "LEFT JOIN Telefonos t ON p.id = t.personaId " +
                "WHERE p.nombre LIKE ? OR p.direccion LIKE ? OR t.telefono LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String patron = "%" + criterio + "%";
            pstmt.setString(1, patron);
            pstmt.setString(2, patron);
            pstmt.setString(3, patron);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion"));
                p.setTelefonos(obtenerTelefonosPorPersona(p.getId()));
                personas.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return personas;
    }
}
