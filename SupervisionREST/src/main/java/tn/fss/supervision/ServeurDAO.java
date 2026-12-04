package tn.fss.supervision;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.List;

/** Accès à la table "serveurs" dans MySQL : le CRUD. */
public class ServeurDAO {

    private static EntityManagerFactory emf;

    // Créée au premier appel : si MySQL n'était pas démarré, on peut réessayer plus tard.
    private static synchronized EntityManagerFactory emf() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("SupervisionPU");
            insererExemplesSiVide();
        }
        return emf;
    }

    // Au premier démarrage (table vide), on insère 4 serveurs d'exemple.
    private static void insererExemplesSiVide() {
        EntityManager em = emf.createEntityManager();
        try {
            Long n = em.createQuery("SELECT COUNT(s) FROM Serveur s", Long.class).getSingleResult();
            if (n == 0) {
                em.getTransaction().begin();
                em.persist(new Serveur("Tomcat (API REST)", "localhost", 8080));
                em.persist(new Serveur("Service SOAP", "localhost", 8081));
                em.persist(new Serveur("Serveur inexistant", "localhost", 9999));
                em.persist(new Serveur("DNS Google", "8.8.8.8", 53));
                em.getTransaction().commit();
            }
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            // l'autre service (SOAP ou REST) a peut-être déjà inséré les exemples
        } finally {
            em.close();
        }
    }

    // READ : SELECT * FROM serveurs
    public List<Serveur> findAll() {
        EntityManager em = emf().createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Serveur s ORDER BY s.id", Serveur.class).getResultList();
        } finally {
            em.close();
        }
    }

    // READ : SELECT ... WHERE nom = ?
    public Serveur findByNom(String nom) {
        EntityManager em = emf().createEntityManager();
        try {
            List<Serveur> r = em.createQuery(
                    "SELECT s FROM Serveur s WHERE LOWER(s.nom) = LOWER(:nom)", Serveur.class)
                    .setParameter("nom", nom)
                    .getResultList();
            return r.isEmpty() ? null : r.get(0);
        } finally {
            em.close();
        }
    }

    // CREATE : INSERT
    public void save(Serveur serveur) {
        EntityManager em = emf().createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(serveur);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // DELETE : DELETE FROM serveurs WHERE nom = ?   (true si une ligne a été supprimée)
    public boolean deleteByNom(String nom) {
        EntityManager em = emf().createEntityManager();
        try {
            em.getTransaction().begin();
            int n = em.createQuery("DELETE FROM Serveur s WHERE LOWER(s.nom) = LOWER(:nom)")
                    .setParameter("nom", nom)
                    .executeUpdate();
            em.getTransaction().commit();
            return n > 0;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
