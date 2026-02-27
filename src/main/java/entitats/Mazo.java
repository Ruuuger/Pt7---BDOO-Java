package entitats;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Mazo de cartes d'un jugador. Pot contenir múltiples cartes.
 * Les cartes s'associen amb @ManyToMany però NO s'eliminen en cascada.
 */
@Entity
public class Mazo {

    @Id
    @GeneratedValue
    private Long id;

    private String nom;
    private LocalDate dataCreacio;

    @ManyToMany(cascade = CascadeType.PERSIST)
    private List<Carta> cartes = new ArrayList<>();

    public Mazo() {
    }

    public Mazo(String nom) {
        this.nom = nom;
        this.dataCreacio = LocalDate.now();
    }

    public Mazo(String nom, LocalDate dataCreacio) {
        this.nom = nom;
        this.dataCreacio = dataCreacio;
    }

    public Long getId() { return id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public LocalDate getDataCreacio() { return dataCreacio; }
    public void setDataCreacio(LocalDate dataCreacio) { this.dataCreacio = dataCreacio; }

    public List<Carta> getCartes() { return cartes; }
    public void setCartes(List<Carta> cartes) { this.cartes = cartes; }

    public void afegirCarta(Carta carta) {
        cartes.add(carta);
    }

    @Override
    public String toString() {
        return "Mazo{id=" + id + ", nom='" + nom + "', dataCreacio=" + dataCreacio
                + ", cartes=" + cartes.size() + "}";
    }
}
