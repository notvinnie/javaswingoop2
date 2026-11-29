import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Storage {
    private static final Path FILE   = Paths.get("pawcare-data.dat");
    private static final Path TEMP   = Paths.get("pawcare-data.tmp");
    private static final Path BACKUP = Paths.get("pawcare-data.bak");

    // everything that gets saved, bundled together
    public static class Data implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        public Map<String, User> accounts = new HashMap<>();
        public List<Pet> pets = new ArrayList<>();
        public List<Appointment> appointments = new ArrayList<>();
        public List<MedicalRecord> records = new ArrayList<>();
        public List<Bill> bills = new ArrayList<>();
    }

    public static void save(Main app) {
        Data data = new Data();
        data.accounts = app.accounts;
        data.pets = app.pets;
        data.appointments = app.appointments;
        data.records = app.records;
        data.bills = app.bills;

        // write to a temp file first, so a crash mid-save can't corrupt the real one
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(TEMP))) {
            out.writeObject(data);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
            return;
        }
        try {
            Files.move(TEMP, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    // returns true if saved data was found and loaded
    public static boolean load(Main app) {
        if (!Files.exists(FILE)) return false;

        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(FILE))) {
            Data data = (Data) in.readObject();

            app.accounts.putAll(data.accounts);
            app.pets.addAll(data.pets);
            app.appointments.addAll(data.appointments);
            app.records.addAll(data.records);
            app.bills.addAll(data.bills);

            // continue the ID numbering after the highest saved ID
            Pet.nextId = data.pets.stream().mapToInt(p -> p.id).max().orElse(0) + 1;
            Appointment.nextId = data.appointments.stream().mapToInt(a -> a.id).max().orElse(0) + 1;
            MedicalRecord.nextId = data.records.stream().mapToInt(r -> r.id).max().orElse(0) + 1;
            Bill.nextId = data.bills.stream().mapToInt(b -> b.id).max().orElse(0) + 1;
            return true;
        } catch (IOException | ClassNotFoundException e) {
            // unreadable file: keep a copy and start fresh instead of crashing
            System.err.println("Could not load data: " + e.getMessage());
            try {
                Files.move(FILE, BACKUP, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) { }
            return false;
        }
    }
}