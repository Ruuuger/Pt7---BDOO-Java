package consultes;

import entitats.Criatura;
import entitats.Encanteri;
import persistencia.GestorPersistencia;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

/**
 * Classe amb consultes JPQL avançades per al motor Poly-Deck.
 */
public class Consultes {

    /**
     * Consulta 1: Llistat de Criatures que volen (vola = true)
     * i que tenen cost de mana negre > 2.
     *
     * Demostra: filtre sobre camp heretat (cost embegut) i camp específic de subclasse.
     */
    public static List<Criatura> criaturesQueVolenAmbManaNegreAlt() {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            TypedQuery<Criatura> q = em.createQuery(
                    "SELECT c FROM Criatura c " +
                    "WHERE c.vola = true AND c.cost.negre > 2",
                    Criatura.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta 2 (Deep Path + agregació): Calcula la força mitjana de totes les Criatures
     * que pertanyen a algun Mazo d'un Jugador identificat pel seu nick.
     *
     * Navega: Jugador -> mazos -> cartes, filtra per Criatura, aplica AVG.
     *
     * @param nick Nick del jugador
     * @return Força mitjana de les criatures als mazos del jugador, o null si no n'hi ha.
     */
    public static Double forcaMitjanaCriaturesDelJugador(String nick) {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            TypedQuery<Double> q = em.createQuery(
                    "SELECT AVG(cr.forca) FROM Criatura cr " +
                    "WHERE cr IN (" +
                    "  SELECT c FROM Jugador j JOIN j.mazos m JOIN m.cartes c " +
                    "  WHERE j.nick = :nick" +
                    ")",
                    Double.class
            );
            q.setParameter("nick", nick);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Consulta 3 (Filtre de component embegut): Retorna tots els Encanteris on
     * el cost de mana blau = 0, blanc = 0 i incolor > 3.
     *
     * Demostra navegació a camps de l'@Embeddable CostMana en la clausula WHERE.
     */
    public static List<Encanteri> encanterisNomesIncolor() {
        EntityManager em = GestorPersistencia.crearEntityManager();
        try {
            TypedQuery<Encanteri> q = em.createQuery(
                    "SELECT e FROM Encanteri e " +
                    "WHERE e.cost.blau = 0 AND e.cost.blanc = 0 AND e.cost.incolor > 3",
                    Encanteri.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
