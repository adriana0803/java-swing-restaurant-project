package ro.restaurant.service;

import ro.restaurant.exception.InvalidDataException;
import ro.restaurant.model.Comanda;
import ro.restaurant.model.ElementComanda;
import ro.restaurant.model.Produs;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestioneaza persistenta datelor.
 * Citeste si scrie datele in fisiere CSV (Cerinta 1).
 */
public class DataManager {

    private static final String MENIU_FILE = "meniu.csv";
    private static final String COMENZI_FILE = "comenzi.csv";
    private static final String ELEMENTE_FILE = "elemente_comanda.csv";
    private static final String SEPARATOR = ";"; // Folosim ; in loc de ,

    /**
     * Incarca meniul (produse si stoc) din fisierul "meniu.csv".
     * Daca fisierul nu exista, porneste cu un meniu gol.
     * Prinde exceptii la citire (Cerinta 5).
     *
     * @return Lista de Produse incarcate.
     */
    public List<Produs> incarcareMeniu() {
        List<Produs> meniu = new ArrayList<>();
        File file = new File(MENIU_FILE);

        if (!file.exists()) {
            System.err.println("Fisierul meniu.csv nu a fost gasit. Aplicatia porneste cu meniul gol.");
            return meniu;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(SEPARATOR);
                    if (parts.length == 4) { // ID, Nume, Pret, Stoc
                        int id = Integer.parseInt(parts[0]);
                        String nume = parts[1];
                        double pret = Double.parseDouble(parts[2]);
                        int stoc = Integer.parseInt(parts[3]);

                        // Cerinta 5: Validare la citirea din fisier
                        meniu.add(new Produs(id, nume, pret, stoc));
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Eroare format numeric la citirea meniului: " + line);
                } catch (InvalidDataException e) {
                    System.err.println("Date invalide in fisierul meniu: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Eroare la citirea fisierului meniu: " + e.getMessage());
        }
        return meniu;
    }

    /**
     * Salveaza starea curenta a meniului (inclusiv stocul actualizat) in "meniu.csv".
     *
     * @param meniu Lista de produse de salvat.
     */
    public void salvareMeniu(List<Produs> meniu) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MENIU_FILE))) {
            for (Produs p : meniu) {
                writer.println(p.getId() + SEPARATOR +
                        p.getNume() + SEPARATOR +
                        p.getPret() + SEPARATOR +
                        p.getStoc());
            }
        } catch (IOException e) {
            System.err.println("Eroare la salvarea meniului: " + e.getMessage());
        }
    }

    /**
     * Incarca istoricul comenzilor.
     * Citeste "comenzi.csv" si "elemente_comanda.csv" si reface legaturile dintre ele.
     * Foloseste o Colectie (Map) pentru eficienta (Cerinta 3).
     *
     * @param service Referinta la service, necesara pentru a gasi produsele dupa ID (getProdusById).
     * @return Lista de Comenzi.
     */
    public List<Comanda> incarcareComenzi(RestaurantService service) {
        List<Comanda> comenzi = new ArrayList<>();
        File fileComenzi = new File(COMENZI_FILE);
        File fileElemente = new File(ELEMENTE_FILE);

        if (!fileComenzi.exists() || !fileElemente.exists()) {
            return comenzi; // Nu exista fisiere, intoarce lista goala
        }

        // Folosim un Map pentru a pune elementele in comenzile potrivite
        Map<Integer, Comanda> comenziMap = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileComenzi))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(SEPARATOR);
                    if (parts.length == 2) {
                        int id = Integer.parseInt(parts[0]);
                        LocalDate data = LocalDate.parse(parts[1]);
                        comenziMap.put(id, new Comanda(id, data));
                    }
                } catch (Exception e) {
                    System.err.println("Eroare la citirea liniei din comenzi.csv: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Eroare la citirea comenzi.csv: " + e.getMessage());
        }

        // Citim elementele si le adaugam in Map
        try (BufferedReader reader = new BufferedReader(new FileReader(fileElemente))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(SEPARATOR);
                    if (parts.length == 3) {
                        int idComanda = Integer.parseInt(parts[0]);
                        int idProdus = Integer.parseInt(parts[1]);
                        int cantitate = Integer.parseInt(parts[2]);

                        Comanda comanda = comenziMap.get(idComanda);
                        // Folosim service-ul pentru a gasi produsul din meniul deja incarcat
                        Produs produs = service.getProdusById(idProdus);

                        if (comanda != null && produs != null) {
                            comanda.adaugaElement(new ElementComanda(produs, cantitate));
                        } else {
                            System.err.println("Date orfane in elemente.csv: " + line);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Eroare la citirea liniei din elemente.csv: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Eroare la citirea elemente.csv: " + e.getMessage());
        }

        comenzi.addAll(comenziMap.values());
        return comenzi;
    }

    /**
     * Salveaza comenzile curente in "comenzi.csv" si "elemente_comanda.csv".
     * Apelata la inchiderea aplicatiei (Cerinta 2).
     *
     * @param comenzi Lista de comenzi din memorie care trebuie salvata.
     */
    public void salvareComenzi(List<Comanda> comenzi) {
        try (PrintWriter writerComenzi = new PrintWriter(new FileWriter(COMENZI_FILE));
             PrintWriter writerElemente = new PrintWriter(new FileWriter(ELEMENTE_FILE))) {

            for (Comanda c : comenzi) {
                // Scriem comanda principala
                writerComenzi.println(c.getId() + SEPARATOR + c.getData());

                // Scriem elementele ei
                for (ElementComanda el : c.getElemente()) {
                    writerElemente.println(
                            c.getId() + SEPARATOR +
                                    el.getProdus().getId() + SEPARATOR +
                                    el.getCantitate()
                    );
                }
            }
        } catch (IOException e) {
            System.err.println("Eroare la salvarea comenzilor: " + e.getMessage());
        }
    }

}