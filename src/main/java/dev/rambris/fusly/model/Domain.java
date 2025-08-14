package dev.rambris.fusly.model;

import lombok.With;

import java.time.Instant;

@With
public record Domain(Integer domainId,
                     String name,
                     Boolean defaultDomain,
                     Instant insertedAt,
                     Instant updatedAt) {
    public Domain {
        if(defaultDomain==null) defaultDomain=false;
    }
}
