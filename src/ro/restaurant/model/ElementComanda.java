package ro.restaurant.model;

import ro.restaurant.exception.InvalidDataException;

/**
 * Reprezinta un singur rand (o linie) dintr-o comanda.
 * Face legatura intre un Produs si o cantitate comandata.
 */
public class ElementComanda {
    private Produs produs;
    private int cantitate;

    /**
     * Constructor pentru ElementComanda.
     * Valideaza datele de intrare.
     *
     * @param produs Produsul comandat (nu poate fi nul).
     * @param cantitate Cantitatea (trebuie sa fie mai mare ca 0).
     * @throws InvalidDataException Daca produsul e nul sau cantitatea e invalida.
     */
    public ElementComanda(Produs produs, int cantitate) throws InvalidDataException {
        if (produs == null) {
            throw new InvalidDataException("Produsul nu poate fi nul.");
        }
        if (cantitate <= 0) {
            throw new InvalidDataException("Cantitatea trebuie sa fie de minim 1.");
        }
        this.produs = produs;
        this.cantitate = cantitate;
    }

    /** @return Produsul asociat acestui element. */
    public Produs getProdus() { return produs; }
    /** @return Cantitatea comandata. */
    public int getCantitate() { return cantitate; }

    /**
     * Calculeaza valoarea totala pentru acest element.
     * @return Rezultatul inmultirii (pret produs * cantitate).
     */
    public double getTotalElement() {
        return produs.getPret() * cantitate;
    }
}