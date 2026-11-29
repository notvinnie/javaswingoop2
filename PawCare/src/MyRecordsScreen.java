import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MyRecordsScreen {
    private JPanel mainPanel;
    private JTable recordTable;
    private JButton backButton;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final Main app;
    private final DefaultTableModel model;

    public MyRecordsScreen(Main app) {
        this.app = app;

        model = new DefaultTableModel(
                new String[]{"Date", "Pet", "Diagnosis", "Treatment", "Vet", "Notes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // owners can only view
            }
        };
        recordTable.setModel(model);
        recordTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        backButton.addActionListener(e -> app.goHome());
    }

    // called every time the screen is opened
    public void refresh() {
        List<MedicalRecord> mine = new ArrayList<>();
        for (MedicalRecord r : app.records) {
            if (r.pet.ownerUsername.equals(app.currentUser.username)) {
                mine.add(r);
            }
        }
        mine.sort(Comparator.comparing((MedicalRecord r) -> r.date).reversed());

        model.setRowCount(0);
        for (MedicalRecord r : mine) {
            model.addRow(new Object[]{
                    r.date.format(DATE_FMT), r.pet.name, r.diagnosis,
                    r.treatment, r.vetName, r.notes.isEmpty() ? "-" : r.notes});
        }
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}