/**
 * CIRCULAR QUEUE (array based) - keeps only the last 5 completed orders.
 * The index wraps around with % so the array is reused.
 * When it is full, the oldest order is removed to make room.
 */
public class RecentQueue {

    private static final int CAPACITY = 5;
    private Order[] data = new Order[CAPACITY];
    private int front = 0;      // index of the oldest order
    private int count = 0;      // how many orders are stored

    boolean isFull() {
        return count == CAPACITY;
    }

    boolean isEmpty() {
        return count == 0;
    }

    Order dequeue() {
        if (isEmpty()) {
            return null;
        }
        Order order = data[front];
        data[front] = null;
        front = (front + 1) % CAPACITY;      // wrap around
        count--;
        return order;
    }

    void enqueue(Order order) {
        if (isFull()) {
            dequeue();                       // drop the oldest one
        }
        int rear = (front + count) % CAPACITY;   // wrap around
        data[rear] = order;
        count++;
    }

    void print() {
        for (int i = 0; i < count; i++) {
            Order o = data[(front + i) % CAPACITY];
            System.out.println("  " + (i + 1) + ". Order #" + o.id + "  customer: " + o.customer
                    + "  total: PKR " + o.total);
        }
    }
}
