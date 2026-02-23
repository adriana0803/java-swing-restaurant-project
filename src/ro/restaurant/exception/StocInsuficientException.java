package ro.restaurant.exception;

/**
 * Exceptie specifica (checked exception) folosita pentru a semnala
 * o eroare de business: incercarea de a comanda mai mult decat stocul disponibil.
 * (Cerinta 5)
 */
public class StocInsuficientException extends Exception {
    /**
     * Constructor pentru exceptie.
     * @param message Mesajul de eroare care va fi afisat.
     */
    public StocInsuficientException(String message) {
        super(message);
    }
}