import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    static int nextId = 1;
    public enum Status { PENDING, CONFIRMED, CANCELLED }

    public final int id;
    public final String ownerUsername;
    public final Pet pet;
    public LocalDate date;
    public LocalTime time;
    public String reason;
    public Status status = Status.PENDING;
    public boolean reminderSent = false;    // desk has sent a reminder
    public boolean reminderShown = false;   // owner has seen it

    public Appointment(String ownerUsername, Pet pet, LocalDate date,
                       LocalTime time, String reason) {
        this.id = nextId++;
        this.ownerUsername = ownerUsername;
        this.pet = pet;
        this.date = date;
        this.time = time;
        this.reason = reason;
    }
}