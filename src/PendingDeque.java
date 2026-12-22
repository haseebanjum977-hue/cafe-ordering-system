/**
 * DEQUE (double-ended queue) - used for the pending orders.
 * New orders join at the back. Staff can take from the front (oldest) or the back (newest),
 * and an URGENT order can jump to the front.
 */
public class PendingDeque {

    private class Node {
        Order order;
        Node next;
        Node prev;

        Node(Order order) {
            this.order = order;
        }
    }

    private Node head = null;     // front
    private Node tail = null;     // back
    private int size = 0;

    void addFirst(Order order) {
        Node newNode = new Node(order);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    void addLast(Order order) {
        Node newNode = new Node(order);
        if (tail == null) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    Order removeFirst() {
        if (head == null) {
            return null;
        }
        Order order = head.order;
        head = head.next;
        if (head == null) {
            tail = null;
        } else {
            head.prev = null;
        }
        size--;
        return order;
    }

    Order removeLast() {
        if (tail == null) {
            return null;
        }
        Order order = tail.order;
        tail = tail.prev;
        if (tail == null) {
            head = null;
        } else {
            tail.next = null;
        }
        size--;
        return order;
    }

    /** Remove the order with this ID from anywhere in the deque. Null if not found. */
    Order removeById(int orderId) {
        Node current = head;
        while (current != null) {
            if (current.order.id == orderId) {
                if (current == head) {
                    return removeFirst();
                }
                if (current == tail) {
                    return removeLast();
                }
                current.prev.next = current.next;
                current.next.prev = current.prev;
                size--;
                return current.order;
            }
            current = current.next;
        }
        return null;
    }

    boolean isEmpty() {
        return size == 0;
    }

    int size() {
        return size;
    }

    void print() {
        Node current = head;
        int position = 1;
        while (current != null) {
            Order o = current.order;
            System.out.println("  " + position + ". Order #" + o.id + "  customer: " + o.customer
                    + "  total: PKR " + o.total);
            current = current.next;
            position++;
        }
    }
}
