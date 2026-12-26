import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    final int id;
    final String guest;
    final int room;
    final LocalDate checkIn;
    final LocalDate checkOut;
    final long amount;
    final String payment;

    Booking(int id, String guest, int room, LocalDate checkIn, LocalDate checkOut,
            long amount, String payment) {
        this.id = id;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.amount = amount;
        this.payment = payment;
    }

    static long nights(LocalDate in, LocalDate out) {
        return ChronoUnit.DAYS.between(in, out);
    }

    boolean overlaps(LocalDate in, LocalDate out) {
        return in.isBefore(checkOut) && out.isAfter(checkIn);
    }

    String toCsv() {
        return id + "," + guest + "," + room + "," + checkIn + "," + checkOut
                + "," + amount + "," + payment;
    }

    static Booking fromCsv(String line) {
        String[] p = line.split(",");
        return new Booking(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]),
                LocalDate.parse(p[3]), LocalDate.parse(p[4]), Long.parseLong(p[5]), p[6]);
    }

    @Override
    public String toString() {
        return "Booking #" + id + " | " + guest + " | Room " + room + " | " + checkIn
                + " to " + checkOut + " | Rs." + amount + " paid by " + payment;
    }
}
