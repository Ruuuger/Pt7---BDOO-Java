package entitats;

import javax.persistence.Entity;

/**
 * Carta de tipus Encanteri. Pot ser instantani o de ritual.
 */
@Entity
public class Encanteri extends Carta {

    private String tipus;
    private boolean esInstantani;

    public Encanteri() {
    }

    public Encanteri(String nom, String descripcio, Raresa raresa, String edicio, CostMana cost,
                     String tipus, boolean esInstantani) {
        super(nom, descripcio, raresa, edicio, cost);
        this.tipus = tipus;
        this.esInstantani = esInstantani;
    }

    public String getTipus() { return tipus; }
    public void setTipus(String tipus) { this.tipus = tipus; }

    public boolean isEsInstantani() { return esInstantani; }
    public void setEsInstantani(boolean esInstantani) { this.esInstantani = esInstantani; }

    @Override
    public String toString() {
        return "Encanteri{id=" + getId() + ", nom='" + getNom() + "', tipus='" + tipus
                + "', esInstantani=" + esInstantani + ", cost=" + getCost() + "}";
    }
}
