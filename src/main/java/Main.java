import consultes.Consultes;
import entitats.*;
import persistencia.GestorPersistencia;
import persistencia.ImportadorCartes;
import persistencia.OperacionsCRUD;

import java.time.LocalDate;
import java.util.List;

/**
 * Punt d'entrada principal de l'aplicació Poly-Deck Engine.
 *
 * Demostra:
 *   1. Importació de cartes des de cartes.txt
 *   2. Creació de jugadors i mazos
 *   3. Operacions CRUD amb estats del cicle de vida JPA
 *   4. Consultes JPQL avançades
 *   5. orphanRemoval
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Poly-Deck Engine - BDOO + JPA amb ObjectDB ===\n");

        // --- Inicialitzar la capa de persistència ---
        GestorPersistencia.init();

        try {
            // -------------------------------------------------------
            // 1. Importar cartes des de cartes.txt
            // -------------------------------------------------------
            System.out.println("--- 1. IMPORTACIÓ DE CARTES ---");
            List<Carta> cartesImportades = ImportadorCartes.importarCartes();
            cartesImportades.forEach(System.out::println);
            System.out.println();

            if (cartesImportades.isEmpty()) {
                System.out.println("[WARN] No hi ha cartes importades. Comprova cartes.txt.");
                return;
            }

            // Obtenim IDs de les primeres cartes per a les demostracions
            Long primeraCarta = cartesImportades.get(0).getId();
            Long segonaCarta  = cartesImportades.size() > 1 ? cartesImportades.get(1).getId() : primeraCarta;

            // -------------------------------------------------------
            // 2. Crear jugadors i mazos de mostra
            // -------------------------------------------------------
            System.out.println("--- 2. CREACIÓ DE JUGADORS I MAZOS ---");

            // Mazo 1: les 3 primeres cartes (si n'hi ha)
            Mazo mazo1 = new Mazo("Mazo Blanc-Negre", LocalDate.of(2024, 1, 15));
            Mazo mazo2 = new Mazo("Mazo Terres", LocalDate.of(2024, 3, 20));

            int limit = Math.min(cartesImportades.size(), 3);
            for (int i = 0; i < limit; i++) {
                mazo1.afegirCarta(cartesImportades.get(i));
            }
            if (cartesImportades.size() > 3) {
                for (int i = 3; i < Math.min(cartesImportades.size(), 6); i++) {
                    mazo2.afegirCarta(cartesImportades.get(i));
                }
            }

            List<Carta> col = cartesImportades.subList(0, Math.min(5, cartesImportades.size()));
            Jugador jugador1 = OperacionsCRUD.crearJugadorAmbMazos("ArnauMTG", 5, mazo1, mazo2, col);
            System.out.println("Jugador creat amb ID: " + jugador1.getId());
            System.out.println();

            // -------------------------------------------------------
            // 3. Demostrar operacions CRUD i estats del cicle de vida
            // -------------------------------------------------------
            System.out.println("--- 3. OPERACIONS CRUD / CICLE DE VIDA JPA ---");

            // 3a. Find + prova d'identitat (==) dins el mateix EntityManager
            System.out.println("\n[3a] Find + prova d'identitat:");
            Carta cartaTrobada = OperacionsCRUD.llegirCarta(primeraCarta);
            System.out.println("Carta trobada: " + cartaTrobada);

            // 3b. Dirty checking: modificar entitat Managed sense cridar persist()
            System.out.println("\n[3b] Dirty checking (actualitzar sense persist()):");
            OperacionsCRUD.actualitzarAmbDirtyChecking(primeraCarta, cartaTrobada.getNom() + " [v2]");
            System.out.println("Nom actualitzat: " + OperacionsCRUD.llegirCarta(primeraCarta).getNom());

            // 3c. Merge d'entitat Detached
            System.out.println("\n[3c] Merge d'entitat Detached:");
            OperacionsCRUD.actualitzarDetachedAmbMerge(segonaCarta, "Descripció actualitzada via merge");
            System.out.println("Descripció actualitzada: " + OperacionsCRUD.llegirCarta(segonaCarta).getDescripcio());

            // 3d. Delete: eliminar la darrera carta de la llista d'importades
            if (cartesImportades.size() > 1) {
                Long idAEliminar = cartesImportades.get(cartesImportades.size() - 1).getId();
                System.out.println("\n[3d] Eliminar carta ID " + idAEliminar + ":");
                OperacionsCRUD.eliminarCarta(idAEliminar);
            }

            // 3e. orphanRemoval: eliminar un Mazo de la llista del Jugador
            System.out.println("\n[3e] orphanRemoval (eliminar Mazo de la llista del Jugador):");
            Long jugadorId = jugador1.getId();
            Long mazoId    = mazo2.getId();
            OperacionsCRUD.demostrarOrphanRemoval(jugadorId, mazoId);

            System.out.println();

            // -------------------------------------------------------
            // 4. Consultes JPQL avançades
            // -------------------------------------------------------
            System.out.println("--- 4. CONSULTES JPQL AVANÇADES ---");

            // Consulta 1: Criatures que volen amb mana negre > 2
            System.out.println("\n[Q1] Criatures que volen i amb cost.negre > 2:");
            List<Criatura> q1 = Consultes.criaturesQueVolenAmbManaNegreAlt();
            if (q1.isEmpty()) {
                System.out.println("  (cap resultat)");
            } else {
                q1.forEach(c -> System.out.println("  " + c));
            }

            // Consulta 2: Força mitjana de criatures als mazos del jugador
            System.out.println("\n[Q2] Força mitjana de criatures als mazos de 'ArnauMTG':");
            Double forcaMitjana = Consultes.forcaMitjanaCriaturesDelJugador("ArnauMTG");
            System.out.println("  AVG(forca) = " + (forcaMitjana != null ? forcaMitjana : "sense criatures"));

            // Consulta 3: Encanteris amb cost purament incolor (>3), sense blau ni blanc
            System.out.println("\n[Q3] Encanteris sense blau ni blanc i incolor > 3:");
            List<Encanteri> q3 = Consultes.encanterisNomesIncolor();
            if (q3.isEmpty()) {
                System.out.println("  (cap resultat)");
            } else {
                q3.forEach(e -> System.out.println("  " + e));
            }

        } finally {
            GestorPersistencia.close();
        }

        System.out.println("\n=== Fi de la demostració Poly-Deck Engine ===");
    }
}
