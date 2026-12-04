package clientsoa;

import clientsoa.generated.ISupervision;
import clientsoa.generated.StatutServeur;
import clientsoa.generated.SupervisionWS;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FenetreSupervision extends JFrame {

    private ISupervision port;

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Nom", "Hôte", "Port", "État", "Latence (ms)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);
    private final JLabel resume = new JLabel("Aucune vérification pour le moment");
    private final JTextField champNom = new JTextField(10);
    private final JTextField champHote = new JTextField(12);
    private final JTextField champPort = new JTextField(5);
    private final JCheckBox auto = new JCheckBox("Actualisation auto (10 s)");
    private final JButton btnSupprimer = new JButton("Supprimer");
    private final Timer timer;

    public FenetreSupervision() {
        super("Supervision du Data Center");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 450);
        setLocationRelativeTo(null);

        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.setDefaultRenderer(Object.class, new RendeurCouleur());

        resume.setFont(new Font("SansSerif", Font.BOLD, 15));
        resume.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JButton btnActualiser = new JButton("Actualiser");
        btnActualiser.addActionListener(e -> actualiser());

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(btnActualiser);
        haut.add(auto);
        haut.add(resume);

        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(e -> ajouter());
        btnSupprimer.addActionListener(e -> supprimer());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(new JLabel("Nom :"));
        bas.add(champNom);
        bas.add(new JLabel("Hôte :"));
        bas.add(champHote);
        bas.add(new JLabel("Port :"));
        bas.add(champPort);
        bas.add(btnAjouter);
        bas.add(btnSupprimer);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        timer = new Timer(10_000, e -> actualiser());
        auto.addActionListener(e -> {
            if (auto.isSelected()) timer.start();
            else timer.stop();
        });

        actualiser();
    }

    private synchronized ISupervision getPort() {
        if (port == null) {
            port = new SupervisionWS().getSupervisionPort();
        }
        return port;
    }

    private void actualiser() {
        resume.setText("Vérification en cours...");
        resume.setForeground(Color.DARK_GRAY);

        new SwingWorker<List<StatutServeur>, Void>() {
            @Override
            protected List<StatutServeur> doInBackground() {
                return getPort().verifierTous();
            }

            @Override
            protected void done() {
                try {
                    afficher(get());
                } catch (Exception ex) {
                    port = null;
                    modele.setRowCount(0);
                    resume.setText("Service SOAP injoignable (ServeurJWS lancé ?)");
                    resume.setForeground(Color.RED);
                }
            }
        }.execute();
    }

    private void afficher(List<StatutServeur> liste) {
        modele.setRowCount(0);
        int up = 0, down = 0;
        for (StatutServeur s : liste) {
            boolean enMarche = "UP".equals(s.getEtat());
            if (enMarche) up++;
            else down++;
            modele.addRow(new Object[]{
                    s.getNom(), s.getHote(), s.getPort(), s.getEtat(),
                    enMarche ? s.getLatenceMs() : "-"
            });
        }
        resume.setText("Total : " + liste.size() + "  |  En marche : " + up + "  |  En panne : " + down);
        resume.setForeground(down > 0 ? new Color(180, 0, 0) : new Color(0, 130, 0));
    }

    private void ajouter() {
        String nom = champNom.getText().trim();
        String hote = champHote.getText().trim();
        int p;
        try {
            p = Integer.parseInt(champPort.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Port invalide");
            return;
        }
        if (nom.isEmpty() || hote.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nom et hôte obligatoires");
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                getPort().ajouterServeur(nom, hote, p);
                return null;
            }

            @Override
            protected void done() {
                champNom.setText("");
                champHote.setText("");
                champPort.setText("");
                actualiser();
            }
        }.execute();
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un serveur dans le tableau");
            return;
        }
        String nom = (String) modele.getValueAt(table.convertRowIndexToModel(ligne), 0);
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer « " + nom + " » ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                getPort().supprimerServeur(nom);
                return null;
            }

            @Override
            protected void done() {
                actualiser();
            }
        }.execute();
    }

    private static class RendeurCouleur extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            if (!sel) {
                Object etat = t.getValueAt(row, 3);
                c.setBackground("UP".equals(etat) ? new Color(198, 239, 206) : new Color(255, 199, 206));
                c.setForeground(Color.BLACK);
            }
            return c;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetreSupervision().setVisible(true));
    }
}