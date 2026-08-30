package com.agenda.dao;

import com.agenda.db.DatabaseConnection;
import com.agenda.model.Direccion;
import com.agenda.model.Persona;
import com.agenda.model.Telefono;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO implements IPersonaDAO {

    public boolean guardar(Persona persona) {
        String sqlPersona = "INSERT INTO Personas (nombre) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, persona.getNombre());
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int personaId = rs.getInt(1);
                    persona.setId(personaId);

                    vincularDirecciones(conn, personaId, persona.getDirecciones());
                    guardarTelefonos(conn, personaId, persona.getTelefonos());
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

    private void vincularDirecciones(Connection conn, int personaId, List<Direccion> direcciones) throws SQLException {
        String sqlBuscarDir = "SELECT id FROM Direcciones WHERE LOWER(calle) = LOWER(?)";
        String sqlInsDir = "INSERT INTO Direcciones (calle) VALUES (?)";
        String sqlRelacion = "INSERT INTO Persona_Direccion (personaId, direccionId) VALUES (?, ?)";

        for (Direccion dir : direcciones) {
            int dirId = -1;
            try (PreparedStatement pBuscar = conn.prepareStatement(sqlBuscarDir)) {
                pBuscar.setString(1, dir.getCalle().trim());
                ResultSet rs = pBuscar.executeQuery();
                if (rs.next()) {
                    dirId = rs.getInt("id");
                }
            }

            if (dirId == -1) {
                try (PreparedStatement pIns = conn.prepareStatement(sqlInsDir, Statement.RETURN_GENERATED_KEYS)) {
                    pIns.setString(1, dir.getCalle().trim());
                    pIns.executeUpdate();
                    ResultSet rsKey = pIns.getGeneratedKeys();
                    if (rsKey.next()) dirId = rsKey.getInt(1);
                }
            }

            try (PreparedStatement pRel = conn.prepareStatement(sqlRelacion)) {
                pRel.setInt(1, personaId);
                pRel.setInt(2, dirId);
                pRel.executeUpdate();
            }
        }
    }

    private void guardarTelefonos(Connection conn, int personaId, List<Telefono> telefonos) throws SQLException {
        String sqlTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        try (PreparedStatement pstmtTel = conn.prepareStatement(sqlTelefono)) {
            for (Telefono t : telefonos) {
                pstmtTel.setInt(1, personaId);
                pstmtTel.setString(2, t.getTelefono());
                pstmtTel.addBatch();
            }
            pstmtTel.executeBatch();
        }
    }

    public List<Persona> listarTodas() {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT * FROM Personas";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"));
                p.setDirecciones(obtenerDireccionesPorPersona(p.getId()));
                p.setTelefonos(obtenerTelefonosPorPersona(p.getId()));
                personas.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return personas;
    }

    public List<Persona> buscar(String criterio) {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT DISTINCT p.* FROM Personas p " +
                "LEFT JOIN Persona_Direccion pd ON p.id = pd.personaId " +
                "LEFT JOIN Direcciones d ON pd.direccionId = d.id " +
                "LEFT JOIN Telefonos t ON p.id = t.personaId " +
                "WHERE p.nombre LIKE ? OR d.calle LIKE ? OR t.telefono LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String patron = "%" + criterio + "%";
            pstmt.setString(1, patron);
            pstmt.setString(2, patron);
            pstmt.setString(3, patron);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"));
                p.setDirecciones(obtenerDireccionesPorPersona(p.getId()));
                p.setTelefonos(obtenerTelefonosPorPersona(p.getId()));
                personas.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return personas;
    }

    private List<Direccion> obtenerDireccionesPorPersona(int personaId) {
        List<Direccion> direcciones = new ArrayList<>();
        String sql = "SELECT d.* FROM Direcciones d " +
                "JOIN Persona_Direccion pd ON d.id = pd.direccionId " +
                "WHERE pd.personaId = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                direcciones.add(new Direccion(rs.getInt("id"), rs.getString("calle")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return direcciones;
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

    public boolean actualizar(Persona persona) {
        String sqlPersona = "UPDATE Personas SET nombre = ? WHERE id = ?";
        String sqlDelRel = "DELETE FROM Persona_Direccion WHERE personaId = ?";
        String sqlDelTel = "DELETE FROM Telefonos WHERE personaId = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmtP = conn.prepareStatement(sqlPersona)) {
                pstmtP.setString(1, persona.getNombre());
                pstmtP.setInt(2, persona.getId());
                pstmtP.executeUpdate();

                try (PreparedStatement pDelR = conn.prepareStatement(sqlDelRel)) {
                    pDelR.setInt(1, persona.getId());
                    pDelR.executeUpdate();
                }
                try (PreparedStatement pDelT = conn.prepareStatement(sqlDelTel)) {
                    pDelT.setInt(1, persona.getId());
                    pDelT.executeUpdate();
                }

                vincularDirecciones(conn, persona.getId(), persona.getDirecciones());
                guardarTelefonos(conn, persona.getId(), persona.getTelefonos());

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
}
