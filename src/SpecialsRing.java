/**
 * CIRCULAR LINKED LIST - used for "Today's Special".
 * The last node points back to the first node, so "next" never ends.
 */
public class SpecialsRing {

    private class Node {
        MenuItem item;
        Node next;

        Node(MenuItem item) {
            this.item = item;
        }
    }

    private Node last = null;      // we keep the LAST node; last.next is the first
    private Node current = null;
    private int size = 0;

    void add(MenuItem item) {
        Node newNode = new Node(item);
        if (last == null) {
            last = newNode;
            newNode.next = newNode;     // points to itself
            current = newNode;
        } else {
            newNode.next = last.next;   // new node points to the first node
            last.next = newNode;        // old last points to the new node
            last = newNode;
        }
        size++;
    }

    boolean isEmpty() {
        return size == 0;
    }

    int size() {
        return size;
    }

    MenuItem current() {
        return current.item;
    }

    /** Go to the next special. After the last one it goes back to the first. */
    void next() {
        current = current.next;
    }
}
