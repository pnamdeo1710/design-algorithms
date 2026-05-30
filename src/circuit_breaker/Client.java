package circuit_breaker;

public class Client {

    CircuitBreaker circuitBreaker;

    private void callDownstreamService() {
        if (!circuitBreaker.allowRequest()) {
            throw new UnsupportedOperationException("circuit breaker is currently not allowing any requests");
        }

        boolean isSucceeded = true; // = httpClient.send(request);
        if (isSucceeded) {
            circuitBreaker.handleSuccess();
        } else {
            circuitBreaker.handleFailure();
        }
    }
}
