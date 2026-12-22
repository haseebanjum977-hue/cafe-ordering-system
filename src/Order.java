/** One order. It keeps its cart lines (a linked list) and its status history (a stack). */
public class Order {
    int id;
    String customer;
    String status;
    int total;
    CartList lines;
    HistoryStack history = new HistoryStack();

    Order(int id, String customer, CartList lines, int total) {
        this.id = id;
        this.customer = customer;
        this.lines = lines;
        this.total = total;
        setStatus("Pending");
    }

    /** Change the status and push it on the history stack. */
    void setStatus(String newStatus) {
        status = newStatus;
        history.push(newStatus);
    }
}
