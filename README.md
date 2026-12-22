# Cafe Ordering System (DSA version)

A simple console app in plain Java. No database, no Maven, no libraries.
All data is kept in memory, and everything is built with the data structures from the course.

## Web interface

Open `index.html` in a browser to use the standalone web interface. It includes customer ordering and order tracking, plus staff menu and order-queue controls. The web version stores its demo data in the browser's local storage and does not connect to the Java console application or a server.

Demo logins: `staff / staff123`, `ali / ali123`, `sara / sara123`. Use **Create account** to register another customer.

The web interface is deployed to GitHub Pages by `.github/workflows/pages.yml` whenever changes are pushed to `main`. After the first deployment, GitHub displays the live URL in the repository's **Settings → Pages** section.

## How to run

You need Java 17 or newer. The program is in `src`, the tests are in `test`.

**VS Code:** open `src/CafeApp.java` and press **Run** above `main`.

**Terminal (from the project folder):**
```
javac -d out src/*.java
java -cp out CafeApp
```

**Tests:** `test/DsaTests.java` checks every data structure and prints PASS or FAIL (39 checks).
```
javac -d out src/*.java test/*.java
java -cp out DsaTests
```

Logins: `staff / staff123`, `ali / ali123`, `sara / sara123`. A new customer can also register.
The data starts again from the sample menu each time the program is started.

## Where each concept is used

| Concept | File | Where you see it in the app |
| --- | --- | --- |
| **Array** | `CafeApp` (`menu[]`, `orders[]`, `users[]`) | The menu, orders and users are arrays. Removing an item shifts the array left. |
| **Singly linked list** | `CartList` | The customer's cart (Place Order). |
| **Doubly linked list** | `MenuBrowser` | Customer menu 2: browse next / previous. |
| **Circular linked list** | `SpecialsRing` | Customer menu 3: Today's Special, "next" never ends. |
| **Stack (array)** | `UndoStack` | Enter `-1` in Place Order to undo the last cart item. |
| **Stack (linked list)** | `HistoryStack` | Track Order: status history, newest first. |
| **Deque** | `PendingDeque` | Pending orders. Staff 6: take oldest or newest. Staff 7: make an order urgent (moves to the front). |
| **Linear queue** | `PreparingQueue` | Orders being prepared. Staff 8 marks the one waiting longest as Ready (first in, first out). |
| **Circular queue** | `RecentQueue` | Staff 10: the last 5 completed orders. The oldest is dropped when full. |
| **Bubble sort** | `Sorter` | View menu sorted by price. |
| **Selection sort** | `Sorter` | View menu sorted by name. |
| **Insertion sort** | `Sorter` | View menu sorted by stock or ID. |
| **Linear search** | `Searcher` | Search menu by name (partial text); login. |
| **Binary search** | `Searcher` | Place Order finds the item by ID (the array is sorted by ID first). |

## Order flow

`Pending` (deque) -> `Preparing` (queue) -> `Ready` -> `Completed` (circular queue)

Rules kept from the SE project: an item must exist, be in stock and have enough stock (BR-1);
the cart cannot be empty (BR-2); status can only move forward (Pending, Preparing, Ready, Completed).
