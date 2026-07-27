# sendeez

Java SDK for the Sendeez transactional email API.

One dependency beyond the JDK: [Gson](https://github.com/google/gson), for
JSON — Java's standard library has no JSON parser. HTTP is done with the
built-in `java.net.http.HttpClient`.

```java
import io.github.sendeezhq.sendeez.*;
import java.util.List;

SendeezClient sendeez = new SendeezClient(System.getenv("SENDEEZ_API_KEY"));

sendeez.emails.send(
        new SendEmailInput(
                new Address("hello@example.com", "Example"),
                List.of(new Address("developer@example.com")),
                "Welcome",
                "Your account is ready."),
        "welcome-user-123") // idempotency key; pass null to have one generated
    .thenAccept(email -> System.out.println(email.id() + " " + email.status()));
```

## Errors and agent actions

Every method is async, returning a `CompletableFuture`. A failed future
completes exceptionally with a `CompletionException` wrapping a
`SendeezException`:

```java
sendeez.emails.send(input).exceptionally(throwable -> {
    Throwable cause = throwable.getCause(); // unwrap CompletionException
    if (cause instanceof SendeezException e) {
        System.out.printf("%s %s %s %s %s%n", e.getCode(), e.getParam(), e.getRequestId(), e.getAction(), e.getRetryAfter());
    }
    return null;
});
```

The SDK retries GET requests and mutations carrying an idempotency key after
network errors, `429`, or `5xx`. It never automatically retries an unsafe
mutation.

There's no per-call timeout parameter — set one on the whole client via
`Options.timeout` (default 30s).

## Testing

Implement the `Transport` interface to substitute a fake transport, the same
role `fetch`/`opener`/`transport` injection plays in the other SDKs:

```java
Transport fakeTransport = (method, url, headers, body) ->
        CompletableFuture.completedFuture(new TransportResponse(200, Map.of(), "{}".getBytes()));

Options options = new Options();
options.transport = fakeTransport;
SendeezClient client = new SendeezClient("sendeez_example_secret", options);
```
