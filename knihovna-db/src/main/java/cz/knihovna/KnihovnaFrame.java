package cz.knihovna;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

public class KnihovnaFrame extends JFrame {
    private static final int VYPUJCKY_TAB_INDEX = 0;
    private static final int KNIHY_TAB_INDEX = 1;

    private final KnihovnaService knihovna;
    private final DefaultTableModel vypujckyTableModel;
    private final DefaultTableModel knihyTableModel;
    private final JTable vypujckyTable;
    private final JTable knihyTable;
    private final JTabbedPane tabs;
    private final JLabel statusLabel;
    private final JTextField nazevField;
    private final JTextField autorField;
    private final JComboBox<Kniha> knihaComboBox;
    private final JTextField zakaznikField;
    private final KalendarPanel kalendarPanel;
    private List<Vypujcka> zobrazeneVypujcky = new ArrayList<>();

    public KnihovnaFrame(KnihovnaService knihovna) {
        this.knihovna = knihovna;

        setTitle("Sprava knihovny s databazi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        nazevField = new JTextField(24);
        autorField = new JTextField(24);
        knihaComboBox = new JComboBox<>();
        knihaComboBox.setPreferredSize(new Dimension(260, 26));
        zakaznikField = new JTextField(24);
        kalendarPanel = new KalendarPanel();

        vypujckyTableModel = new DefaultTableModel(new Object[]{"Nazev", "Autor", "Zakaznik", "Datum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        knihyTableModel = new DefaultTableModel(new Object[]{"Nazev", "Autor", "Stav"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vypujckyTable = new JTable(vypujckyTableModel);
        vypujckyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vypujckyTable.getTableHeader().setReorderingAllowed(false);
        knihyTable = new JTable(knihyTableModel);
        knihyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        knihyTable.getTableHeader().setReorderingAllowed(false);
        tabs = vytvorTabulkyPanel();
        statusLabel = new JLabel();

        add(vytvorFormPanel(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(vytvorAkcniPanel(), BorderLayout.SOUTH);

        obnovKnihyComboBox();
        obnovTabulku();
        obnovTabulkuKnih();

        setMinimumSize(new Dimension(760, 480));
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel vytvorFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 8, 0);

        JPanel knihaPanel = new JPanel(new GridBagLayout());
        knihaPanel.setBorder(BorderFactory.createTitledBorder("Pridat knihu"));
        pridejPoleDoGridu(knihaPanel, 0, "Nazev:", nazevField);
        pridejPoleDoGridu(knihaPanel, 1, "Autor:", autorField);

        JPanel vypujckaPanel = new JPanel(new GridBagLayout());
        vypujckaPanel.setBorder(BorderFactory.createTitledBorder("Nova vypujcka"));
        pridejPoleDoGridu(vypujckaPanel, 0, "Kniha:", knihaComboBox);
        pridejPoleDoGridu(vypujckaPanel, 1, "Zakaznik:", zakaznikField);
        pridejPoleDoGridu(vypujckaPanel, 2, "Datum:", kalendarPanel);

        panel.add(knihaPanel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(vypujckaPanel, gbc);
        return panel;
    }

    private JTabbedPane vytvorTabulkyPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Vypujcky", new JScrollPane(vypujckyTable));
        tabbedPane.addTab("Knihy", new JScrollPane(knihyTable));
        tabbedPane.addTab("Databaze", vytvorDatabazePanel());
        return tabbedPane;
    }

    private JPanel vytvorDatabazePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JLabel("Data se ukladaji sem: " + Database.getDatabasePath()), BorderLayout.NORTH);
        return panel;
    }

    private void pridejPoleDoGridu(JPanel panel, int row, String popisek, java.awt.Component komponenta) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 8, 4, 8);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 0, 4, 8);

        panel.add(new JLabel(popisek), labelConstraints);
        panel.add(komponenta, fieldConstraints);
    }

    private JPanel vytvorAkcniPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));

        JButton pridejKnihuButton = new JButton("Pridat knihu");
        pridejKnihuButton.addActionListener(e -> pridejKnihu());

        JButton vytvorVypujckuButton = new JButton("Vytvorit vypujcku");
        vytvorVypujckuButton.addActionListener(e -> vytvorVypujcku());

        JButton vratitButton = new JButton("Vratit vybranou");
        vratitButton.addActionListener(e -> vratVybranouVypujcku());

        buttonsPanel.add(pridejKnihuButton);
        buttonsPanel.add(vytvorVypujckuButton);
        buttonsPanel.add(vratitButton);

        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(buttonsPanel, BorderLayout.EAST);
        return panel;
    }

    private void pridejKnihu() {
        try {
            knihovna.pridejKnihu(nazevField.getText(), autorField.getText());
            nazevField.setText("");
            autorField.setText("");
            obnovKnihyComboBox();
            obnovTabulkuKnih();
            tabs.setSelectedIndex(KNIHY_TAB_INDEX);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            zobrazChybu(ex.getMessage());
        }
    }

    private void vytvorVypujcku() {
        try {
            Kniha vybranaKniha = (Kniha) knihaComboBox.getSelectedItem();
            knihovna.vytvorVypujcku(vybranaKniha, zakaznikField.getText(), kalendarPanel.getSelectedDate());
            zakaznikField.setText("");
            kalendarPanel.setSelectedDate(java.time.LocalDate.now());
            obnovKnihyComboBox();
            obnovTabulku();
            obnovTabulkuKnih();
            tabs.setSelectedIndex(VYPUJCKY_TAB_INDEX);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            zobrazChybu(ex.getMessage());
        }
    }

    private void vratVybranouVypujcku() {
        int selectedRow = vypujckyTable.getSelectedRow();
        if (selectedRow < 0) {
            zobrazChybu("Nejdřív vyber výpůjčku v tabulce. Křišťálová koule dneska nepracuje.");
            return;
        }

        try {
            Vypujcka vybranaVypujcka = zobrazeneVypujcky.get(vypujckyTable.convertRowIndexToModel(selectedRow));
            knihovna.vratVypujcku(vybranaVypujcka.getId());
            obnovKnihyComboBox();
            obnovTabulku();
            obnovTabulkuKnih();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            zobrazChybu(ex.getMessage());
        }
    }

    private void obnovKnihyComboBox() {
        knihaComboBox.removeAllItems();
        for (Kniha kniha : knihovna.getDostupneKnihy()) {
            knihaComboBox.addItem(kniha);
        }
    }

    private void obnovTabulku() {
        zobrazeneVypujcky = knihovna.getVypujcky();
        vypujckyTableModel.setRowCount(0);
        for (Vypujcka vypujcka : zobrazeneVypujcky) {
            vypujckyTableModel.addRow(new Object[]{
                    vypujcka.getKniha().getNazev(),
                    vypujcka.getKniha().getAutor(),
                    vypujcka.getZakaznik(),
                    vypujcka.getDatum()
            });
        }
        aktualizujStatus();
    }

    private void obnovTabulkuKnih() {
        knihyTableModel.setRowCount(0);
        for (Kniha kniha : knihovna.getKnihy()) {
            knihyTableModel.addRow(new Object[]{
                    kniha.getNazev(),
                    kniha.getAutor(),
                    kniha.isVypujcena() ? "Vypujcena" : "Dostupna"
            });
        }
        aktualizujStatus();
    }

    private void aktualizujStatus() {
        statusLabel.setText("Nacteno z databaze: " + knihyTableModel.getRowCount()
                + " knih, " + vypujckyTableModel.getRowCount()
                + " vypujcek | " + Database.getDatabasePath());
    }

    private void zobrazChybu(String zprava) {
        JOptionPane.showMessageDialog(this, zprava, "Chyba", JOptionPane.ERROR_MESSAGE);
    }
}
