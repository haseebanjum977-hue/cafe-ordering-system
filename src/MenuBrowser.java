/**
 * DOUBLY LINKED LIST - used to browse the menu one item at a time.
 * Every node has a next AND a previous pointer, so we can go forward and backward.
 */
public class MenuBrowser {

    private class Node {
        MenuItem item;
        Node next;
        Node prev;

        Node(MenuItem item) {
            this.item = item;
        }
    }

    private Node head = null;
    private Node tail = null;
    private Node current = null;

    /** Add an item at the end. */
    void addLast(MenuItem item) {
        Node newNode = new Node(item);
        if (head == null) {
            head = newNode;
            tail = newNode;
            current = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
    }

    boolean isEmpty() {
        return head == null;
    }

    MenuItem current() {
        return current.item;
    }

    /** Move to the next item. False if we are already at the last one. */
    boolean moveNext() {
        if (current.next == null) {
            return false;
        }
        current = current.next;
        return true;
    }

    /** Move to the previous item. False if we are already at the first one. */
    boolean movePrevious() {
        if (current.prev == null) {
            return false;
        }
        current = current.prev;
        return true;
    }
}
