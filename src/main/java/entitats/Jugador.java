package entitats;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Jugador del joc. Té mazos i una col·lecció de cartes.
 * Els mazos s'eliminen en cascada (orphanRemoval = true).
 */
@Entity
public class Jugador {

    @Id
    @GeneratedValue
    private Long id;

    private String nick;
    private int nivell;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Mazo> mazos = new ArrayList<>();

    @ManyToMany
    private List<Carta> colleccio = new ArrayList<>();

    public Jugador() {
    }

    public Jugador(String nick, int nivell) {
        this.nick = nick;
        this.nivell = nivell;
    }

    public Long getId() { return id; }

    public String getNick() { return nick; }
    public void setNick(String nick) { this.nick = nick; }

    public int getNivell() { return nivell; }
    public void setNivell(int nivell) { this.nivell = nivell; }

    public List<Mazo> getMazos() { return mazos; }
    public void setMazos(List<Mazo> mazos) { this.mazos = mazos; }

    public List<Carta> getColleccio() { return colleccio; }
    public void setColleccio(List<Carta> colleccio) { this.colleccio = colleccio; }

    public void afegirMazo(Mazo mazo) {
        mazos.add(mazo);
    }

    public void eliminarMazo(Mazo mazo) {
        mazos.remove(mazo);
    }

    public void afegirCartaColleccio(Carta carta) {
        colleccio.add(carta);
    }

    @Override
    public String toString() {
        return "Jugador{id=" + id + ", nick='" + nick + "', nivell=" + nivell
                + ", mazos=" + mazos.size() + ", colleccio=" + colleccio.size() + "}";
    }
}
