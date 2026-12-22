/**
 * SINGLY LINKED LIST - used for the customer's cart.
 * Every node points only to the next node. We add at the end.
 */
public class CartList {

    private class Node {
        OrderLine line;
        Node next;

        Node(OrderLine line) {
            this.line = line;
            this.next = null;
        }
    }

    private Node head = null;
    private int size = 0;

    /** Add a line at the end of the list. */
    void addLast(OrderLine line) {
        Node newNode = new Node(line);
        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }

    /** Remove one specific line. Returns true if it was found. */
    boolean remove(OrderLine target) {
        if (head == null) {
            return false;
        }
        if (head.line == target) {          // the first node
            head = head.next;
            size--;
            return true;
        }
        Node current = head;
        while (current.next != null) {
            if (current.next.line == target) {
                current.next = current.next.next;   // skip the removed node
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /** How many of this item are already in the cart. */
    int quantityOf(int itemId) {
        int sum = 0;
        Node current = head;
        while (current != null) {
            if (current.line.itemId == itemId) {
                sum = sum + current.line.quantity;
            }
            current = current.next;
        }
        return sum;
    }

    int total() {
        int sum = 0;
        Node current = head;
        while (current != null) {
            sum = sum + current.line.lineTotal();
            current = current.next;
        }
        return sum;
    }

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    void print() {
        if (head == null) {
            System.out.println("  (cart is empty)");
            return;
        }
        Node current = head;
        int number = 1;
        while (current != null) {
            OrderLine l = current.line;
            System.out.println("  " + number + ". " + l.quantity + " x " + l.name
                    + " @ PKR " + l.price + " = PKR " + l.lineTotal());
            current = current.next;
            number++;
        }
    }
}
