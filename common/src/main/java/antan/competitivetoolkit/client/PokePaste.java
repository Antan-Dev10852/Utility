package antan.competitivetoolkit.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PokePaste {
    private static final Pattern LINK =
            Pattern.compile("^(?:https?://)?(?:www\\.)?pokepast\\.es/([0-9a-fA-F]{1,32})(?:/\\S*)?$");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private PokePaste() {
    }

    public static Optional<String> linkId(String text) {
        Matcher matcher = LINK.matcher(text.strip());
        return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    public static CompletableFuture<String> fetch(String id) {
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://pokepast.es/" + id + "/raw"))
                .timeout(TIMEOUT)
                .build();
        return HttpClient.newBuilder().connectTimeout(TIMEOUT).build()
                .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException();
                    }
                    return response.body();
                });
    }
}
