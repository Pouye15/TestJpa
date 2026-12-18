package sn.edu.ept;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import sn.edu.ept.entites.Actor;

import java.util.List;

public class ListActeur {
    static void main() {
        EntityManagerFactory emf = Persistence
                .createEntityManagerFactory("BoutiquePU");
        EntityManager em = emf.createEntityManager();

        List<Actor> acteurs = em.createQuery(
                "select a from Actor a order by a.lastName, a.firstName", Actor.class)
                .getResultList();
        for (Actor a : acteurs) {
            System.out.println(a.getId() + " " + a.getFirstName() + " " + a.getLastName());
        }
        System.out.println(acteurs.size() + " acteurs");

        em.close();
        emf.close();
    }
}
