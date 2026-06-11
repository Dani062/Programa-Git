package com.proyecto1.prueba.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Aprendiz {

    @Id
    @Column
    private long idapr;

    @Column
    private String nombre;

    @Column
    private String apellido;

    @Column
    private String email;

    public long getIdapr() { return idapr; }
    public void setIdapr(long idapr) { this.idapr = idapr; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}