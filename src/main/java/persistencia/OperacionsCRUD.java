package persistencia;

import entitats.*;

import javax.persistence.EntityManager;

/**
 * Demostra les operacions CRUD i els estats del cicle de vida JPA:
 *   New (transient) -> Managed -> Detached -> Removed
 */
public class OperacionsCRUD {

    /**
     * Llegeix una carta per ID (find).
     * Demostra que repetides crides a find retornen la mateixa instància (==) dins el mateix EM.
     */
    public static Carta llegirCarta(Long id) {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            Carta carta1 = em.find(Carta.class, id);
            Carta carta2 = em.find(Carta.class, id);

            // Prova d'identitat: dins del mateix EM, find retorna la mateixa instancia (==)
            boolean mateixaInstancia = (carta1 == carta2);
            System.out.println("[CRUD] Prova identitat (carta1 == carta2): " + mateixaInstancia);

            return carta1;
        } finally {
            em.close();
        }
    }

    /**
     * Actualitza una carta per dirty checking (sense cridar persist explícitament).
     * L'entitat és Managed dins la transacció; els canvis es detecten automàticament al commit.
     */
    public static void actualitzarAmbDirtyChecking(Long id, String nouNom) {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            em.getTransaction().begin();
            Carta carta = em.find(Carta.class, id);
            if (carta != null) {
                carta.setNom(nouNom);  // Dirty checking: no cal cridar persist()
                System.out.println("[CRUD] Dirty checking: nom actualitzat a '" + nouNom + "'");
            }
            em.getTransaction().commit();  // JPA detecta el canvi i fa l'UPDATE
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Actualitza una entitat desconnectada (Detached) amb merge.
     * Simula el patró: carregar -> tancar EM (detach) -> modificar -> nou EM -> merge.
     */
    public static void actualitzarDetachedAmbMerge(Long id, String novaDescripcio) {
        // 1. Carregar i tancar EM -> entitat queda Detached
        EntityManager em1 = GestorPersistencia.crearEntityManager();
        Carta cartaDetached;
        try {
            cartaDetached = em1.find(Carta.class, id);
        } finally {
            em1.close();  // L'entitat passa a estat Detached
        }

        if (cartaDetached == null) {
            System.out.println("[CRUD] Carta " + id + " no trobada per a merge.");
            return;
        }

        // 2. Modificar l'entitat Detached fora de cap EM
        cartaDetached.setDescripcio(novaDescripcio);
        System.out.println("[CRUD] Entitat Detached modificada: " + cartaDetached.getNom());

        // 3. Nou EM, merge -> torna a Managed, commit sincronitza
        EntityManager em2 = GestorPersistencia.crearEntityManager();
        try {
            em2.getTransaction().begin();
            Carta cartaMerged = em2.merge(cartaDetached);  // Reattach al context de persistència
            System.out.println("[CRUD] Merge completat per: " + cartaMerged.getNom());
            em2.getTransaction().commit();
        } catch (Exception e) {
            if (em2.getTransaction().isActive()) em2.getTransaction().rollback();
            throw e;
        } finally {
            em2.close();
        }
    }

    /**
     * Elimina una carta per ID (remove sobre entitat Managed).
     */
    public static void eliminarCarta(Long id) {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            em.getTransaction().begin();
            Carta carta = em.find(Carta.class, id);
            if (carta != null) {
                em.remove(carta);  // Estat: Managed -> Removed
                System.out.println("[CRUD] Carta eliminada: " + carta.getNom());
            } else {
                System.out.println("[CRUD] Carta " + id + " no trobada per eliminar.");
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Demostra orphanRemoval: elimina un Mazo de la llista de mazos d'un Jugador.
     * Gràcies a orphanRemoval=true, el Mazo queda eliminat de la BD.
     */
    public static void demostrarOrphanRemoval(Long jugadorId, Long mazoId) {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            em.getTransaction().begin();
            Jugador jugador = em.find(Jugador.class, jugadorId);
            if (jugador == null) {
                System.out.println("[CRUD] Jugador " + jugadorId + " no trobat.");
                return;
            }

            Mazo mazoAEliminar = jugador.getMazos().stream()
                    .filter(m -> m.getId().equals(mazoId))
                    .findFirst()
                    .orElse(null);

            if (mazoAEliminar != null) {
                jugador.eliminarMazo(mazoAEliminar);
                System.out.println("[CRUD] Mazo '" + mazoAEliminar.getNom()
                        + "' eliminat de la llista -> orphanRemoval l'eliminarà del DB.");
            } else {
                System.out.println("[CRUD] Mazo " + mazoId + " no trobat al jugador " + jugadorId);
            }

            em.getTransaction().commit();  // orphanRemoval=true provoca DELETE del Mazo
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Crea i persisteix un Jugador amb mazos i cartes de mostra.
     */
    public static Jugador crearJugadorAmbMazos(String nick, int nivell,
                                                Mazo mazo1, Mazo mazo2,
                                                java.util.List<Carta> cartesColleccio) {
        EntityManager em = GestorPersistencia.crearEntityManager();
        Jugador jugador = new Jugador(nick, nivell);
        try {
            em.getTransaction().begin();

            jugador.afegirMazo(mazo1);
            jugador.afegirMazo(mazo2);
            for (Carta c : cartesColleccio) {
                jugador.afegirCartaColleccio(c);
            }

            em.persist(jugador);  // Cascada ALL propaga als mazos; mazos PERSIST propaga a cartes
            em.getTransaction().commit();
            System.out.println("[CRUD] Jugador creat: " + jugador);
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
        return jugador;
    }
}
