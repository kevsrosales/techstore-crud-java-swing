package com.techstore.logica;

import com.techstore.persistencia.ControladoraPersistencia;
import java.util.List;

public class Controladora {
    ControladoraPersistencia controlPersis = new ControladoraPersistencia();
    
    public void crearMarca(Marca marca){
        controlPersis.crearMarca(marca);
    }
    
    public void crearTel(Telefono tel){
        controlPersis.crearTel(tel);
    }

    public void crearCompuradora(Computadora compu) {
        controlPersis.crearCompu(compu);
    }

    public List<Marca> traerMarcas() {
        return controlPersis.traerMarcas();
    }

    public List<Computadora> traerCompu() {
        return controlPersis.traerCompu();
    }

    public List<Telefono> traerTel() {
        return controlPersis.traerTel();
    }

    public void eliminarDispositivo(int idDispo) {
        controlPersis.eliminarDispositivo(idDispo);
    }

    public Dispositivo traerDispo(int id) {
        return controlPersis.traerDispo(id);
    }

    public Computadora traerCompu(int idDispo) {
        return controlPersis.traerCompu(idDispo);
    }

    public Telefono traerTel(int idDispo) {
        return controlPersis.traerTel(idDispo);
    }

    public void editarDispositivo(Dispositivo dispo) {
        controlPersis.editarDispositivo(dispo);
    }

    public void editarCompu(Computadora compu) {
        controlPersis.editarCompu(compu);
    }

    public void editarTel(Telefono tel) {
        controlPersis.editarTel(tel);
    }
}
