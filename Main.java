import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        Hotel hotel = new Hotel();
        while (true) {
            System.out.println("\n=== Hotel Reservation System ===");
            System.out.println("1. Search and book");
            System.out.println("2. Cancel reservation");
            System.out.println("3. View booking details");
            System.out.println("4. View all bookings");
            System.out.println("5. Exit");
            switch (read("Choose an option: ")) {
                case "1": book(hotel); break;
                case "2": {
                    Booking b = find(hotel);
                    if (b != null && read("Cancel this booking? (y/n): ").equalsIgnoreCase("y")) {
                        hotel.cancel(b);
                        System.out.println("Cancelled. Rs." + b.amount + " refunded (simulated).");
                    }
                    break;
                }
                case "3": find(hotel); break;
                case "4":
                    if (hotel.getBookings().isEmpty()) System.out.println("No bookings.");
                    for (Booking b : hotel.getBookings()) System.out.println(b);
                    break;
                case "5": return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static String read(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int n = Integer.parseInt(read(prompt));
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) { }
            System.out.println("Invalid number.");
        }
    }

    private static LocalDate readDate(String prompt, LocalDate earliest) {
        while (true) {
            try {
                LocalDate d = LocalDate.parse(read(prompt + " (YYYY-MM-DD): "));
                if (!d.isBefore(earliest)) return d;
                System.out.println("Date must be " + earliest + " or later.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date.");
            }
        }
    }

    private static Booking find(Hotel hotel) {
        Booking b = hotel.find(readInt("Booking ID: ", 1, Integer.MAX_VALUE));
        System.out.println(b == null ? "Booking not found." : b.toString());
        return b;
    }

    private static void book(Hotel hotel) throws IOException {
        System.out.println("1. Standard  2. Deluxe  3. Suite");
        Room.Category category = Room.Category.values()[readInt("Category: ", 1, 3) - 1];
        LocalDate checkIn = readDate("Check-in", LocalDate.now());
        LocalDate checkOut = readDate("Check-out", checkIn.plusDays(1));

        List<Room> free = hotel.search(category, checkIn, checkOut);
        if (free.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }
        for (int i = 0; i < free.size(); i++) System.out.println((i + 1) + ". " + free.get(i));
        int choice = readInt("Pick a room (0 to go back): ", 0, free.size());
        if (choice == 0) return;
        Room room = free.get(choice - 1);

        String guest = "";
        while (guest.isEmpty()) guest = read("Guest name: ").replace(",", " ").trim();

        long total = Booking.nights(checkIn, checkOut) * category.price;
        System.out.println("Total: Rs." + total);
        System.out.println("Payment: 1. UPI  2. Card  3. Cancel");
        int method = readInt("Choose: ", 1, 3);
        if (method == 3) return;
        System.out.println("Processing payment (simulation)... Success!");
        Booking b = hotel.book(guest, room, checkIn, checkOut, method == 1 ? "UPI" : "Card");
        System.out.println("Confirmed: " + b);
    }
}
