/** SORTING - three simple sorts on an array of menu items. */
public class Sorter {

    /** BUBBLE SORT by price (cheapest first). Compare neighbours and swap. */
    static void bubbleSortByPrice(MenuItem[] a, int n) {
        for (int pass = 0; pass < n - 1; pass++) {
            for (int i = 0; i < n - 1 - pass; i++) {
                if (a[i].price > a[i + 1].price) {
                    MenuItem temp = a[i];
                    a[i] = a[i + 1];
                    a[i + 1] = temp;
                }
            }
        }
    }

    /** SELECTION SORT by name (A to Z). Find the smallest and put it in place. */
    static void selectionSortByName(MenuItem[] a, int n) {
        for (int i = 0; i < n - 1; i++) {
            int smallest = i;
            for (int j = i + 1; j < n; j++) {
                if (a[j].name.compareToIgnoreCase(a[smallest].name) < 0) {
                    smallest = j;
                }
            }
            MenuItem temp = a[i];
            a[i] = a[smallest];
            a[smallest] = temp;
        }
    }

    /** INSERTION SORT by stock (lowest stock first). Insert each item into the sorted part. */
    static void insertionSortByStock(MenuItem[] a, int n) {
        for (int i = 1; i < n; i++) {
            MenuItem key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j].stock > key.stock) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    /** INSERTION SORT by ID (needed before binary search). */
    static void insertionSortById(MenuItem[] a, int n) {
        for (int i = 1; i < n; i++) {
            MenuItem key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j].id > key.id) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }
}
