package app;

import database.HibernateUtil;
import model.Pharmacien;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;

public class TestHibernate {

    public static void main(String[] args) {

        SessionFactory factory =
                HibernateUtil.getSessionFactory();

        try (Session session = factory.openSession()) {

            System.out.println("Connexion Hibernate réussie !");

            List<Pharmacien> pharmaciens = session.createQuery(
                    "FROM Pharmacien", Pharmacien.class
            ).list();

            pharmaciens.forEach(System.out::println);

            System.out.println("Nombre de pharmaciens : "
                    + pharmaciens.size());

        } finally {

            HibernateUtil.shutdown();
        }
    }
}
