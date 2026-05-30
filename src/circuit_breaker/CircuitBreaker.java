package circuit_breaker;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

public class CircuitBreaker {

    enum State {
        CLOSED,
        OPEN,
        HALF_OPEN;
    }

    private AtomicReference<State> state = new AtomicReference<>(State.CLOSED);

    private Deque<Long> errorWindow;
    private ReentrantLock windowLock;

    private long windowDuration;
    private int thresholdRequests;
    private long coolOffPeriod;

    private AtomicLong circuitOpenTime;

    public CircuitBreaker(long windowDuration, int thresholdRequests, long coolOffPeriod) {
        this.windowDuration = windowDuration;
        this.thresholdRequests = thresholdRequests;
        this.coolOffPeriod = coolOffPeriod;

        errorWindow = new ArrayDeque<>();
        windowLock = new ReentrantLock();
    }

    public void handleSuccess() {
        //only one in-flight probe request will win the CAS and execute the logic inside the if-clause
        if (state.compareAndSet(State.HALF_OPEN, State.CLOSED)) {
            // ensures that clearing of errorWindow is thread-safe.
            try {
                windowLock.lock();
                errorWindow.clear();
            } finally {
                windowLock.unlock();
            }
        }

        // if the state is in CLOSED state, then ignore.
    }

    public void handleFailure() {

        State currentState = state.get();
        Long currTimestamp = System.currentTimeMillis();

        if (State.CLOSED.equals(currentState)) {
            try {
              windowLock.lock();

              errorWindow.addLast(currTimestamp);
              long cutOffTime = currTimestamp - windowDuration;

              while(!errorWindow.isEmpty() && errorWindow.peekFirst() < cutOffTime) {
                  errorWindow.pollFirst();
              }

              if (errorWindow.size() >= thresholdRequests) {
                  if (state.compareAndSet(State.CLOSED,State.OPEN)) {
                      circuitOpenTime.set(currTimestamp);
                  }
              }
            } finally {
                windowLock.unlock();
            }
        } else if (state.compareAndSet(State.HALF_OPEN, State.OPEN)) {
            circuitOpenTime.set(currTimestamp);
        }
    }

    public boolean allowRequest() {

        if (State.CLOSED.equals(state.get())) return true;

        else {
            long currtime = System.currentTimeMillis();
            if (currtime - circuitOpenTime.get() >= coolOffPeriod ) {
                if (state.compareAndSet(State.OPEN, State.HALF_OPEN)) return true;
                return false;
            } else {
                return false;
            }
        }
    }
}
