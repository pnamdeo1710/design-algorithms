package triberStack;

import java.util.concurrent.atomic.AtomicReference;

public class TriberStack<T> {

    AtomicReference<Node<T>> head = new AtomicReference<>();

    private class Node<T> {
        T value;
        Node<T> next;
        public Node(T value) {
            this.value = value;
        }
    }

    public void push(T val) {
        Node<T> newNode = new Node(val);
        Node<T> currHead;
        do{
            currHead = head.get();
            newNode.next = currHead;
        } while(!head.compareAndSet(currHead,newNode));
    }

    public T poll() {
        Node<T> currHead;
        Node<T> newNode;
        do {
            currHead = head.get();
            if (currHead == null) return null;
            newNode = currHead.next;
        } while(!head.compareAndSet(currHead,newNode));
        return currHead.value;
    }
}
