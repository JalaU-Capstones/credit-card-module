package org.jala.university.domain.entity;

public final class UserAccount {

    private String nombre;
    private String email;

    public UserAccount(String nombre, String email) {
        this.nombre = nombre;
        this.email = email;
    }

    public String getNombre() {
        return nombre;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setNombre(String nombre) {
       this.nombre = nombre;
    }
}
