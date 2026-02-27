package entitats;

import javax.persistence.Entity;

/**
 * Carta de tipus Criatura. Té força, resistència, tipus i si pot volar.
 */
@Entity
public class Criatura extends Carta {

    private int forca;
    private int resistencia;
    private String tipusCriatura;
    private boolean vola;

    public Criatura() {
    }

    public Criatura(String nom, String descripcio, Raresa raresa, String edicio, CostMana cost,
                    int forca, int resistencia, String tipusCriatura, boolean vola) {
        super(nom, descripcio, raresa, edicio, cost);
        this.forca = forca;
        this.resistencia = resistencia;
        this.tipusCriatura = tipusCriatura;
        this.vola = vola;
    }

    public int getForca() { return forca; }
    public void setForca(int forca) { this.forca = forca; }

    public int getResistencia() { return resistencia; }
    public void setResistencia(int resistencia) { this.resistencia = resistencia; }

    public String getTipusCriatura() { return tipusCriatura; }
    public void setTipusCriatura(String tipusCriatura) { this.tipusCriatura = tipusCriatura; }

    public boolean isVola() { return vola; }
    public void setVola(boolean vola) { this.vola = vola; }

    @Override
    public String toString() {
        return "Criatura{id=" + getId() + ", nom='" + getNom() + "', "
                + forca + "/" + resistencia + ", tipus='" + tipusCriatura
                + "', vola=" + vola + ", cost=" + getCost() + "}";
    }
}
