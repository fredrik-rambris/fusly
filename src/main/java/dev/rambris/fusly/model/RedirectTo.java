package dev.rambris.fusly.model;

import java.net.URI;
import java.util.Optional;

public record RedirectTo(
        int urlId,
        int domainId,
        String domainName,
        String shortId,
        URI destination,
        int visits,
        Optional<Integer>maxVisits,
        int httpStatus
) {
}
