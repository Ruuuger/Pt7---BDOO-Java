package persistencia;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Gestor de persistència centralitzat.
 * Obre i tanca l'EntityManagerFactory per a la unitat de persistència "polydeckPU"
 * que utilitza ObjectDB amb fitxer db/polydeck.odb.
 */
public class GestorPersistencia {

    private static final String PERSISTENCE_UNIT = "polydeckPU";
    private static EntityManagerFactory emf;

    /** Inicialitza la fàbrica d'EntityManager. Cal cridar-ho a l'inici de l'aplicació. */
    public static void init() {
        emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
    }

    /** Tanca la fàbrica d'EntityManager. Cal cridar-ho en finalitzar l'aplicació. */
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    /** Retorna un nou EntityManager. El codi client és responsable de tancar-lo. */
    public static EntityManager crearEntityManager() {
        if (emf == null || !emf.isOpen()) {
            throw new IllegalStateException("GestorPersistencia no inicialitzat. Crida init() primer.");
        }
        return emf.createEntityManager();
    }
}
