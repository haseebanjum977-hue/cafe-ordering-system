/** SEARCHING - linear search and binary search. */
public class Searcher {

    /**
     * LINEAR SEARCH by name: check the items one by one, starting at index "start".
     * Returns the index of the next item whose name contains the text, or -1.
     */
    static int linearSearchByName(MenuItem[] a, int n, String text, int start) {
        String wanted = text.toLowerCase();
        for (int i = start; i < n; i++) {
            if (a[i].name.toLowerCase().contains(wanted)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * BINARY SEARCH by ID: the array MUST be sorted by ID.
     * Look at the middle, then throw away half of the array each time.
     */
    static int binarySearchById(MenuItem[] a, int n, int id) {
        int low = 0;
        int high = n - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (a[mid].id == id) {
                return mid;
            } else if (a[mid].id < id) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }
}
