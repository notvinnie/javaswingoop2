import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BillingScreen {
    private JPanel mainPanel;
    private JTable billingTable;
    private JButton computeButton;
    private JButton backButton;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final Main app;
    private final DefaultTableModel model;
    private List<MedicalRecord> shown = new ArrayList<>();

    public BillingScreen(Main app) {
        this.app = app;

        model = new DefaultTableModel(
                new String[]{"Date", "Pet", "Owner", "Diagnosis", "Bill", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        billingTable.setModel(model);
        billingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        computeButton.addActionListener(e -> computeBill());
        backButton.addActionListener(e -> app.goHome());
    }

    // called every time the screen is opened
    public void refresh() {
        shown = new ArrayList<>(app.records);
        shown.sort(Comparator.comparing((MedicalRecord r) -> r.date).reversed());

        model.setRowCount(0);
        for (MedicalRecord r : shown) {
            Bill b = app.billFor(r);
            String amount = b == null ? "-" : Main.money(b.total());
            String status = b == null ? "Not billed" : (b.paid ? "Paid" : "Unpaid");
            model.addRow(new Object[]{
                    r.date.format(DATE_FMT), r.pet.name,
                    app.ownerName(r.pet.ownerUsername), r.diagnosis, amount, status});
        }
    }

    // Compute Medical Bill
    private void computeBill() {
        int row = billingTable.getSelectedRow();
        if (row < 0) {
            message("Select a medical record first.");
            return;
        }
        MedicalRecord r = shown.get(row);
        if (app.billFor(r) != null) {
            message("That record already has a bill.");
            return;
        }

        JTextField consultField = new JTextField("500");
        JTextField medField = new JTextField("0");
        JTextField otherField = new JTextField("0");

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Treatment: " + r.treatment));
        form.add(new JLabel("Consultation fee"));
        form.add(consultField);
        form.add(new JLabel("Medication fee"));
        form.add(medField);
        form.add(new JLabel("Other charges"));
        form.add(otherField);

        int choice = JOptionPane.showConfirmDialog(mainPanel, form,
                "Bill for " + r.pet.name, JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;

        double consult, med, other;
        try {
            consult = Double.parseDouble(consultField.getText().trim());
            med = Double.parseDouble(medField.getText().trim());
            other = Double.parseDouble(otherField.getText().trim());
        } catch (NumberFormatException ex) {
            message("Please enter numbers only.");
            return;
        }
        if (consult < 0 || med < 0 || other < 0) {
            message("Amounts can't be negative.");
            return;
        }
        if (consult + med + other == 0) {
            message("The total can't be zero.");
            return;
        }

        Bill bill = new Bill(r, consult, med, other, LocalDate.now());
        app.bills.add(bill);
        message("Bill created.\nTotal: " + Main.money(bill.total()));
        refresh();
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(mainPanel, text);
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}