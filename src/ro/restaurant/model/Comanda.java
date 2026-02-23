package ro.restaurant.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reprezinta o comanda plasata in restaurant.
 * Contine un ID unic, data la care a fost plasata si o lista de elemente (produse).
 * (Foloseste List<ElementComanda> - Cerinta 3).
 */
public class Comanda {

    private int id;
    private LocalDate data;

    /** Lista de elemente (produse si cantitati) din comanda. */
    private List<ElementComanda> elemente;

    /**
     * Constructor pentru o comanda noua.
     * Initializeaza lista de elemente ca fiind goala.
     *
     * @param id ID-ul comenzii.
     * @param data Data la care a fost plasata comanda.
     */
    public Comanda(int id, LocalDate data) {
        this.id = id;
        this.data = data;
        this.elemente = new ArrayList<>(); // Colectie (Cerinta 3)
    }

    /**
     * Adauga un element (produs + cantitate) la comanda.
     * @param element Elementul de adaugat.
     */
    public void adaugaElement(ElementComanda element) {
        this.elemente.add(element);
    }

    /**
     * Calculeaza valoarea totala a comenzii.
     * Itereaza prin lista de elemente si insumeaza totalul fiecarui element.
     *
     * @return Valoarea totala a comenzii.
     */
    public double getTotalComanda() {
        double total = 0;
        for (ElementComanda el : elemente) {
            total += el.getTotalElement();
        }
        return total;
    }

    // Getters
    /** @return ID-ul comenzii. */
    public int getId() { return id; }
    /** @return Data la care a fost plasata comanda. */
    public LocalDate getData() { return data; }
    /** @return Lista de ElementComanda (produsele si cantitatile). */
    public List<ElementComanda> getElemente() { return elemente; }
}