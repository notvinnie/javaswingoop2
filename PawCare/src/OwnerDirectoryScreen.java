import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.util.Comparator;

public class OwnerDirectoryScreen {
    private JPanel mainPanel;
    private JTextField searchField;
    private JTable ownerTable;
    private JButton backButton;

    private final Main app;
    private final DefaultTableModel model;

    public OwnerDirectoryScreen(Main app) {
        this.app = app;

        model = new DefaultTableModel(new String[]{"Full Name", "Username", "Phone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // view-only
            }
        };
        ownerTable.setModel(model);
        ownerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // filter the table as the user types
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { loadRows(); }
            public void removeUpdate(DocumentEvent e)  { loadRows(); }
            public void changedUpdate(DocumentEvent e) { loadRows(); }
        });

        backButton.addActionListener(e -> app.goHome());
    }

    // called every time the screen is opened
    public void refresh() {
        searchField.setText("");
        loadRows();
    }

    private void loadRows() {
        String query = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);

        app.accounts.values().stream()
                .filter(u -> u.role == Role.PET_OWNER)
                .filter(u -> query.isEmpty()
                        || u.fullName.toLowerCase().contains(query)
                        || u.username.toLowerCase().contains(query))
                .sorted(Comparator.comparing((User u) -> u.fullName.toLowerCase()))
                .forEach(u -> model.addRow(new Object[]{
                        u.fullName, u.username, u.phone.isEmpty() ? "-" : u.phone}));
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}