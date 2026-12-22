/**
 * LINEAR QUEUE (array based) - used for orders that are being prepared.
 * First in, first out: the order that started first is finished first.
 * front = index of the first order, rear = index of the last order.
 */
public class PreparingQueue {

    private Order[] data = new Order[100];
    private int front = 0;
    private int rear = -1;

    boolean isEmpty() {
        return front > rear;
    }

    boolean isFull() {
        return rear == data.length - 1;
    }

    boolean enqueue(Order order) {
        if (isFull()) {
            return false;
        }
        rear++;
        data[rear] = order;
        return true;
    }

    Order dequeue() {
        if (isEmpty()) {
            return null;
        }
        Order order = data[front];
        data[front] = null;
        front++;
        if (front > rear) {          // queue became empty: start again from the beginning
            front = 0;
            rear = -1;
        }
        return order;
    }

    void print() {
        for (int i = front; i <= rear; i++) {
            Order o = data[i];
            System.out.println("  " + (i - front + 1) + ". Order #" + o.id + "  customer: " + o.customer);
        }
    }
}
