/** One line of a cart or an order: "2 x Tea". */
public class OrderLine {
    int itemId;
    String name;
    int quantity;
    int price;   // price of one item

    OrderLine(int itemId, String name, int quantity, int price) {
        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    int lineTotal() {
        return quantity * price;
    }
}
