import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Hotel {
    private final Path file = Paths.get("bookings.csv");
    private final List<Room> rooms = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public Hotel() throws IOException {
        for (int i = 1; i <= 5; i++) rooms.add(new Room(100 + i, Room.Category.STANDARD));
        for (int i = 1; i <= 3; i++) rooms.add(new Room(200 + i, Room.Category.DELUXE));
        for (int i = 1; i <= 2; i++) rooms.add(new Room(300 + i, Room.Category.SUITE));
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.trim().isEmpty()) bookings.add(Booking.fromCsv(line));
            }
        }
    }

    public List<Room> search(Room.Category category, LocalDate in, LocalDate out) {
        List<Room> free = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getCategory() == category && isFree(r.getNumber(), in, out)) free.add(r);
        }
        return free;
    }

    private boolean isFree(int room, LocalDate in, LocalDate out) {
        for (Booking b : bookings) {
            if (b.room == room && b.overlaps(in, out)) return false;
        }
        return true;
    }

    public Booking book(String guest, Room room, LocalDate in, LocalDate out,
                        String payment) throws IOException {
        int id = 1;
        for (Booking b : bookings) id = Math.max(id, b.id + 1);
        long amount = Booking.nights(in, out) * room.getCategory().price;
        Booking b = new Booking(id, guest, room.getNumber(), in, out, amount, payment);
        bookings.add(b);
        save();
        return b;
    }

    public Booking find(int id) {
        for (Booking b : bookings) {
            if (b.id == id) return b;
        }
        return null;
    }

    public void cancel(Booking b) throws IOException {
        bookings.remove(b);
        save();
    }

    public List<Booking> getBookings() { return bookings; }

    private void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) lines.add(b.toCsv());
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
