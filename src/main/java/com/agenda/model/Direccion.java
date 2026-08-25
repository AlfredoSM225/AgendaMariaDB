package com.agenda.model;

import java.util.Objects;

public class Direccion {
    private int id;
    private String calle;

    public Direccion(int id, String calle) {
        this.id = id;
        this.calle = calle;
    }

    public Direccion(String calle) {
        this.calle = calle;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }

    @Override
    public String toString() {
        return calle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Direccion direccion = (Direccion) o;
        return Objects.equals(calle.trim().toLowerCase(), direccion.calle.trim().toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(calle.trim().toLowerCase());
    }
}
