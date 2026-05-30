package conistentHashing;

import java.util.Collection;
import java.util.SortedMap;
import java.util.TreeMap;

public class ConsistentHashing<S> {

    private int numberOfReplicas;
    private SortedMap<Long,S> circle =
            new TreeMap<>();
    private HashFunction hashFunction;

    public ConsistentHashing(int numberOfReplicas, HashFunction hashFunction, Collection<S> servers) {
        this.numberOfReplicas = numberOfReplicas;
        this.hashFunction = hashFunction;

        for (S server: servers) add(server);
    }

    public void add(S server) {
        for (int i = 0; i < numberOfReplicas; i++) {
            Long key = hashFunction.hash(server.toString()+i);
            circle.put(key, server);
        }
    }

    public void remove(S server) {

    }

    public S get(Object request) {
        if (circle.isEmpty()) return null;

        Long key = hashFunction.hash(request);
        if (circle.containsKey(key)) return circle.get(key);

        SortedMap<Long,S> tailMap = circle.tailMap(key);
        if (tailMap.isEmpty()) circle.firstEntry();
        return tailMap.firstEntry().getValue();
    }

}

