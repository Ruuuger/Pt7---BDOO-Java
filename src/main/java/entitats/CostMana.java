package entitats;

import javax.persistence.Embeddable;

/**
 * Component embegut que representa el cost de mana d'una carta.
 * Cada camp indica quantes unitats de cada color de mana cal pagar.
 */
@Embeddable
public class CostMana {

    private int blanc;
    private int blau;
    private int negre;
    private int vermell;
    private int verd;
    private int incolor;

    public CostMana() {
    }

    public CostMana(int blanc, int blau, int negre, int vermell, int verd, int incolor) {
        this.blanc = blanc;
        this.blau = blau;
        this.negre = negre;
        this.vermell = vermell;
        this.verd = verd;
        this.incolor = incolor;
    }

    public int getBlanc() { return blanc; }
    public void setBlanc(int blanc) { this.blanc = blanc; }

    public int getBlau() { return blau; }
    public void setBlau(int blau) { this.blau = blau; }

    public int getNegre() { return negre; }
    public void setNegre(int negre) { this.negre = negre; }

    public int getVermell() { return vermell; }
    public void setVermell(int vermell) { this.vermell = vermell; }

    public int getVerd() { return verd; }
    public void setVerd(int verd) { this.verd = verd; }

    public int getIncolor() { return incolor; }
    public void setIncolor(int incolor) { this.incolor = incolor; }

    @Override
    public String toString() {
        return "CostMana{B=" + blanc + ", U=" + blau + ", N=" + negre
                + ", R=" + vermell + ", G=" + verd + ", C=" + incolor + "}";
    }
}
