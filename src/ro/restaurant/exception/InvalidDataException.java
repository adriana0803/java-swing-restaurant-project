package ro.restaurant.exception;

/**
 * Exceptie specifica (checked exception) folosita pentru a semnala
 * date de intrare invalide (ex: pret negativ, nume gol, etc.).
 * (Cerinta 5)
 */
public class InvalidDataException extends Exception {
    /**
     * Constructor pentru exceptie.
     * @param message Mesajul de eroare care va fi afisat.
     */
    public InvalidDataException(String message) {
        super(message);
    }
}