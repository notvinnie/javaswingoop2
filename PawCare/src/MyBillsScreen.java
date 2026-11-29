import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MyBillsScreen {
    private JPanel mainPanel;
    private JTable billTable;
    private JButton payButton;
    private JButton backButton;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final Main app;
    private final DefaultTableModel model;
    private List<Bill> shown = new ArrayList<>();

    public MyBillsScreen(Main app) {
        this.app = app;

        model = new DefaultTableModel(
                new String[]{"Date", "Pet", "Diagnosis", "Amount", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        billTable.setModel(model);
        billTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        payButton.addActionListener(e -> pay());
        backButton.addActionListener(e -> app.goHome());
    }

    // called every time the screen is opened
    public void refresh() {
        shown.clear();
        for (Bill b : app.bills) {
            if (b.record.pet.ownerUsername.equals(app.currentUser.username)) {
                shown.add(b);
            }
        }
        shown.sort(Comparator.comparing((Bill b) -> b.date).reversed());

        model.setRowCount(0);
        for (Bill b : shown) {
            model.addRow(new Object[]{
                    b.date.format(DATE_FMT), b.record.pet.name, b.record.diagnosis,
                    Main.money(b.total()), b.paid ? "Paid" : "Unpaid"});
        }
    }

    // Pay Medical Bill
    private void pay() {
        int row = billTable.getSelectedRow();
        if (row < 0) {
            message("Select a bill first.");
            return;
        }
        Bill b = shown.get(row);
        if (b.paid) {
            message("That bill is already paid (" + b.paymentMethod + ").");
            return;
        }

        String breakdown = "Consultation: " + Main.money(b.consultationFee) + "\n"
                + "Medication: " + Main.money(b.medicationFee) + "\n"
                + "Other charges: " + Main.money(b.otherFee) + "\n"
                + "Total: " + Main.money(b.total()) + "\n\nPayment method:";

        String[] methods = {"Cash", "Credit/Debit Card", "GCash"};
        Object method = JOptionPane.showInputDialog(mainPanel, breakdown,
                "Pay bill for " + b.record.pet.name, JOptionPane.PLAIN_MESSAGE,
                null, methods, methods[0]);
        if (method == null) return;   // cancelled

        b.paid = true;
        b.paymentMethod = method.toString();
        message("Payment received. Thank you!\nPaid " + Main.money(b.total())
                + " via " + b.paymentMethod + ".");
        refresh();
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(mainPanel, text);
    }

    public JPanel getPanel() {
        return mainPanel;
    }
}