package com.techstore.persistencia;

import java.io.Serializable;
import javax.persistence.Query;
import javax.persistence.EntityNotFoundException;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import com.techstore.logica.Marca;
import com.techstore.logica.Telefono;
import com.techstore.persistencia.exceptions.NonexistentEntityException;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

public class TelefonoJpaController implements Serializable {

    public TelefonoJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public TelefonoJpaController() {
    }
    
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Telefono telefono) {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Marca unaMarca = telefono.getUnaMarca();
            if (unaMarca != null) {
                unaMarca = em.getReference(unaMarca.getClass(), unaMarca.getIdMarca());
                telefono.setUnaMarca(unaMarca);
            }
            em.persist(telefono);
            if (unaMarca != null) {
                unaMarca.getListaDispositivos().add(telefono);
                unaMarca = em.merge(unaMarca);
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Telefono telefono) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Telefono persistentTelefono = em.find(Telefono.class, telefono.getIdDispositivo());
            Marca unaMarcaOld = persistentTelefono.getUnaMarca();
            Marca unaMarcaNew = telefono.getUnaMarca();
            if (unaMarcaNew != null) {
                unaMarcaNew = em.getReference(unaMarcaNew.getClass(), unaMarcaNew.getIdMarca());
                telefono.setUnaMarca(unaMarcaNew);
            }
            telefono = em.merge(telefono);
            if (unaMarcaOld != null && !unaMarcaOld.equals(unaMarcaNew)) {
                unaMarcaOld.getListaDispositivos().remove(telefono);
                unaMarcaOld = em.merge(unaMarcaOld);
            }
            if (unaMarcaNew != null && !unaMarcaNew.equals(unaMarcaOld)) {
                unaMarcaNew.getListaDispositivos().add(telefono);
                unaMarcaNew = em.merge(unaMarcaNew);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                int id = telefono.getIdDispositivo();
                if (findTelefono(id) == null) {
                    throw new NonexistentEntityException("The telefono with id " + id + " no longer exists.");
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
            Telefono telefono;
            try {
                telefono = em.getReference(Telefono.class, id);
                telefono.getIdDispositivo();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The telefono with id " + id + " no longer exists.", enfe);
            }
            Marca unaMarca = telefono.getUnaMarca();
            if (unaMarca != null) {
                unaMarca.getListaDispositivos().remove(telefono);
                unaMarca = em.merge(unaMarca);
            }
            em.remove(telefono);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Telefono> findTelefonoEntities() {
        return findTelefonoEntities(true, -1, -1);
    }

    public List<Telefono> findTelefonoEntities(int maxResults, int firstResult) {
        return findTelefonoEntities(false, maxResults, firstResult);
    }

    private List<Telefono> findTelefonoEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Telefono.class));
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

    public Telefono findTelefono(int id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Telefono.class, id);
        } finally {
            em.close();
        }
    }

    public int getTelefonoCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Telefono> rt = cq.from(Telefono.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
