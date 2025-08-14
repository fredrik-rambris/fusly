package dev.rambris.fusly.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.With;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

@With
public record UrlConfig(Integer urlId,
                        int domainId,
                        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
                        String domainName,
                        String shortId,
                        URI destination,
                        Boolean active,
                        Optional<Instant> activeFrom,
                        Optional<Instant> activeTo,
                        Integer visits,
                        Optional<Integer> maxVisits,
                        int httpStatus,
                        Instant insertedAt,
                        Instant updatedAt
) {
    public UrlConfig {
        if (active == null) {
            active = false;
        }
    }
}
