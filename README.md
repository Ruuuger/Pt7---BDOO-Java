# Pt7---BDOO-Java — Poly-Deck Engine (BDOO + JPA amb ObjectDB)

Pràctica 7 de Bases de Dades Orientades a Objectes (BDOO).  
Implementa un motor de gestió de cartes de joc col·leccionable usant JPA 2.2 i ObjectDB.

## Tecnologies

- Java 17
- Maven 3.9+
- JPA 2.2 (`javax.persistence`)
- ObjectDB 2.8.9

## Estructura del projecte

```
├── pom.xml                          # Configuració Maven + dependències ObjectDB
├── cartes.txt                       # Dades de mostra (còpia de referència)
├── src/
│   └── main/
│       ├── java/
│       │   ├── Main.java            # Punt d'entrada: demo completa
│       │   ├── entitats/            # Model de domini JPA
│       │   │   ├── Carta.java       # Entitat arrel abstracta (@Inheritance JOINED)
│       │   │   ├── CostMana.java    # Component embegut (@Embeddable)
│       │   │   ├── Criatura.java    # Subentitat: criatura
│       │   │   ├── Terra.java       # Subentitat: terra
│       │   │   ├── Encanteri.java   # Subentitat: encanteri
│       │   │   ├── Mazo.java        # Mazo de cartes (@ManyToMany)
│       │   │   ├── Jugador.java     # Jugador (@OneToMany + @ManyToMany)
│       │   │   ├── Raresa.java      # Enum: COMUNA, INFREQÜENT, RARA, MITICA
│       │   │   └── Color.java       # Enum: BLANC, BLAU, NEGRE, VERMELL, VERD, INCOLOR
│       │   ├── persistencia/        # Capa de persistència
│       │   │   ├── GestorPersistencia.java  # Gestió EntityManagerFactory
│       │   │   ├── ImportadorCartes.java    # Importació des de cartes.txt
│       │   │   └── OperacionsCRUD.java      # Demostracions del cicle de vida JPA
│       │   └── consultes/
│       │       └── Consultes.java   # Consultes JPQL avançades
│       └── resources/
│           ├── META-INF/
│           │   └── persistence.xml  # Configuració JPA/ObjectDB
│           └── cartes.txt           # Dades de mostra per importar
```

## Com executar

### Prerequisits
- JDK 17 o superior
- Maven 3.9 o superior
- Connexió a internet per descarregar ObjectDB la primera vegada

### Compilar i executar

```bash
# Compilar el projecte
mvn clean package

# Executar (des de l'arrel del projecte, el DB es crea a db/polydeck.odb)
mvn exec:java -Dexec.mainClass=Main
```

O alternativament:

```bash
mvn clean package
java -jar target/polydeck-1.0-SNAPSHOT.jar
```

> **Nota**: El fitxer de base de dades `db/polydeck.odb` es crea automàticament en la primera execució. La carpeta `db/` és ignorada per Git.

## Format de cartes.txt

El fitxer `src/main/resources/cartes.txt` defineix les cartes a importar.  
Les línies que comencen per `#` són comentaris.

```
# CRIATURA|nom|descripcio|raresa|edicio|blanc|blau|negre|vermell|verd|incolor|forca|resistencia|tipusCriatura|vola
# TERRA|nom|descripcio|raresa|edicio|blanc|blau|negre|vermell|verd|incolor|produccio|esBasica
# ENCANTERI|nom|descripcio|raresa|edicio|blanc|blau|negre|vermell|verd|incolor|tipus|esInstantani
```

## Model de domini

```
Carta (abstracta, @Entity, JOINED)
  ├── Criatura  — forca, resistencia, tipusCriatura, vola
  ├── Terra     — produccio (Color enum), esBasica
  └── Encanteri — tipus, esInstantani

Mazo — @ManyToMany(cascade=PERSIST) List<Carta>
Jugador — @OneToMany(cascade=ALL, orphanRemoval=true) List<Mazo>
          @ManyToMany List<Carta> colleccio
```

## Consultes JPQL demostrades

| # | Descripció |
|---|-----------|
| Q1 | Criatures amb `vola=true` i `cost.negre > 2` |
| Q2 | Força mitjana (`AVG`) de criatures als mazos d'un jugador (deep path) |
| Q3 | Encanteris amb `cost.blau=0`, `cost.blanc=0` i `cost.incolor > 3` |
