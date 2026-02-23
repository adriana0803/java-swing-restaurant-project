package ro.restaurant.gui;

import ro.restaurant.model.Comanda;
import ro.restaurant.model.ElementComanda;
import ro.restaurant.model.Produs;
import ro.restaurant.service.DataManager;
import ro.restaurant.service.RestaurantService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;

/**
 * Fereastra principala a aplicatiei (JFrame).
 * Contine meniul principal, tab-urile (Comenzi, Meniu, Rapoarte) si
 * gestioneaza ciclul de viata al aplicatiei (incarcare/salvare).
 * (Cerinta 6 si 7)
 */
public class MainFrame extends JFrame {

    private RestaurantService service;
    private DataManager dataManager;

    private JTabbedPane tabbedPane;
    private RapoartePanel rapoartePanel;

    // Componente pentru tab-ul "Comenzi"
    private JTable comenziTable;
    private DefaultTableModel comenziTableModel;

    // Componente pentru tab-ul "Meniu"
    private JTable meniuTable;
    private DefaultTableModel meniuTableModel;


    /**
     * Constructor.
     * Initializeaza serviciile (DataManager, RestaurantService).
     * Apeleaza incarcarea datelor (Cerinta 2 - Restaurare).
     * Construieste UI-ul si ataseaza listener-ul de inchidere a ferestrei (Cerinta 2 - Salvare).
     */
    public MainFrame() {
        this.service = new RestaurantService();
        this.dataManager = new DataManager();

        // ---------- CERINTA 2 (Restaurare) ----------
        incarcareDate();

        initUI();
        refreshComenziTable();
        refreshMeniuTable();

        // ---------- CERINTA 2 (Salvare) ----------
        addWindowListener(new WindowAdapter() {
            /**
             * Intercepteaza evenimentul de inchidere a ferestrei.
             * Intreaba utilizatorul daca vrea sa salveze.
             */
            @Override
            public void windowClosing(WindowEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "Doriti sa salvati modificarile inainte de a iesi?",
                        "Confirmare Iesire",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (result == JOptionPane.YES_OPTION) {
                    salvareDate(); // Salveaza si inchide
                    System.exit(0);
                } else if (result == JOptionPane.NO_OPTION) {
                    System.exit(0); // Inchide fara a salva
                }
                // Daca e CANCEL, nu face nimic (nu inchide)
            }
        });
    }

    /**
     * Metoda privata.
     * Apeleaza DataManager pentru a incarca meniul si comenzile in memorie (in RestaurantService).
     * (Cerinta 2 - Restaurare)
     */
    private void incarcareDate() {
        // 1. Incarcam meniul
        service.setMeniu(dataManager.incarcareMeniu());
        // 2. Incarcam comenzile (care depind de meniu pentru a lega produsele)
        service.setComenzi(dataManager.incarcareComenzi(service));

        System.out.println("Date incarcate: " + service.getMeniu().size() + " produse, " + service.getComenzi().size() + " comenzi.");
    }

    /**
     * Metoda privata.
     * Apeleaza DataManager pentru a salva comenzile si meniul in fisiere CSV.
     * (Cerinta 2 - Salvare)
     */
    private void salvareDate() {
        dataManager.salvareMeniu(service.getMeniu());
        dataManager.salvareComenzi(service.getComenzi());
        System.out.println("Datele au fost salvate cu succes la inchidere.");
    }

    /**
     * Salveaza starea curenta a meniului (in special stocul) in fisierul CSV.
     * Este apelata de AdaugaComandaDialog dupa plasarea unei comenzi.
     */
    public void salveazaMeniuAcum() {
        dataManager.salvareMeniu(service.getMeniu());
        System.out.println("Stocul meniului a fost actualizat in meniu.csv.");
    }

    /**
     * Metoda privata.
     * Construieste interfata grafica (Meniuri, Tab-uri, Tabele).
     * (Cerinta 7)
     */
    private void initUI() {
        setTitle("Gestiune Restaurant");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Pentru a prinde evenimentul de inchidere
        setLocationRelativeTo(null);

        // Meniul de sus
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Fisier");
        JMenuItem saveItem = new JMenuItem("Salveaza Datele Acum");
        saveItem.addActionListener(e -> salvareDate());
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        JMenuItem exitItem = new JMenuItem("Iesire");
        exitItem.addActionListener(e -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));
        fileMenu.add(exitItem);

        JMenu gestiuneMenu = new JMenu("Gestiune");
        JMenuItem adaugaComandaItem = new JMenuItem("Adauga Comanda Noua...");
        adaugaComandaItem.addActionListener(e -> {
            // Deschide dialogul de adaugare comanda
            AdaugaComandaDialog dialog = new AdaugaComandaDialog(this, service);
            dialog.setVisible(true);
        });
        gestiuneMenu.add(adaugaComandaItem);

        menuBar.add(fileMenu);
        menuBar.add(gestiuneMenu);
        setJMenuBar(menuBar);

        // --- Tab-urile ---
        tabbedPane = new JTabbedPane();

        // --- Tab-ul Comenzi (cu JTable) ---
        String[] antetComenzi = {"ID Comanda", "Data", "Valoare Totala (RON)"};
        comenziTableModel = new DefaultTableModel(antetComenzi, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        comenziTable = new JTable(comenziTableModel);
        // Adaugam listener pentru dublu-click
        comenziTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    vizualizeazaDetaliiComanda();
                }
            }
        });
        JScrollPane comenziScrollPane = new JScrollPane(comenziTable);
        tabbedPane.addTab("Comenzi", comenziScrollPane);

        // --- Tab-ul Meniu ---
        String[] antetMeniu = {"ID Produs", "Nume", "Pret (RON)", "Stoc Curent"};
        meniuTableModel = new DefaultTableModel(antetMeniu, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        meniuTable = new JTable(meniuTableModel);
        JScrollPane meniuScrollPane = new JScrollPane(meniuTable);
        tabbedPane.addTab("Meniu", meniuScrollPane);

        // --- Tab-ul Rapoarte (Panel separat) ---
        rapoartePanel = new RapoartePanel(service);
        tabbedPane.addTab("Rapoarte", rapoartePanel);

        add(tabbedPane, BorderLayout.CENTER);
    }

    /**
     * Reimprospateaza (repopuleaza) tabelul "Meniu" cu datele curente din service.
     * Este apelata la pornire si dupa ce se plaseaza o comanda.
     */
    public void refreshMeniuTable() {
        // Stergem datele vechi
        meniuTableModel.setRowCount(0);

        // Adaugam randurile noi
        for (Produs p : service.getMeniu()) {
            meniuTableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNume(),
                    String.format("%.2f", p.getPret()),
                    p.getStoc()
            });
        }
    }

    /**
     * Reimprospateaza (repopuleaza) tabelul "Comenzi" cu datele curente din service.
     * Este apelata la pornire si dupa ce se plaseaza o comanda.
     */
    public void refreshComenziTable() {
        comenziTableModel.setRowCount(0);
        for (Comanda c : service.getComenzi()) {
            comenziTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getData().toString(),
                    String.format("%.2f", c.getTotalComanda())
            });
        }
    }

    /**
     * Metoda privata.
     * Afiseaza un JOptionPane cu detaliile comenzii selectate (la dublu-click in tabel).
     */
    private void vizualizeazaDetaliiComanda() {
        int selectedRow = comenziTable.getSelectedRow();
        if (selectedRow == -1) {
            return; // Nu e nimic selectat
        }
        // Luam ID-ul de pe randul selectat, coloana 0
        int comandaId = (Integer) comenziTableModel.getValueAt(selectedRow, 0);

        // Cautam comanda in service
        Comanda comandaSelectata = null;
        for (Comanda c : service.getComenzi()) {
            if (c.getId() == comandaId) {
                comandaSelectata = c;
                break;
            }
        }

        if (comandaSelectata != null) {
            // Construim mesajul de afisat
            StringBuilder detalii = new StringBuilder();
            detalii.append("Detalii Comanda ID: ").append(comandaId).append("\n");
            detalii.append("Data: ").append(comandaSelectata.getData().toString()).append("\n");
            detalii.append("---------------------------------\n");

            for (ElementComanda el : comandaSelectata.getElemente()) {
                detalii.append(String.format("%s - %d buc. x %.2f RON = %.2f RON\n",
                        el.getProdus().getNume(),
                        el.getCantitate(),
                        el.getProdus().getPret(),
                        el.getTotalElement()
                ));
            }

            detalii.append("---------------------------------\n");
            detalii.append("TOTAL: ").append(String.format("%.2f RON", comandaSelectata.getTotalComanda()));

            // Afisam mesajul intr-un JTextArea in interiorul unui JOptionPane
            JTextArea textArea = new JTextArea(detalii.toString());
            textArea.setEditable(false);
            JOptionPane.showMessageDialog(this,
                    new JScrollPane(textArea),
                    "Detalii Comanda",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}