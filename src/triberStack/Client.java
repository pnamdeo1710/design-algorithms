package triberStack;

public class Client {

    static void main() {
        TriberStack<Integer> stack = new TriberStack<>();

        stack.push(10);
        stack.push(20);

        IO.println(stack.poll());
        IO.println(stack.poll());
    }
}
