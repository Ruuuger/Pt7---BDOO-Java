package entitats;

import javax.persistence.*;

/**
 * Entitat arrel abstracta que representa una carta del joc.
 * Utilitza herència JOINED: cada subclasse té la seva pròpia taula.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Carta {

    @Id
    @GeneratedValue
    private Long id;

    private String nom;
    private String descripcio;

    @Enumerated(EnumType.STRING)
    private Raresa raresa;

    private String edicio;

    @Embedded
    private CostMana cost;

    public Carta() {
    }

    public Carta(String nom, String descripcio, Raresa raresa, String edicio, CostMana cost) {
        this.nom = nom;
        this.descripcio = descripcio;
        this.raresa = raresa;
        this.edicio = edicio;
        this.cost = cost;
    }

    public Long getId() { return id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescripcio() { return descripcio; }
    public void setDescripcio(String descripcio) { this.descripcio = descripcio; }

    public Raresa getRaresa() { return raresa; }
    public void setRaresa(Raresa raresa) { this.raresa = raresa; }

    public String getEdicio() { return edicio; }
    public void setEdicio(String edicio) { this.edicio = edicio; }

    public CostMana getCost() { return cost; }
    public void setCost(CostMana cost) { this.cost = cost; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", nom='" + nom + "', raresa=" + raresa
                + ", edicio='" + edicio + "', cost=" + cost + "}";
    }
}
