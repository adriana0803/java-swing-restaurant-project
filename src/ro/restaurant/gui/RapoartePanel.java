package ro.restaurant.gui;

import ro.restaurant.service.RestaurantService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Panoul (JPanel) pentru tab-ul "Rapoarte".
 * Afiseaza un tabel cu topul produselor vandute si un buton de export.
 * (Cerinta 7)
 */
public class RapoartePanel extends JPanel {

    private RestaurantService service;
    private JTable tabelRapoarte;
    private DefaultTableModel tableModel;

    /**
     * Constructor pentru panoul de rapoarte.
     * @param service Referinta la serviciul de business pentru a prelua datele.
     */
    public RapoartePanel(RestaurantService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initPanouButoane();
        initTabelRapoarte();

        // Afisam raportul default la deschidere
        afiseazaRaportCeleMaiVandute();
    }

    /**
     * Metoda privata.
     * Initializeaza butoanele din partea de sus.
     */
    private void initPanouButoane() {
        JPanel panouButoane = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnRaportVandute = new JButton("Afiseaza Cele Mai Vandute");
        btnRaportVandute.addActionListener(e -> afiseazaRaportCeleMaiVandute());
        panouButoane.add(btnRaportVandute);

        JButton btnExportZilnic = new JButton("Export Vanzari Zilnice (Fisier)");
        btnExportZilnic.addActionListener(e -> exportaRaportZilnic());
        panouButoane.add(btnExportZilnic);

        add(panouButoane, BorderLayout.NORTH);
    }

    /**
     * Metoda privata.
     * Initializeaza tabelul pentru afisarea raportului.
     */
    private void initTabelRapoarte() {
        // Antet default, va fi suprascris
        tableModel = new DefaultTableModel(new Object[]{"Nume", "Valoare"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelRapoarte = new JTable(tableModel);
        tabelRapoarte.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(tabelRapoarte);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Metoda privata.
     * Apeleaza service-ul pentru a genera datele (Cerinta 3)
     * si populeaza tabelul cu topul produselor vandute.
     */
    private void afiseazaRaportCeleMaiVandute() {
        // Preluam datele (antet si matrice) din service
        Object[] rezultat = service.genereazaDateRaportCeleMaiVandute();

        String[] antet = (String[]) rezultat[0];
        Object[][] date = (Object[][]) rezultat[1];

        // Actualizam modelul tabelului cu noile date
        tableModel.setDataVector(date, antet);
    }

    /**
     * Metoda privata.
     * Apeleaza service-ul pentru a genera fisierul text cu vanzari zilnice.
     * (Cerinta 1 - Rapoarte)
     */
    private void exportaRaportZilnic() {
        // Generam un nume unic bazat pe data
        String numeFisier = "raport_vanzari_zilnice_" + LocalDate.now() + ".txt";

        try {
            service.genereazaRaportVanzariZilnice(numeFisier);
            JOptionPane.showMessageDialog(this,
                    "Raportul a fost generat cu succes!\nFisier: " + numeFisier,
                    "Export Finalizat",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            // Prindem exceptia de scriere (Cerinta 5)
            JOptionPane.showMessageDialog(this,
                    "Eroare la generarea raportului: " + e.getMessage(),
                    "Eroare Export",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}