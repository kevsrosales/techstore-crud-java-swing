package com.techstore.persistencia;

import java.io.Serializable;
import javax.persistence.Query;
import javax.persistence.EntityNotFoundException;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import com.techstore.logica.Dispositivo;
import com.techstore.logica.Marca;
import com.techstore.persistencia.exceptions.NonexistentEntityException;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

public class MarcaJpaController implements Serializable {

    public MarcaJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public MarcaJpaController() {
    }
    
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Marca marca) {
        if (marca.getListaDispositivos() == null) {
            marca.setListaDispositivos(new ArrayList<Dispositivo>());
        }
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            List<Dispositivo> attachedListaDispositivos = new ArrayList<Dispositivo>();
            for (Dispositivo listaDispositivosDispositivoToAttach : marca.getListaDispositivos()) {
                listaDispositivosDispositivoToAttach = em.getReference(listaDispositivosDispositivoToAttach.getClass(), listaDispositivosDispositivoToAttach.getIdDispositivo());
                attachedListaDispositivos.add(listaDispositivosDispositivoToAttach);
            }
            marca.setListaDispositivos(attachedListaDispositivos);
            em.persist(marca);
            for (Dispositivo listaDispositivosDispositivo : marca.getListaDispositivos()) {
                Marca oldUnaMarcaOfListaDispositivosDispositivo = listaDispositivosDispositivo.getUnaMarca();
                listaDispositivosDispositivo.setUnaMarca(marca);
                listaDispositivosDispositivo = em.merge(listaDispositivosDispositivo);
                if (oldUnaMarcaOfListaDispositivosDispositivo != null) {
                    oldUnaMarcaOfListaDispositivosDispositivo.getListaDispositivos().remove(listaDispositivosDispositivo);
                    oldUnaMarcaOfListaDispositivosDispositivo = em.merge(oldUnaMarcaOfListaDispositivosDispositivo);
                }
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Marca marca) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Marca persistentMarca = em.find(Marca.class, marca.getIdMarca());
            List<Dispositivo> listaDispositivosOld = persistentMarca.getListaDispositivos();
            List<Dispositivo> listaDispositivosNew = marca.getListaDispositivos();
            List<Dispositivo> attachedListaDispositivosNew = new ArrayList<Dispositivo>();
            for (Dispositivo listaDispositivosNewDispositivoToAttach : listaDispositivosNew) {
                listaDispositivosNewDispositivoToAttach = em.getReference(listaDispositivosNewDispositivoToAttach.getClass(), listaDispositivosNewDispositivoToAttach.getIdDispositivo());
                attachedListaDispositivosNew.add(listaDispositivosNewDispositivoToAttach);
            }
            listaDispositivosNew = attachedListaDispositivosNew;
            marca.setListaDispositivos(listaDispositivosNew);
            marca = em.merge(marca);
            for (Dispositivo listaDispositivosOldDispositivo : listaDispositivosOld) {
                if (!listaDispositivosNew.contains(listaDispositivosOldDispositivo)) {
                    listaDispositivosOldDispositivo.setUnaMarca(null);
                    listaDispositivosOldDispositivo = em.merge(listaDispositivosOldDispositivo);
                }
            }
            for (Dispositivo listaDispositivosNewDispositivo : listaDispositivosNew) {
                if (!listaDispositivosOld.contains(listaDispositivosNewDispositivo)) {
                    Marca oldUnaMarcaOfListaDispositivosNewDispositivo = listaDispositivosNewDispositivo.getUnaMarca();
                    listaDispositivosNewDispositivo.setUnaMarca(marca);
                    listaDispositivosNewDispositivo = em.merge(listaDispositivosNewDispositivo);
                    if (oldUnaMarcaOfListaDispositivosNewDispositivo != null && !oldUnaMarcaOfListaDispositivosNewDispositivo.equals(marca)) {
                        oldUnaMarcaOfListaDispositivosNewDispositivo.getListaDispositivos().remove(listaDispositivosNewDispositivo);
                        oldUnaMarcaOfListaDispositivosNewDispositivo = em.merge(oldUnaMarcaOfListaDispositivosNewDispositivo);
                    }
                }
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                int id = marca.getIdMarca();
                if (findMarca(id) == null) {
                    throw new NonexistentEntityException("The marca with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void destroy(int id) throws NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Marca marca;
            try {
                marca = em.getReference(Marca.class, id);
                marca.getIdMarca();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The marca with id " + id + " no longer exists.", enfe);
            }
            List<Dispositivo> listaDispositivos = marca.getListaDispositivos();
            for (Dispositivo listaDispositivosDispositivo : listaDispositivos) {
                listaDispositivosDispositivo.setUnaMarca(null);
                listaDispositivosDispositivo = em.merge(listaDispositivosDispositivo);
            }
            em.remove(marca);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Marca> findMarcaEntities() {
        return findMarcaEntities(true, -1, -1);
    }

    public List<Marca> findMarcaEntities(int maxResults, int firstResult) {
        return findMarcaEntities(false, maxResults, firstResult);
    }

    private List<Marca> findMarcaEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Marca.class));
            Query q = em.createQuery(cq);
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public Marca findMarca(int id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Marca.class, id);
        } finally {
            em.close();
        }
    }

    public int getMarcaCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Marca> rt = cq.from(Marca.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
