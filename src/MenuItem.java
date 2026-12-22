/** One item on the cafe menu. */
public class MenuItem {
    int id;
    String name;
    int price;   // in PKR
    int stock;

    MenuItem(int id, String name, int price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }
}
