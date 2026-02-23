package ro.restaurant.gui;

import ro.restaurant.exception.InvalidDataException;
import ro.restaurant.exception.StocInsuficientException;
import ro.restaurant.model.Comanda;
import ro.restaurant.model.ElementComanda;
import ro.restaurant.model.Produs;
import ro.restaurant.service.RestaurantService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Fereastra de dialog (JDialog) pentru adaugarea unei comenzi noi.
 * Permite utilizatorului sa selecteze produse, sa le adauge intr-un cos
 * si sa plaseze comanda.
 * (Cerinta 7)
 */
public class AdaugaComandaDialog extends JDialog {

    private RestaurantService service;
    private MainFrame ownerFrame; // Referinta la MainFrame pentru a-l notifica

    // Componente GUI
    private JComboBox<Produs> comboProduse;
    private JSpinner spinnerCantitate;
    private JTable tabelElemente;
    private DefaultTableModel tableModel;
    private JLabel labelTotal;

    /** Cosul de cumparaturi temporar, pana la plasarea comenzii. */
    private List<ElementComanda> elementeComandaCurenta;
    private double totalCurent = 0.0;

    /**
     * Constructor pentru dialog.
     *
     * @param owner Fereastra parinte (MainFrame), folosita pentru pozitionare si notificare.
     * @param service Referinta la serviciul de business pentru a accesa meniul si a plasa comanda.
     */
    public AdaugaComandaDialog(MainFrame owner, RestaurantService service) {
        super(owner, "Adauga Comanda Noua", true); // 'true' il face modal
        this.ownerFrame = owner;
        this.service = service;
        this.elementeComandaCurenta = new ArrayList<>();

        setSize(700, 400); // Latime marita pentru a incapea butonul
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        initForm();
        initTabel();
        initBottomPanel();

        populateComboProduse();
    }

    /**
     * Metoda privata.
     * Initializeaza panoul de sus (ComboBox, Spinner, Buton "Adauga Produs").
     */
    private void initForm() {
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Produs:"));
        comboProduse = new JComboBox<>();
        comboProduse.setPreferredSize(new Dimension(300, 25));
        formPanel.add(comboProduse);

        formPanel.add(new JLabel("Cantitate:"));
        spinnerCantitate = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1)); // Val min 1
        formPanel.add(spinnerCantitate);

        JButton btnAdaugaProdus = new JButton("Adauga Produs");
        btnAdaugaProdus.addActionListener(e -> adaugaProdusInComanda());
        formPanel.add(btnAdaugaProdus);

        add(formPanel, BorderLayout.NORTH);
    }

    /**
     * Metoda privata.
     * Initializeaza tabelul central (cosul de cumparaturi).
     */
    private void initTabel() {
        String[] antet = {"Produs", "Cantitate", "Pret Unitar", "Pret Total"};
        tableModel = new DefaultTableModel(antet, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabelul nu e editabil
            }
        };
        tabelElemente = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(tabelElemente);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Elemente Comanda"));
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Metoda privata.
     * Initializeaza panoul de jos (Label Total, Butoane "Plaseaza Comanda" / "Anuleaza").
     */
    private void initBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        labelTotal = new JLabel("Total Comanda: 0.00 RON");
        labelTotal.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(labelTotal, BorderLayout.WEST);

        JPanel butoanePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnPlaseaza = new JButton("Plaseaza Comanda");
        btnPlaseaza.addActionListener(e -> plaseazaComanda());
        butoanePanel.add(btnPlaseaza);

        JButton btnAnuleaza = new JButton("Anuleaza");
        btnAnuleaza.addActionListener(e -> setVisible(false)); // Inchide dialogul
        butoanePanel.add(btnAnuleaza);

        bottomPanel.add(butoanePanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Umple (sau reumple) JComboBox-ul cu produsele disponibile din meniu.
     * Foloseste toString() din clasa Produs pentru afisare.
     */
    public void populateComboProduse() {
        comboProduse.removeAllItems();
        for (Produs p : service.getMeniu()) {
            comboProduse.addItem(p);
        }
    }

    /**
     * Metoda privata.
     * Logica pentru butonul "Adauga Produs".
     * Valideaza stocul (Cerinta 5) si adauga in tabelul temporar (cosul de cumparaturi).
     */
    private void adaugaProdusInComanda() {
        Produs produsSelectat = (Produs) comboProduse.getSelectedItem();
        int cantitate = (Integer) spinnerCantitate.getValue();

        if (produsSelectat == null) {
            JOptionPane.showMessageDialog(this, "Va rugam selectati un produs.", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Verificam daca produsul e deja in cos, pentru a cumula cantitatea
            int cantitateInCos = 0;
            for (ElementComanda el : elementeComandaCurenta) {
                if (el.getProdus().equals(produsSelectat)) {
                    cantitateInCos += el.getCantitate();
                }
            }

            // Validare stoc (Cerinta 5)
            if (produsSelectat.getStoc() < (cantitate + cantitateInCos)) {
                throw new StocInsuficientException(
                        "Stoc insuficient pentru '" + produsSelectat.getNume() + "'.\n" +
                                "Stoc disponibil: " + produsSelectat.getStoc() + "\n" +
                                "Deja in comanda: " + cantitateInCos
                );
            }

            // Adaugam in lista temporara
            ElementComanda el = new ElementComanda(produsSelectat, cantitate);
            elementeComandaCurenta.add(el);

            // Adaugam in tabelul vizual
            tableModel.addRow(new Object[]{
                    el.getProdus().getNume(),
                    el.getCantitate(),
                    String.format("%.2f RON", el.getProdus().getPret()),
                    String.format("%.2f RON", el.getTotalElement())
            });

            // Actualizam totalul
            totalCurent += el.getTotalElement();
            labelTotal.setText(String.format("Total Comanda: %.2f RON", totalCurent));

            spinnerCantitate.setValue(1); // Resetam spinnerul

        } catch (InvalidDataException | StocInsuficientException ex) {
            // Prindem exceptiile noastre specifice (Cerinta 5)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Eroare Validare", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            // Exceptie standard (Cerinta 5)
            JOptionPane.showMessageDialog(this, "Cantitatea trebuie sa fie un numar valid.", "Eroare Format", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Metoda privata.
     * Logica pentru butonul "Plaseaza Comanda".
     * Trimite comanda la service, actualizeaza stocul, notifica MainFrame sa faca refresh
     * si salveaza noul stoc in CSV.
     */
    private void plaseazaComanda() {
        if (elementeComandaCurenta.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Comanda este goala.", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Cream obiectul Comanda
        int idComanda = service.getUrmatorulIdComanda();
        Comanda comandaNoua = new Comanda(idComanda, LocalDate.now());
        elementeComandaCurenta.forEach(comandaNoua::adaugaElement); // Adaugam elementele din cos

        // 2. Trimitem la service (memorie)
        service.plaseazaComanda(comandaNoua);

        // 3. Scadem stocul (memorie)
        service.scadeStoc(comandaNoua);

        JOptionPane.showMessageDialog(this, "Comanda " + idComanda + " a fost plasata cu succes!", "Succes", JOptionPane.INFORMATION_MESSAGE);

        // 4. Notificam MainFrame sa isi actualizeze tabelele
        ownerFrame.refreshComenziTable();
        ownerFrame.refreshMeniuTable();

        // 5. Notificam MainFrame sa salveze noul stoc in CSV
        ownerFrame.salveazaMeniuAcum();

        // 6. Repopulam combobox-ul din *acest* dialog (pentru a afisa noul stoc)
        populateComboProduse();

        // 7. Inchidem dialogul
        setVisible(false);
    }
}