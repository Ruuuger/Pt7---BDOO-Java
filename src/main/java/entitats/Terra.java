package entitats;

import javax.persistence.*;

/**
 * Carta de tipus Terra. Produeix mana d'un color determinat.
 */
@Entity
public class Terra extends Carta {

    @Enumerated(EnumType.STRING)
    private Color produccio;

    private boolean esBasica;

    public Terra() {
    }

    public Terra(String nom, String descripcio, Raresa raresa, String edicio, CostMana cost,
                 Color produccio, boolean esBasica) {
        super(nom, descripcio, raresa, edicio, cost);
        this.produccio = produccio;
        this.esBasica = esBasica;
    }

    public Color getProduccio() { return produccio; }
    public void setProduccio(Color produccio) { this.produccio = produccio; }

    public boolean isEsBasica() { return esBasica; }
    public void setEsBasica(boolean esBasica) { this.esBasica = esBasica; }

    @Override
    public String toString() {
        return "Terra{id=" + getId() + ", nom='" + getNom() + "', produccio=" + produccio
                + ", esBasica=" + esBasica + "}";
    }
}
