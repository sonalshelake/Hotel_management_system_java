public class Room {
    public enum Category {
        STANDARD(2000), DELUXE(3500), SUITE(6000);

        public final int price;

        Category(int price) { this.price = price; }
    }

    private final int number;
    private final Category category;

    public Room(int number, Category category) {
        this.number = number;
        this.category = category;
    }

    public int getNumber() { return number; }
    public Category getCategory() { return category; }

    @Override
    public String toString() {
        return "Room " + number + " | " + category + " | Rs." + category.price + " per night";
    }
}
