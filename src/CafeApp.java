import java.util.Scanner;

/**
 * Cafe Ordering System - DSA version (console).
 * All data lives in memory. The data structures are in the other classes.
 *
 *  ARRAY              menu[], orders[], users[]
 *  SINGLY LINKED LIST CartList          (cart)
 *  DOUBLY LINKED LIST MenuBrowser       (browse menu next / previous)
 *  CIRCULAR LIST      SpecialsRing      (today's special)
 *  STACK (array)      UndoStack         (undo in cart)
 *  STACK (linked)     HistoryStack      (status history of an order)
 *  DEQUE              PendingDeque      (pending orders, urgent order)
 *  LINEAR QUEUE       PreparingQueue    (orders being prepared)
 *  CIRCULAR QUEUE     RecentQueue       (last 5 completed orders)
 *  SORTING            Sorter            (bubble, selection, insertion)
 *  SEARCHING          Searcher          (linear, binary)
 */
public class CafeApp {

    // ---------- ARRAYS: all the data ----------
    static MenuItem[] menu = new MenuItem[50];
    static int menuCount = 0;
    static int nextItemId = 1;

    static Order[] orders = new Order[200];
    static int orderCount = 0;
    static int nextOrderId = 1;

    static User[] users = new User[10];
    static int userCount = 0;

    // ---------- queues used by the staff ----------
    static PendingDeque pending = new PendingDeque();
    static PreparingQueue preparing = new PreparingQueue();
    static RecentQueue recent = new RecentQueue();

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadSampleData();
        System.out.println("==================================");
        System.out.println("   CAFE ORDERING SYSTEM (DSA)");
        System.out.println("==================================");
        System.out.println("Sample logins:  staff / staff123   ali / ali123   sara / sara123");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Login");
            System.out.println("2. Register as Customer");
            System.out.println("3. Exit");
            int choice = readInt("Enter choice: ");
            if (choice == 1) {
                login();
            } else if (choice == 2) {
                register();
            } else if (choice == 3) {
                running = false;
                System.out.println("Goodbye!");
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // =====================================================
    //  Sample data
    // =====================================================
    static void loadSampleData() {
        addMenuItem("Tea", 150, 20);
        addMenuItem("Coffee", 250, 15);
        addMenuItem("Burger", 450, 10);
        addMenuItem("Club Sandwich", 350, 8);
        addMenuItem("French Fries", 200, 25);
        addMenuItem("Chocolate Cake", 300, 5);
        addMenuItem("Pizza Slice", 400, 0);     // out of stock

        users[userCount++] = new User("staff", "staff123", "Staff");
        users[userCount++] = new User("ali", "ali123", "Customer");
        users[userCount++] = new User("sara", "sara123", "Customer");
    }

    static void addMenuItem(String name, int price, int stock) {
        menu[menuCount] = new MenuItem(nextItemId, name, price, stock);
        menuCount++;
        nextItemId++;
    }

    // =====================================================
    //  Login / register  (linear search in the users array)
    // =====================================================
    static void login() {
        String username = readText("Username: ");
        String password = readText("Password: ");
        for (int i = 0; i < userCount; i++) {
            if (users[i].username.equals(username) && users[i].password.equals(password)) {
                System.out.println("\nWelcome, " + username + "!");
                if (users[i].isStaff()) {
                    staffMenu(users[i]);
                } else {
                    customerMenu(users[i]);
                }
                return;
            }
        }
        System.out.println("Wrong username or password.");
    }

    static void register() {
        String username = readText("Choose username: ");
        String password = readText("Choose password (at least 4 characters): ");
        if (username.length() == 0 || password.length() < 4) {
            System.out.println("Username cannot be empty and the password needs at least 4 characters.");
            return;
        }
        for (int i = 0; i < userCount; i++) {
            if (users[i].username.equals(username)) {
                System.out.println("That username is already taken.");
                return;
            }
        }
        if (userCount == users.length) {
            System.out.println("No more users can be added.");
            return;
        }
        users[userCount] = new User(username, password, "Customer");
        userCount++;
        System.out.println("Registered. Welcome, " + username + "!");
        customerMenu(users[userCount - 1]);
    }

    // =====================================================
    //  CUSTOMER
    // =====================================================
    static void customerMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n========== CUSTOMER MENU ==========");
            System.out.println("1. View Menu (sorted)");
            System.out.println("2. Browse Menu One by One");
            System.out.println("3. Today's Special");
            System.out.println("4. Search Menu by Name");
            System.out.println("5. Place Order");
            System.out.println("6. My Orders / Track Order");
            System.out.println("7. Logout");
            int choice = readInt("Enter choice: ");
            if (choice == 1) {
                viewMenuSorted(true);
            } else if (choice == 2) {
                browseMenu();
            } else if (choice == 3) {
                todaysSpecial();
            } else if (choice == 4) {
                searchByName(true);
            } else if (choice == 5) {
                placeOrder(user);
            } else if (choice == 6) {
                myOrders(user);
            } else if (choice == 7) {
                loggedIn = false;
                System.out.println("Logged out.");
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    /** DOUBLY LINKED LIST: go forward and backward through the available items. */
    static void browseMenu() {
        MenuBrowser browser = new MenuBrowser();
        for (int i = 0; i < menuCount; i++) {
            if (menu[i].stock > 0) {
                browser.addLast(menu[i]);
            }
        }
        if (browser.isEmpty()) {
            System.out.println("The menu is empty.");
            return;
        }
        boolean browsing = true;
        while (browsing) {
            MenuItem item = browser.current();
            System.out.println("\n  [" + item.id + "] " + item.name + "   PKR " + item.price
                    + "   (stock " + item.stock + ")");
            String key = readText("n = next, p = previous, q = quit: ");
            if (key.equalsIgnoreCase("n")) {
                if (!browser.moveNext()) {
                    System.out.println("  This is the last item.");
                }
            } else if (key.equalsIgnoreCase("p")) {
                if (!browser.movePrevious()) {
                    System.out.println("  This is the first item.");
                }
            } else if (key.equalsIgnoreCase("q")) {
                browsing = false;
            } else {
                System.out.println("  Please enter n, p or q.");
            }
        }
    }

    /** CIRCULAR LINKED LIST: after the last special we come back to the first. */
    static void todaysSpecial() {
        SpecialsRing ring = new SpecialsRing();
        for (int i = 0; i < menuCount; i++) {
            if (menu[i].stock > 0) {
                ring.add(menu[i]);
            }
        }
        if (ring.isEmpty()) {
            System.out.println("There are no specials today.");
            return;
        }
        boolean looking = true;
        while (looking) {
            MenuItem item = ring.current();
            System.out.println("\n  TODAY'S SPECIAL: " + item.name + "   PKR " + item.price);
            String key = readText("n = next special (it never ends), q = quit: ");
            if (key.equalsIgnoreCase("n")) {
                ring.next();
            } else if (key.equalsIgnoreCase("q")) {
                looking = false;
            } else {
                System.out.println("  Please enter n or q.");
            }
        }
    }

    /** SINGLY LINKED LIST (cart) + ARRAY STACK (undo) + BINARY SEARCH (find the item). */
    static void placeOrder(User user) {
        System.out.println("\n---------- PLACE ORDER ----------");
        showMenuByAscendingId(true);

        CartList cart = new CartList();
        UndoStack undo = new UndoStack();
        System.out.println("\nEnter an item ID and a quantity.");
        System.out.println("Enter -1 to UNDO the last item, 0 to finish.");

        boolean adding = true;
        while (adding) {
            int itemId = readInt("\nItem ID (0 = finish, -1 = undo): ");
            if (itemId == 0) {
                adding = false;
            } else if (itemId == -1) {
                OrderLine last = undo.pop();                 // stack: last in, first out
                if (last == null) {
                    System.out.println("Nothing to undo.");
                } else {
                    cart.remove(last);
                    System.out.println("Removed: " + last.quantity + " x " + last.name);
                    System.out.println("Cart now:");
                    cart.print();
                }
            } else {
                // binary search needs the array sorted by ID
                MenuItem[] sorted = copyMenu();
                Sorter.insertionSortById(sorted, menuCount);
                int index = Searcher.binarySearchById(sorted, menuCount, itemId);
                if (index == -1) {
                    System.out.println("Item " + itemId + " is not on the menu.");
                    continue;
                }
                MenuItem item = sorted[index];
                int quantity = readInt("Quantity: ");
                if (quantity <= 0) {
                    System.out.println("Quantity must be more than zero.");
                } else if (item.stock == 0) {
                    System.out.println(item.name + " is not available.");
                } else if (cart.quantityOf(itemId) + quantity > item.stock) {
                    System.out.println("Only " + item.stock + " x " + item.name + " in stock.");
                } else {
                    OrderLine line = new OrderLine(item.id, item.name, quantity, item.price);
                    cart.addLast(line);
                    undo.push(line);
                    System.out.println("Cart now:");
                    cart.print();
                }
            }
        }

        if (cart.isEmpty()) {
            System.out.println("Cart is empty. Order not placed.");
            return;
        }

        // reduce the stock, save the order, and put it at the back of the pending deque
        for (int i = 0; i < menuCount; i++) {
            menu[i].stock = menu[i].stock - cart.quantityOf(menu[i].id);
        }
        Order order = new Order(nextOrderId, user.username, cart, cart.total());
        nextOrderId++;
        orders[orderCount] = order;
        orderCount++;
        pending.addLast(order);

        System.out.println("\nOrder placed successfully!");
        printOrder(order);
    }

    static void myOrders(User user) {
        System.out.println("\n---------- MY ORDERS ----------");
        boolean found = false;
        for (int i = 0; i < orderCount; i++) {           // linear search through the orders array
            if (orders[i].customer.equals(user.username)) {
                System.out.println("  Order #" + orders[i].id + "   " + orders[i].status
                        + "   PKR " + orders[i].total);
                found = true;
            }
        }
        if (!found) {
            System.out.println("You have no orders yet.");
            return;
        }
        int id = readInt("Order ID to track (0 = back): ");
        if (id == 0) {
            return;
        }
        Order order = findOrder(id);
        if (order == null || !order.customer.equals(user.username)) {
            System.out.println("Order not found.");
            return;
        }
        printOrder(order);
        System.out.println("Status history (newest first):");
        order.history.printNewestFirst();
    }

    // =====================================================
    //  STAFF
    // =====================================================
    static void staffMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n============= STAFF MENU =============");
            System.out.println(" 1. View All Menu Items (sorted)");
            System.out.println(" 2. Add Menu Item");
            System.out.println(" 3. Update Stock");
            System.out.println(" 4. Remove Menu Item");
            System.out.println(" 5. View Pending Orders");
            System.out.println(" 6. Start Preparing an Order (oldest or newest)");
            System.out.println(" 7. Make a Pending Order URGENT");
            System.out.println(" 8. Mark Next Preparing Order as Ready");
            System.out.println(" 9. Complete a Ready Order");
            System.out.println("10. Recently Completed Orders (last 5)");
            System.out.println("11. Search Menu by Name");
            System.out.println("12. Logout");
            int choice = readInt("Enter choice: ");
            if (choice == 1) {
                viewMenuSorted(false);
            } else if (choice == 2) {
                staffAddItem();
            } else if (choice == 3) {
                staffUpdateStock();
            } else if (choice == 4) {
                staffRemoveItem();
            } else if (choice == 5) {
                viewPending();
            } else if (choice == 6) {
                startPreparing();
            } else if (choice == 7) {
                makeUrgent();
            } else if (choice == 8) {
                markReady();
            } else if (choice == 9) {
                completeOrder();
            } else if (choice == 10) {
                System.out.println("\n---- LAST 5 COMPLETED ORDERS (oldest first) ----");
                if (recent.isEmpty()) {
                    System.out.println("  No completed orders yet.");
                } else {
                    recent.print();
                }
            } else if (choice == 11) {
                searchByName(false);
            } else if (choice == 12) {
                loggedIn = false;
                System.out.println("Logged out.");
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    static void staffAddItem() {
        String name = readText("Item name: ");
        int price = readInt("Price (PKR): ");
        int stock = readInt("Stock: ");
        if (name.length() == 0 || price <= 0 || stock < 0) {
            System.out.println("Name cannot be empty, price must be more than 0, stock cannot be negative.");
            return;
        }
        if (menuCount == menu.length) {
            System.out.println("The menu is full.");
            return;
        }
        addMenuItem(name, price, stock);
        System.out.println("Item added. ID: " + (nextItemId - 1));
    }

    static void staffUpdateStock() {
        int id = readInt("Item ID: ");
        int index = findMenuIndexById(id);
        if (index == -1) {
            System.out.println("Item not found.");
            return;
        }
        int stock = readInt("New stock for " + menu[index].name + ": ");
        if (stock < 0) {
            System.out.println("Stock cannot be negative.");
            return;
        }
        menu[index].stock = stock;
        System.out.println("Stock updated.");
    }

    /** Remove from the array: move every later item one place to the left. */
    static void staffRemoveItem() {
        int id = readInt("Item ID to remove: ");
        int index = findMenuIndexById(id);
        if (index == -1) {
            System.out.println("Item not found.");
            return;
        }
        for (int i = index; i < menuCount - 1; i++) {
            menu[i] = menu[i + 1];
        }
        menu[menuCount - 1] = null;
        menuCount--;
        System.out.println("Item removed.");
    }

    static void viewPending() {
        System.out.println("\n------- PENDING ORDERS (front = oldest) -------");
        if (pending.isEmpty()) {
            System.out.println("  No pending orders.");
        } else {
            pending.print();
        }
        System.out.println("\n------- BEING PREPARED (first in, first out) -------");
        if (preparing.isEmpty()) {
            System.out.println("  Nothing is being prepared.");
        } else {
            preparing.print();
        }
    }

    /** DEQUE: take from the front (oldest) or the back (newest). Then LINEAR QUEUE: enqueue. */
    static void startPreparing() {
        if (pending.isEmpty()) {
            System.out.println("There are no pending orders.");
            return;
        }
        int which = readInt("1 = oldest order (front), 2 = newest order (back): ");
        Order order;
        if (which == 1) {
            order = pending.removeFirst();
        } else if (which == 2) {
            order = pending.removeLast();
        } else {
            System.out.println("Invalid choice.");
            return;
        }
        order.setStatus("Preparing");
        preparing.enqueue(order);
        System.out.println("Order #" + order.id + " is now Preparing.");
    }

    /** DEQUE: move an order from the middle to the front. */
    static void makeUrgent() {
        if (pending.isEmpty()) {
            System.out.println("There are no pending orders.");
            return;
        }
        pending.print();
        int id = readInt("Order ID to make urgent: ");
        Order order = pending.removeById(id);
        if (order == null) {
            System.out.println("That order is not pending.");
            return;
        }
        pending.addFirst(order);
        System.out.println("Order #" + order.id + " moved to the front of the queue.");
    }

    /** LINEAR QUEUE: dequeue the order that has been waiting longest. */
    static void markReady() {
        Order order = preparing.dequeue();
        if (order == null) {
            System.out.println("No order is being prepared.");
            return;
        }
        order.setStatus("Ready");
        System.out.println("Order #" + order.id + " is now Ready.");
    }

    /** Find the order in the array, mark it Completed, and put it in the CIRCULAR QUEUE. */
    static void completeOrder() {
        int id = readInt("Order ID: ");
        Order order = findOrder(id);
        if (order == null) {
            System.out.println("Order not found.");
        } else if (!order.status.equals("Ready")) {
            System.out.println("Order #" + id + " is " + order.status + ". Only a Ready order can be completed.");
        } else {
            order.setStatus("Completed");
            recent.enqueue(order);
            System.out.println("Order #" + id + " is now Completed.");
        }
    }

    // =====================================================
    //  Menu helpers: sorting and searching
    // =====================================================

    /** Show the menu sorted the way the user chooses. */
    static void viewMenuSorted(boolean onlyAvailable) {
        System.out.println("\nSort by:  1 = Price (bubble sort)   2 = Name (selection sort)");
        System.out.println("          3 = Stock (insertion sort)   4 = ID (insertion sort)");
        int choice = readInt("Choose: ");
        MenuItem[] copy = copyMenu();          // sort a copy, keep the real menu as it is
        if (choice == 1) {
            Sorter.bubbleSortByPrice(copy, menuCount);
        } else if (choice == 2) {
            Sorter.selectionSortByName(copy, menuCount);
        } else if (choice == 3) {
            Sorter.insertionSortByStock(copy, menuCount);
        } else {
            Sorter.insertionSortById(copy, menuCount);
        }
        printMenu(copy, menuCount, onlyAvailable);
    }

    static void showMenuByAscendingId(boolean onlyAvailable) {
        MenuItem[] copy = copyMenu();
        Sorter.insertionSortById(copy, menuCount);
        printMenu(copy, menuCount, onlyAvailable);
    }

    /** LINEAR SEARCH by name (partial match, ignores upper/lower case). */
    static void searchByName(boolean onlyAvailable) {
        String text = readText("Name to search: ");
        if (text.length() == 0) {
            System.out.println("Please type something.");
            return;
        }
        boolean found = false;
        int index = Searcher.linearSearchByName(menu, menuCount, text, 0);
        while (index != -1) {
            MenuItem item = menu[index];
            if (!onlyAvailable || item.stock > 0) {
                System.out.println("  [" + item.id + "] " + item.name + "   PKR " + item.price
                        + "   stock " + item.stock);
                found = true;
            }
            index = Searcher.linearSearchByName(menu, menuCount, text, index + 1);
        }
        if (!found) {
            System.out.println("No item found for \"" + text + "\".");
        }
    }

    static MenuItem[] copyMenu() {
        MenuItem[] copy = new MenuItem[menu.length];
        for (int i = 0; i < menuCount; i++) {
            copy[i] = menu[i];
        }
        return copy;
    }

    static int findMenuIndexById(int id) {
        for (int i = 0; i < menuCount; i++) {
            if (menu[i].id == id) {
                return i;
            }
        }
        return -1;
    }

    static Order findOrder(int id) {
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].id == id) {
                return orders[i];
            }
        }
        return null;
    }

    // =====================================================
    //  Printing and input
    // =====================================================
    static void printMenu(MenuItem[] items, int n, boolean onlyAvailable) {
        System.out.println("\n--------------- MENU ---------------");
        System.out.printf("%-5s %-20s %-10s %-8s%n", "ID", "Name", "Price", "Stock");
        System.out.println("--------------------------------------------");
        int shown = 0;
        for (int i = 0; i < n; i++) {
            if (onlyAvailable && items[i].stock == 0) {
                continue;
            }
            System.out.printf("%-5d %-20s %-10s %-8d%n", items[i].id, items[i].name,
                    "PKR " + items[i].price, items[i].stock);
            shown++;
        }
        if (shown == 0) {
            System.out.println("No items to show.");
        }
    }

    static void printOrder(Order order) {
        System.out.println("\n--------- ORDER #" + order.id + " ---------");
        System.out.println("Customer: " + order.customer + "   Status: " + order.status);
        order.lines.print();
        System.out.println("TOTAL BILL: PKR " + order.total);
    }

    static String readText(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {          // input finished: leave the program
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    static int readInt(String prompt) {
        while (true) {
            String value = readText(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
