/**
 * STACK (linked list based) - used for the status history of an order.
 * Every change is pushed on top, so the newest change is always on top.
 */
public class HistoryStack {

    private class Node {
        String text;
        Node next;

        Node(String text, Node next) {
            this.text = text;
            this.next = next;
        }
    }

    private Node top = null;

    void push(String status) {
        String time = java.time.LocalTime.now().withNano(0).toString();
        top = new Node(time + "  " + status, top);   // new node goes on top
    }

    String pop() {
        if (top == null) {
            return null;
        }
        String text = top.text;
        top = top.next;
        return text;
    }

    String peek() {
        if (top == null) {
            return null;
        }
        return top.text;
    }

    /** Print from the top (newest) to the bottom (oldest). */
    void printNewestFirst() {
        Node current = top;
        while (current != null) {
            System.out.println("    " + current.text);
            current = current.next;
        }
    }
}
