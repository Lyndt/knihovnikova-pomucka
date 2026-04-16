import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class KnihovnaFrame extends JFrame {
    private final Knihovna knihovna;
    private final DefaultTableModel tableModel;
    private final JTable vypujckyTable;
    private final JTextField nazevField;
    private final JTextField autorField;
    private final JComboBox<Kniha> knihaComboBox;
    private final JTextField zakaznikField;
    private final KalendarPanel kalendarPanel;
    private final JLabel statusLabel;

    public KnihovnaFrame(Knihovna knihovna) {
        this.knihovna = knihovna;

        setTitle("Sprava knihovny - SQLite databaze");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        nazevField = new JTextField(24);
        autorField = new JTextField(24);
        knihaComboBox = new JComboBox<>();
        knihaComboBox.setPreferredSize(new Dimension(260, 26));
        zakaznikField = new JTextField(24);
        kalendarPanel = new KalendarPanel();
        statusLabel = new JLabel();

        tableModel = new DefaultTableModel(new Object[]{"Nazev", "Autor", "Zakaznik", "Datum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vypujckyTable = new JTable(tableModel);
        vypujckyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vypujckyTable.getTableHeader().setReorderingAllowed(false);

        add(vytvorFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(vypujckyTable), BorderLayout.CENTER);
        add(vytvorAkcniPanel(), BorderLayout.SOUTH);

        obnovKnihyComboBox();
        obnovTabulku();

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
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JButton pridejKnihuButton = new JButton("Pridat knihu");
        pridejKnihuButton.addActionListener(e -> pridejKnihu());

        JButton vytvorVypujckuButton = new JButton("Vytvorit vypujcku");
        vytvorVypujckuButton.addActionListener(e -> vytvorVypujcku());

        JButton vratitButton = new JButton("Vratit vybranou");
        vratitButton.addActionListener(e -> vratVybranouVypujcku());

        panel.add(pridejKnihuButton);
        panel.add(vytvorVypujckuButton);
        panel.add(vratitButton);
        panel.add(statusLabel);
        return panel;
    }

    private void pridejKnihu() {
        try {
            knihovna.pridejKnihu(nazevField.getText(), autorField.getText());
            nazevField.setText("");
            autorField.setText("");
            obnovKnihyComboBox();
            obnovTabulku();
        } catch (IllegalArgumentException ex) {
            zobrazChybu(ex.getMessage());
        } catch (IllegalStateException ex) {
            zobrazChybu(ex.getMessage());
        }
    }

    private void vytvorVypujcku() {
        try {
            Kniha vybranaKniha = (Kniha) knihaComboBox.getSelectedItem();
            String datum = kalendarPanel.getSelectedDate().toString();
            knihovna.vytvorVypujcku(vybranaKniha, zakaznikField.getText(), datum);
            zakaznikField.setText("");
            kalendarPanel.setSelectedDate(java.time.LocalDate.now());
            obnovKnihyComboBox();
            obnovTabulku();
        } catch (IllegalArgumentException ex) {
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
            knihovna.vratVypujcku(selectedRow);
            obnovKnihyComboBox();
            obnovTabulku();
        } catch (IllegalArgumentException ex) {
            zobrazChybu(ex.getMessage());
        }
    }

    private void obnovKnihyComboBox() {
        knihaComboBox.removeAllItems();
        List<Kniha> dostupneKnihy = knihovna.getDostupneKnihy();
        for (Kniha kniha : dostupneKnihy) {
            knihaComboBox.addItem(kniha);
        }
    }

    private void obnovTabulku() {
        tableModel.setRowCount(0);
        for (Vypujcka vypujcka : knihovna.getVypujcky()) {
            tableModel.addRow(new Object[]{
                    vypujcka.getKniha().getNazev(),
                    vypujcka.getKniha().getAutor(),
                    vypujcka.getZakaznik(),
                    vypujcka.getDatum()
            });
        }
        statusLabel.setText("DB: " + knihovna.getPocetKnih()
                + " knih, " + knihovna.getPocetVypujcek()
                + " vypujcek | " + knihovna.getDatabazeInfo());
    }

    private void zobrazChybu(String zprava) {
        JOptionPane.showMessageDialog(this, zprava, "Chyba", JOptionPane.ERROR_MESSAGE);
    }

    public static void spust() {
        SwingUtilities.invokeLater(() -> {
            KnihovnaFrame frame = new KnihovnaFrame(new Knihovna());
            frame.setVisible(true);
        });
    }
}
