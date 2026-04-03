package com.techstore.persistencia;

import com.techstore.logica.Computadora;
import com.techstore.logica.Dispositivo;
import com.techstore.logica.Marca;
import com.techstore.logica.Telefono;
import java.util.List;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class ControladoraPersistencia {
    MarcaJpaController marcaJpa;
    DispositivoJpaController dispoJpa;
    ComputadoraJpaController compuJpa;
    TelefonoJpaController telJpa;
    EntityManagerFactory emf;
    
    public ControladoraPersistencia(){
        emf = Persistence.createEntityManagerFactory("TechStorePU");
        
        marcaJpa = new MarcaJpaController(emf);
        dispoJpa = new DispositivoJpaController(emf);
        telJpa = new TelefonoJpaController(emf);
        compuJpa = new ComputadoraJpaController(emf);
    }
    
    public void crearMarca(Marca marca){
        marcaJpa.create(marca);
    }
    
    public void crearTel(Telefono tel){
        telJpa.create(tel);
    }

    public void crearCompu(Computadora compu) {
        compuJpa.create(compu);
    }

    public List<Marca> traerMarcas() {
        return marcaJpa.findMarcaEntities();
    }

    public List<Computadora> traerCompu() {
        return compuJpa.findComputadoraEntities();
    }

    public List<Telefono> traerTel() {
        return telJpa.findTelefonoEntities();
    }

    public void eliminarDispositivo(int idDispo) {
        try {
            dispoJpa.destroy(idDispo);
        } catch (Exception ex) {
            System.out.println("Error al intentar eliminar el dispositivo: " + ex.getMessage());
        }
    }

    public Dispositivo traerDispo(int id) {
        return dispoJpa.findDispositivo(id);
    }

    public Computadora traerCompu(int idDispo) {
        return compuJpa.findComputadora(idDispo);
    }

    public Telefono traerTel(int idDispo) {
        return telJpa.findTelefono(idDispo);
    }

    public void editarDispositivo(Dispositivo dispo) {
        try {
            dispoJpa.edit(dispo);
        } catch (Exception ex) {
            System.out.println("Hubo un error al intentar editar el dispositivo");
        }
    }

    public void editarCompu(Computadora compu) {
        try {
            compuJpa.edit(compu);
        } catch (Exception ex) {
            System.out.println("Hubo un eror al intentar editar la pc");
        }
    }

    public void editarTel(Telefono tel) {
        try {
            telJpa.edit(tel);
        } catch (Exception ex) {
            System.out.println("Hubo un error al intentar editar el celular");
        }
    }
}
