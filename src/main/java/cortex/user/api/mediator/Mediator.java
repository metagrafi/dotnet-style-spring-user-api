package cortex.user.api.mediator;

public interface Mediator {
    <TResponse> TResponse send(Object command);
}
