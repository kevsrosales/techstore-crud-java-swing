package com.techstore.persistencia;

import com.techstore.logica.Dispositivo;
import java.io.Serializable;
import javax.persistence.Query;
import javax.persistence.EntityNotFoundException;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import com.techstore.logica.Marca;
import com.techstore.persistencia.exceptions.NonexistentEntityException;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

public class DispositivoJpaController implements Serializable {

    public DispositivoJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public DispositivoJpaController() {
    }
    
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Dispositivo dispositivo) {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Marca unaMarca = dispositivo.getUnaMarca();
            if (unaMarca != null) {
                unaMarca = em.getReference(unaMarca.getClass(), unaMarca.getIdMarca());
                dispositivo.setUnaMarca(unaMarca);
            }
            em.persist(dispositivo);
            if (unaMarca != null) {
                unaMarca.getListaDispositivos().add(dispositivo);
                unaMarca = em.merge(unaMarca);
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Dispositivo dispositivo) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Dispositivo persistentDispositivo = em.find(Dispositivo.class, dispositivo.getIdDispositivo());
            Marca unaMarcaOld = persistentDispositivo.getUnaMarca();
            Marca unaMarcaNew = dispositivo.getUnaMarca();
            if (unaMarcaNew != null) {
                unaMarcaNew = em.getReference(unaMarcaNew.getClass(), unaMarcaNew.getIdMarca());
                dispositivo.setUnaMarca(unaMarcaNew);
            }
            dispositivo = em.merge(dispositivo);
            if (unaMarcaOld != null && !unaMarcaOld.equals(unaMarcaNew)) {
                unaMarcaOld.getListaDispositivos().remove(dispositivo);
                unaMarcaOld = em.merge(unaMarcaOld);
            }
            if (unaMarcaNew != null && !unaMarcaNew.equals(unaMarcaOld)) {
                unaMarcaNew.getListaDispositivos().add(dispositivo);
                unaMarcaNew = em.merge(unaMarcaNew);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                int id = dispositivo.getIdDispositivo();
                if (findDispositivo(id) == null) {
                    throw new NonexistentEntityException("The dispositivo with id " + id + " no longer exists.");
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
            Dispositivo dispositivo;
            try {
                dispositivo = em.getReference(Dispositivo.class, id);
                dispositivo.getIdDispositivo();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The dispositivo with id " + id + " no longer exists.", enfe);
            }
            Marca unaMarca = dispositivo.getUnaMarca();
            if (unaMarca != null) {
                unaMarca.getListaDispositivos().remove(dispositivo);
                unaMarca = em.merge(unaMarca);
            }
            em.remove(dispositivo);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Dispositivo> findDispositivoEntities() {
        return findDispositivoEntities(true, -1, -1);
    }

    public List<Dispositivo> findDispositivoEntities(int maxResults, int firstResult) {
        return findDispositivoEntities(false, maxResults, firstResult);
    }

    private List<Dispositivo> findDispositivoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Dispositivo.class));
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

    public Dispositivo findDispositivo(int id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Dispositivo.class, id);
        } finally {
            em.close();
        }
    }

    public int getDispositivoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Dispositivo> rt = cq.from(Dispositivo.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
