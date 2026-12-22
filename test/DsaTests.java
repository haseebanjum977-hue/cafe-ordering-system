/** Simple self-check for every data structure. Run it: java DsaTests */
public class DsaTests {
    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    static Order order(int id) {
        return new Order(id, "ali", new CartList(), 100);
    }

    static MenuItem[] sample() {
        MenuItem[] a = new MenuItem[5];
        a[0] = new MenuItem(5, "Tea", 150, 10);
        a[1] = new MenuItem(2, "burger", 450, 3);
        a[2] = new MenuItem(9, "Coffee", 250, 7);
        a[3] = new MenuItem(1, "Fries", 200, 0);
        a[4] = new MenuItem(7, "Cake", 300, 5);
        return a;
    }

    static String ids(MenuItem[] a) {
        String s = "";
        for (int i = 0; i < a.length; i++) s = s + a[i].id + " ";
        return s.trim();
    }

    public static void main(String[] args) {
        // singly linked list
        CartList cart = new CartList();
        OrderLine l1 = new OrderLine(1, "Tea", 2, 150);
        OrderLine l2 = new OrderLine(2, "Burger", 1, 450);
        OrderLine l3 = new OrderLine(1, "Tea", 1, 150);
        cart.addLast(l1); cart.addLast(l2); cart.addLast(l3);
        check("CartList: size and total", cart.size() == 3 && cart.total() == 900);
        check("CartList: quantityOf adds same item", cart.quantityOf(1) == 3);
        check("CartList: remove middle", cart.remove(l2) && cart.size() == 2 && cart.total() == 450);
        check("CartList: remove first and last", cart.remove(l1) && cart.remove(l3) && cart.isEmpty());
        check("CartList: remove from empty is false", !cart.remove(l1));

        // doubly linked list
        MenuBrowser b = new MenuBrowser();
        check("MenuBrowser: starts empty", b.isEmpty());
        b.addLast(new MenuItem(1, "A", 1, 1));
        b.addLast(new MenuItem(2, "B", 1, 1));
        b.addLast(new MenuItem(3, "C", 1, 1));
        check("MenuBrowser: starts at first", b.current().id == 1 && !b.movePrevious());
        check("MenuBrowser: next, next", b.moveNext() && b.moveNext() && b.current().id == 3);
        check("MenuBrowser: stops at the end", !b.moveNext());
        check("MenuBrowser: previous works", b.movePrevious() && b.current().id == 2);

        // circular linked list
        SpecialsRing r = new SpecialsRing();
        r.add(new MenuItem(1, "A", 1, 1));
        r.add(new MenuItem(2, "B", 1, 1));
        r.add(new MenuItem(3, "C", 1, 1));
        r.next(); r.next();
        check("SpecialsRing: third item", r.current().id == 3);
        r.next();
        check("SpecialsRing: wraps to first", r.current().id == 1);

        // array stack
        UndoStack u = new UndoStack();
        check("UndoStack: empty pop is null", u.isEmpty() && u.pop() == null);
        OrderLine[] lines = new OrderLine[10];
        for (int i = 0; i < 10; i++) { lines[i] = new OrderLine(i, "x", 1, 1); u.push(lines[i]); }
        boolean lifo = true;
        for (int i = 9; i >= 0; i--) if (u.pop() != lines[i]) lifo = false;
        check("UndoStack: last in first out (grows past 4)", lifo && u.isEmpty());

        // linked stack
        HistoryStack h = new HistoryStack();
        h.push("Pending"); h.push("Preparing");
        check("HistoryStack: peek is newest", h.peek().endsWith("Preparing"));
        check("HistoryStack: pop order", h.pop().endsWith("Preparing") && h.pop().endsWith("Pending") && h.pop() == null);

        // deque
        PendingDeque d = new PendingDeque();
        d.addLast(order(1)); d.addLast(order(2)); d.addLast(order(3)); d.addFirst(order(0));
        check("Deque: size 4", d.size() == 4);
        check("Deque: removeFirst", d.removeFirst().id == 0);
        check("Deque: removeLast", d.removeLast().id == 3);
        d.addLast(order(5)); d.addLast(order(6));      // 1 2 5 6
        check("Deque: removeById middle", d.removeById(5).id == 5 && d.size() == 3);
        check("Deque: removeById missing", d.removeById(99) == null);
        d.removeFirst(); d.removeFirst(); d.removeFirst();
        check("Deque: empty after removing all", d.isEmpty() && d.removeFirst() == null && d.removeLast() == null);
        d.addLast(order(7));
        check("Deque: works again after being empty", d.removeLast().id == 7);

        // linear queue
        PreparingQueue q = new PreparingQueue();
        q.enqueue(order(1)); q.enqueue(order(2)); q.enqueue(order(3));
        check("Queue: first in first out", q.dequeue().id == 1 && q.dequeue().id == 2);
        q.enqueue(order(4));
        check("Queue: keeps order", q.dequeue().id == 3 && q.dequeue().id == 4 && q.isEmpty());
        check("Queue: empty dequeue is null", q.dequeue() == null);

        // circular queue
        RecentQueue c = new RecentQueue();
        for (int i = 1; i <= 7; i++) c.enqueue(order(i));
        check("RecentQueue: keeps only 5", c.isFull());
        check("RecentQueue: oldest is 3 after 7 added", c.dequeue().id == 3);
        c.enqueue(order(8));
        check("RecentQueue: wraps around", c.dequeue().id == 4 && c.dequeue().id == 5
                && c.dequeue().id == 6 && c.dequeue().id == 7 && c.dequeue().id == 8 && c.isEmpty());

        // sorting
        MenuItem[] a = sample();
        Sorter.bubbleSortByPrice(a, 5);
        check("Bubble sort by price", ids(a).equals("5 1 9 7 2"));
        a = sample();
        Sorter.selectionSortByName(a, 5);
        check("Selection sort by name", ids(a).equals("2 7 9 1 5"));
        a = sample();
        Sorter.insertionSortByStock(a, 5);
        check("Insertion sort by stock", ids(a).equals("1 2 7 9 5"));
        a = sample();
        Sorter.insertionSortById(a, 5);
        check("Insertion sort by id", ids(a).equals("1 2 5 7 9"));
        MenuItem[] one = { new MenuItem(3, "A", 1, 1) };
        Sorter.bubbleSortByPrice(one, 1);
        Sorter.insertionSortById(new MenuItem[0], 0);
        check("Sorting: one and zero items", one[0].id == 3);

        // searching
        a = sample();
        check("Linear search: found", Searcher.linearSearchByName(a, 5, "COFF", 0) == 2);
        check("Linear search: not found", Searcher.linearSearchByName(a, 5, "pizza", 0) == -1);
        check("Linear search: next match", Searcher.linearSearchByName(a, 5, "r", 0) == 1
                && Searcher.linearSearchByName(a, 5, "r", 2) == 3);
        Sorter.insertionSortById(a, 5);
        boolean allFound = true;
        for (int i = 0; i < 5; i++) if (Searcher.binarySearchById(a, 5, a[i].id) != i) allFound = false;
        check("Binary search: finds every id", allFound);
        check("Binary search: missing ids", Searcher.binarySearchById(a, 5, 4) == -1
                && Searcher.binarySearchById(a, 5, 100) == -1 && Searcher.binarySearchById(a, 0, 1) == -1);

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
    }
}
