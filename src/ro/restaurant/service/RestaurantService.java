package ro.restaurant.service;

import ro.restaurant.exception.InvalidDataException;
import ro.restaurant.exception.StocInsuficientException;
import ro.restaurant.model.Comanda;
import ro.restaurant.model.ElementComanda;
import ro.restaurant.model.Produs;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Clasa de business (service layer).
 * Gestioneaza logica aplicatiei si operatiile pe datele din memorie.
 * Toate modificarile se fac in memorie (Cerinta 4).
 */
public class RestaurantService {

    /** Colectie (List) pentru meniu. Cerinta 3. */
    private List<Produs> meniu;
    /** Colectie (List) pentru comenzi. Cerinta 3. */
    private List<Comanda> comenzi;

    /** Masiv uni-dimensional (vector) pentru statistici. Cerinta 3. */
    private double[] vanzariZilnicePeLunaCurenta;

    private int urmatorulIdComanda = 1;

    /**
     * Constructor.
     * Initializeaza listele goale si vectorul de vanzari.
     */
    public RestaurantService() {
        this.meniu = new ArrayList<>();
        this.comenzi = new ArrayList<>();
        // Vector de 31 de elemente (zilele lunii)
        this.vanzariZilnicePeLunaCurenta = new double[31];
    }


    /**
     * Seteaza lista de meniu (folosit la incarcarea datelor).
     * @param meniu Lista de produse incarcata din fisier.
     */
    public void setMeniu(List<Produs> meniu) {
        this.meniu = meniu;
    }

    /**
     * Seteaza lista de comenzi (folosit la incarcarea datelor).
     * Dupa setare, recalculeaza statisticile (vanzari) si urmatorul ID valid.
     * @param comenzi Lista de comenzi incarcata din fisier.
     */
    public void setComenzi(List<Comanda> comenzi) {
        this.comenzi = comenzi;
        recalculeazaVanzariZilnice();
        actualizeazaUrmatorulId();
    }

    /** @return Lista curenta de produse (din memorie). */
    public List<Produs> getMeniu() { return meniu; }
    /** @return Lista curenta de comenzi (din memorie). */
    public List<Comanda> getComenzi() { return comenzi; }

    /**
     * Cauta un produs in meniul din memorie dupa ID.
     * Folosit la incarcarea comenzilor pentru a lega elementele de produse.
     *
     * @param id ID-ul produsului cautat.
     * @return Obiectul Produs gasit, sau null daca nu exista.
     */
    public Produs getProdusById(int id) {
        for (Produs p : meniu) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Adauga o comanda noua in lista din memorie.
     * Actualizeaza vectorul de vanzari zilnice.
     *
     * @param comanda Comanda de adaugat.
     */
    public void plaseazaComanda(Comanda comanda) {
        this.comenzi.add(comanda);

        // Actualizam vectorul de statistici (Cerinta 3)
        int ziua = comanda.getData().getDayOfMonth();
        if (comanda.getData().getMonth().equals(LocalDate.now().getMonth())) {
            vanzariZilnicePeLunaCurenta[ziua - 1] += comanda.getTotalComanda();
        }
    }

    /**
     * Scade stocul produselor din meniul aflat in memorie,
     * pe baza produselor dintr-o comanda nou plasata.
     *
     * @param comanda Comanda care tocmai a fost procesata.
     */
    public void scadeStoc(Comanda comanda) {
        for (ElementComanda el : comanda.getElemente()) {
            Produs produsComandat = el.getProdus();
            int cantitateComandata = el.getCantitate();

            // Gasim produsul corespunzator in lista de meniu
            Produs produsDinMeniu = getProdusById(produsComandat.getId());

            if (produsDinMeniu != null) {
                try {
                    // Apelam metoda din model care scade stocul
                    produsDinMeniu.scadeStoc(cantitateComandata);
                } catch (StocInsuficientException | InvalidDataException e) {
                    // Prindem exceptiile (Cerinta 5)
                    System.err.println("EROARE CRITICA la scaderea stocului: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Ofera un ID unic pentru urmatoarea comanda si il pregateste pe urmatorul.
     * @return ID-ul care trebuie folosit pentru noua comanda.
     */
    public int getUrmatorulIdComanda() {
        return urmatorulIdComanda++;
    }

    /**
     * Metoda privata.
     * Calculeaza urmatorul ID valid pe baza ID-ului maxim existent in lista de comenzi.
     * Asigura unicitatea ID-urilor la repornirea aplicatiei.
     */
    private void actualizeazaUrmatorulId() {
        if (comenzi.isEmpty()) {
            urmatorulIdComanda = 1;
        } else {
            // Gasim ID-ul maxim din lista si setam urmatorul ca max + 1
            int maxId = comenzi.stream().mapToInt(Comanda::getId).max().orElse(0);
            urmatorulIdComanda = maxId + 1;
        }
    }

    /**
     * Metoda privata.
     * Goleste si reface vectorul de vanzari zilnice pe baza listei de comenzi.
     * Folosita la incarcarea datelor.
     */
    private void recalculeazaVanzariZilnice() {
        this.vanzariZilnicePeLunaCurenta = new double[31];
        LocalDate azi = LocalDate.now();

        for (Comanda c : comenzi) {
            if (c.getData().getMonth().equals(azi.getMonth()) && c.getData().getYear() == azi.getYear()) {
                int ziua = c.getData().getDayOfMonth();
                vanzariZilnicePeLunaCurenta[ziua - 1] += c.getTotalComanda();
            }
        }
    }

    /**
     * Genereaza un fisier text (raport) cu vanzarile zilnice din luna curenta.
     * (Cerinta 1 - Rapoarte)
     *
     * @param numeFisier Numele fisierului de output.
     * @throws IOException Daca apar erori la scrierea fisierului.
     */
    public void genereazaRaportVanzariZilnice(String numeFisier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(numeFisier))) {
            writer.println("--- Raport Vanzari Zilnice (Luna Curenta) ---");
            writer.println("Data generarii: " + LocalDate.now());
            writer.println("----------------------------------------------");
            writer.println("Ziua | Total Vanzari (RON)");
            writer.println("----------------------------------------------");

            for (int i = 0; i < vanzariZilnicePeLunaCurenta.length; i++) {
                if (vanzariZilnicePeLunaCurenta[i] > 0) {
                    writer.printf("%-4d | %.2f%n", (i + 1), vanzariZilnicePeLunaCurenta[i]);
                }
            }
            writer.println("----------------------------------------------");
        }
    }

    /**
     * Genereaza datele necesare pentru tabelul de rapoarte (top produse vandute).
     * Foloseste o Colectie (Map) pentru a numara vanzarile (Cerinta 3).
     *
     * @return Un array de Object (Object[]) care contine:
     * - La index 0: Antetul tabelului (String[])
     * - La index 1: Datele tabelului (Masiv bi-dimensional Object[][], Cerinta 3)
     */
    public Object[] genereazaDateRaportCeleMaiVandute() {
        // Colectie Map (Cerinta 3)
        Map<Produs, Integer> vanzariProduse = new HashMap<>();

        // Calculam vanzarile
        for (Comanda c : comenzi) {
            for (ElementComanda el : c.getElemente()) {
                Produs p = el.getProdus();
                int cantitate = el.getCantitate();
                vanzariProduse.put(p, vanzariProduse.getOrDefault(p, 0) + cantitate);
            }
        }

        // Sortam lista descrescator dupa valoare (cantitate)
        List<Map.Entry<Produs, Integer>> sortedList = vanzariProduse.entrySet().stream()
                .sorted(Map.Entry.<Produs, Integer>comparingByValue().reversed())
                .collect(Collectors.toList());

        // Masiv uni-dimensional (String[]) - Cerinta 3
        String[] antet = {"ID Produs", "Nume Produs", "Cantitate Vanduta", "Total Valoare"};
        // Masiv bi-dimensional (Object[][]) - Cerinta 3
        Object[][] date = new Object[sortedList.size()][4];

        for (int i = 0; i < sortedList.size(); i++) {
            Map.Entry<Produs, Integer> entry = sortedList.get(i);
            Produs p = entry.getKey();
            int cantitate = entry.getValue();

            date[i][0] = p.getId();
            date[i][1] = p.getNume();
            date[i][2] = cantitate;
            date[i][3] = String.format("%.2f RON", p.getPret() * cantitate);
        }

        return new Object[]{antet, date};
    }
}