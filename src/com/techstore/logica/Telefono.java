package com.techstore.logica;

import javax.persistence.Entity;

@Entity
public class Telefono extends Dispositivo{
    
    private String tieneTecladoFisico;
    private int megaPixelesCamara;

    public Telefono() {
    }
    
    public Telefono(String tieneTecladoFisico, int megaPixelesCamara, int idDispositivo, String modelo, double precio, Marca unaMarca) {
        super(idDispositivo, modelo, precio, unaMarca);
        this.tieneTecladoFisico = tieneTecladoFisico;
        this.megaPixelesCamara = megaPixelesCamara;
    }

    public String isTieneTecladoFisico() {
        return tieneTecladoFisico;
    }

    public void setTieneTecladoFisico(String tieneTecladoFisico) {
        this.tieneTecladoFisico = tieneTecladoFisico;
    }

    public int getMegaPixelesCamara() {
        return megaPixelesCamara;
    }

    public void setMegaPixelesCamara(int megaPixelesCamara) {
        this.megaPixelesCamara = megaPixelesCamara;
    }
    
}
