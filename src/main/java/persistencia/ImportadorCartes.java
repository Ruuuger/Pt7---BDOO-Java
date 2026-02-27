package persistencia;

import entitats.*;

import javax.persistence.EntityManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Importa cartes des del fitxer cartes.txt al repositori objectDB.
 *
 * Format del fitxer (camps separats per |):
 *   CRIATURA|nom|descripcio|raresa|edicio|blanc|blau|negre|vermell|verd|incolor|forca|resistencia|tipusCriatura|vola
 *   TERRA|nom|descripcio|raresa|edicio|blanc|blau|negre|vermell|verd|incolor|produccio|esBasica
 *   ENCANTERI|nom|descripcio|raresa|edicio|blanc|blau|negre|vermell|verd|incolor|tipus|esInstantani
 *
 * Les línies que comencen per # s'ignoren (comentaris).
 */
public class ImportadorCartes {

    /**
     * Llegeix el fitxer cartes.txt del classpath i persisteix les cartes al DB.
     * Totes les cartes s'importen en una única transacció.
     *
     * @return Llista de cartes importades.
     */
    public static List<Carta> importarCartes() {
        List<Carta> cartes = new ArrayList<>();
        EntityManager em = GestorPersistencia.crearEntityManager();

        try (InputStream is = ImportadorCartes.class.getClassLoader()
                .getResourceAsStream("cartes.txt")) {
            if (is == null) {
                System.err.println("[WARN] No s'ha trobat cartes.txt al classpath.");
                return cartes;
            }

            em.getTransaction().begin();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8))) {

                String linia;
                while ((linia = reader.readLine()) != null) {
                    linia = linia.trim();
                    if (linia.isEmpty() || linia.startsWith("#")) {
                        continue;
                    }
                    Carta carta = parsejaCarta(linia);
                    if (carta != null) {
                        em.persist(carta);
                        cartes.add(carta);
                    }
                }
            }

            em.getTransaction().commit();
            System.out.println("[INFO] Importades " + cartes.size() + " cartes al DB.");

        } catch (IOException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("[ERROR] Error llegint cartes.txt: " + e.getMessage());
        } finally {
            em.close();
        }

        return cartes;
    }

    private static Carta parsejaCarta(String linia) {
        String[] camps = linia.split("\\|");
        if (camps.length < 2) return null;

        String tipus = camps[0].trim().toUpperCase();
        try {
            switch (tipus) {
                case "CRIATURA":
                    if (camps.length < 15) return null;
                    return new Criatura(
                            camps[1].trim(),
                            camps[2].trim(),
                            Raresa.valueOf(camps[3].trim()),
                            camps[4].trim(),
                            new CostMana(
                                    Integer.parseInt(camps[5].trim()),
                                    Integer.parseInt(camps[6].trim()),
                                    Integer.parseInt(camps[7].trim()),
                                    Integer.parseInt(camps[8].trim()),
                                    Integer.parseInt(camps[9].trim()),
                                    Integer.parseInt(camps[10].trim())
                            ),
                            Integer.parseInt(camps[11].trim()),
                            Integer.parseInt(camps[12].trim()),
                            camps[13].trim(),
                            Boolean.parseBoolean(camps[14].trim())
                    );
                case "TERRA":
                    if (camps.length < 13) return null;
                    return new Terra(
                            camps[1].trim(),
                            camps[2].trim(),
                            Raresa.valueOf(camps[3].trim()),
                            camps[4].trim(),
                            new CostMana(
                                    Integer.parseInt(camps[5].trim()),
                                    Integer.parseInt(camps[6].trim()),
                                    Integer.parseInt(camps[7].trim()),
                                    Integer.parseInt(camps[8].trim()),
                                    Integer.parseInt(camps[9].trim()),
                                    Integer.parseInt(camps[10].trim())
                            ),
                            Color.valueOf(camps[11].trim()),
                            Boolean.parseBoolean(camps[12].trim())
                    );
                case "ENCANTERI":
                    if (camps.length < 13) return null;
                    return new Encanteri(
                            camps[1].trim(),
                            camps[2].trim(),
                            Raresa.valueOf(camps[3].trim()),
                            camps[4].trim(),
                            new CostMana(
                                    Integer.parseInt(camps[5].trim()),
                                    Integer.parseInt(camps[6].trim()),
                                    Integer.parseInt(camps[7].trim()),
                                    Integer.parseInt(camps[8].trim()),
                                    Integer.parseInt(camps[9].trim()),
                                    Integer.parseInt(camps[10].trim())
                            ),
                            camps[11].trim(),
                            Boolean.parseBoolean(camps[12].trim())
                    );
                default:
                    System.err.println("[WARN] Tipus de carta desconegut: " + tipus);
                    return null;
            }
        } catch (Exception e) {
            System.err.println("[WARN] Error parsejant linia: " + linia + " -> " + e.getMessage());
            return null;
        }
    }
}
