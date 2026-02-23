package ro.restaurant.model;

import ro.restaurant.exception.InvalidDataException;
import ro.restaurant.exception.StocInsuficientException;

import java.util.Objects;

/**
 * Reprezinta un produs din meniul restaurantului.
 * Contine id, nume, pret si stoc.
 * Implementeaza validari pentru date (Cerinta 5).
 */
public class Produs {
    private int id;
    private String nume;
    private double pret;
    private int stoc; // Camp nou pentru stoc

    /**
     * Constructor pentru Produs.
     * Valideaza datele de intrare.
     *
     * @param id ID-ul produsului (trebuie sa fie pozitiv).
     * @param nume Numele produsului (trebuie sa fie nenul si ne-gol).
     * @param pret Pretul (trebuie sa fie pozitiv).
     * @param stoc Stocul (trebuie sa fie pozitiv sau zero).
     * @throws InvalidDataException Daca oricare din datele de intrare este invalida.
     */
    public Produs(int id, String nume, double pret, int stoc) throws InvalidDataException {
        if (id <= 0) {
            throw new InvalidDataException("ID-ul produsului trebuie sa fie pozitiv.");
        }
        if (nume == null || nume.trim().isEmpty()) {
            throw new InvalidDataException("Numele produsului nu poate fi gol.");
        }
        if (pret <= 0) {
            throw new InvalidDataException("Pretul produsului '" + nume + "' trebuie sa fie pozitiv.");
        }
        if (stoc < 0) {
            throw new InvalidDataException("Stocul produsului '" + nume + "' nu poate fi negativ.");
        }
        this.id = id;
        this.nume = nume;
        this.pret = pret;
        this.stoc = stoc;
    }

    // Getters

    /** @return ID-ul produsului. */
    public int getId() { return id; }
    /** @return Numele produsului. */
    public String getNume() { return nume; }
    /** @return Pretul produsului. */
    public double getPret() { return pret; }
    /** @return Stocul curent al produsului. */
    public int getStoc() { return stoc; } // Getter nou

    // Setters

    /**
     * Seteaza un nou pret pentru produs.
     * @param pret Noul pret (trebuie sa fie pozitiv).
     * @throws InvalidDataException Daca pretul este invalid (<= 0).
     */
    public void setPret(double pret) throws InvalidDataException {
        if (pret <= 0) {
            throw new InvalidDataException("Pretul produsului trebuie sa fie pozitiv.");
        }
        this.pret = pret;
    }

    /**
     * Seteaza un nou stoc pentru produs.
     * @param stoc Noul stoc (nu poate fi negativ).
     * @throws InvalidDataException Daca stocul este invalid (< 0).
     */
    public void setStoc(int stoc) throws InvalidDataException {
        if (stoc < 0) {
            throw new InvalidDataException("Stocul nu poate fi setat ca negativ.");
        }
        this.stoc = stoc;
    }

    /**
     * Scade o cantitate specificata din stocul curent.
     *
     * @param cantitate Cantitatea de scazut.
     * @throws StocInsuficientException Daca stocul curent este mai mic decat cantitatea ceruta.
     * @throws InvalidDataException Daca stocul rezultat ar fi negativ (validare suplimentara).
     */
    public void scadeStoc(int cantitate) throws StocInsuficientException, InvalidDataException {
        if (this.stoc < cantitate) {
            throw new StocInsuficientException("Stoc insuficient pentru " + this.nume);
        }
        setStoc(this.stoc - cantitate);
    }

    /**
     * Suprascris pentru a afisa un text relevant in JComboBox.
     * @return O reprezentare textuala a produsului (Nume, Pret, Stoc).
     */
    @Override
    public String toString() {
        // Afisam si stocul in JComboBox pentru a fi clar
        return nume + " (" + pret + " RON) - Stoc: " + stoc;
    }

    /**
     * Suprascris pentru a verifica egalitatea.
     * Doua produse sunt considerate egale daca au acelasi ID.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Produs produs = (Produs) o;
        return id == produs.id;
    }

    /**
     * Suprascris pentru a genera un hashCode bazat pe ID.
     * Necesar cand se foloseste equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}