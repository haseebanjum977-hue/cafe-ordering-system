/**
 * STACK (array based) - used for UNDO in the cart.
 * Last in, first out: the last item added to the cart is the first one undone.
 */
public class UndoStack {

    private OrderLine[] data = new OrderLine[4];
    private int top = -1;       // index of the top element, -1 means empty

    void push(OrderLine line) {
        if (top == data.length - 1) {            // array is full: make it twice as big
            OrderLine[] bigger = new OrderLine[data.length * 2];
            for (int i = 0; i < data.length; i++) {
                bigger[i] = data[i];
            }
            data = bigger;
        }
        top++;
        data[top] = line;
    }

    OrderLine pop() {
        if (top == -1) {
            return null;
        }
        OrderLine line = data[top];
        data[top] = null;
        top--;
        return line;
    }

    boolean isEmpty() {
        return top == -1;
    }
}
