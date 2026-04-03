package com.techstore.persistencia;

import com.techstore.logica.Computadora;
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

public class ComputadoraJpaController implements Serializable {

    public ComputadoraJpaController(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public ComputadoraJpaController() {
    }
    
    private EntityManagerFactory emf = null;

    public EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public void create(Computadora computadora) {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Marca unaMarca = computadora.getUnaMarca();
            if (unaMarca != null) {
                unaMarca = em.getReference(unaMarca.getClass(), unaMarca.getIdMarca());
                computadora.setUnaMarca(unaMarca);
            }
            em.persist(computadora);
            if (unaMarca != null) {
                unaMarca.getListaDispositivos().add(computadora);
                unaMarca = em.merge(unaMarca);
            }
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public void edit(Computadora computadora) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Computadora persistentComputadora = em.find(Computadora.class, computadora.getIdDispositivo());
            Marca unaMarcaOld = persistentComputadora.getUnaMarca();
            Marca unaMarcaNew = computadora.getUnaMarca();
            if (unaMarcaNew != null) {
                unaMarcaNew = em.getReference(unaMarcaNew.getClass(), unaMarcaNew.getIdMarca());
                computadora.setUnaMarca(unaMarcaNew);
            }
            computadora = em.merge(computadora);
            if (unaMarcaOld != null && !unaMarcaOld.equals(unaMarcaNew)) {
                unaMarcaOld.getListaDispositivos().remove(computadora);
                unaMarcaOld = em.merge(unaMarcaOld);
            }
            if (unaMarcaNew != null && !unaMarcaNew.equals(unaMarcaOld)) {
                unaMarcaNew.getListaDispositivos().add(computadora);
                unaMarcaNew = em.merge(unaMarcaNew);
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                int id = computadora.getIdDispositivo();
                if (findComputadora(id) == null) {
                    throw new NonexistentEntityException("The computadora with id " + id + " no longer exists.");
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
            Computadora computadora;
            try {
                computadora = em.getReference(Computadora.class, id);
                computadora.getIdDispositivo();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The computadora with id " + id + " no longer exists.", enfe);
            }
            Marca unaMarca = computadora.getUnaMarca();
            if (unaMarca != null) {
                unaMarca.getListaDispositivos().remove(computadora);
                unaMarca = em.merge(unaMarca);
            }
            em.remove(computadora);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    public List<Computadora> findComputadoraEntities() {
        return findComputadoraEntities(true, -1, -1);
    }

    public List<Computadora> findComputadoraEntities(int maxResults, int firstResult) {
        return findComputadoraEntities(false, maxResults, firstResult);
    }

    private List<Computadora> findComputadoraEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Computadora.class));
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

    public Computadora findComputadora(int id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Computadora.class, id);
        } finally {
            em.close();
        }
    }

    public int getComputadoraCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Computadora> rt = cq.from(Computadora.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
}
