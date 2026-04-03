package com.techstore.logica;

import javax.persistence.Entity;

@Entity
public class Computadora extends Dispositivo{
    
    private int memoriaRam;
    private String procesador;

    public Computadora() {
    }

    public Computadora(int memoriaRam, String procesador, int idDispositivo, String modelo, double precio, Marca unaMarca) {
        super(idDispositivo, modelo, precio, unaMarca);
        this.memoriaRam = memoriaRam;
        this.procesador = procesador;
    }

    public int getMemoriaRam() {
        return memoriaRam;
    }

    public void setMemoriaRam(int memoriaRam) {
        this.memoriaRam = memoriaRam;
    }

    public String getProcesador() {
        return procesador;
    }

    public void setProcesador(String procesador) {
        this.procesador = procesador;
    }
    
}
