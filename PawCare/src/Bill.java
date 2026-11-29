import java.time.LocalDate;

public class Bill implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    static int nextId = 1;

    public final int id;
    public final MedicalRecord record;
    public final double consultationFee;
    public final double medicationFee;
    public final double otherFee;
    public final LocalDate date;
    public boolean paid = false;
    public String paymentMethod = "";

    public Bill(MedicalRecord record, double consultationFee, double medicationFee,
                double otherFee, LocalDate date) {
        this.id = nextId++;
        this.record = record;
        this.consultationFee = consultationFee;
        this.medicationFee = medicationFee;
        this.otherFee = otherFee;
        this.date = date;
    }

    public double total() {
        return consultationFee + medicationFee + otherFee;
    }
}