package dev.rambris.fusly.controller;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Component
public class StringToOptionalInstantConverter implements Converter<String, Optional<Instant>> {
    @Override
    public Optional<Instant> convert(String source) {
        return Optional.ofNullable(source)
                .filter(s -> !s.isBlank())
                .flatMap(s -> {
                    try {
                        Instant instant = Instant.parse(s);
                        return Optional.of(instant);
                    } catch (Exception e) {
                        // Log the exception if needed
                        return Optional.empty();
                    }
                })
                .or(() -> Optional.ofNullable(source)
                        .filter(s -> !s.isBlank())
                        .flatMap(s -> {
                            try {
                                return Optional.of(LocalDateTime.parse(s));
                            } catch (Exception e) {
                                // Log the exception if needed
                                return Optional.empty();
                            }
                        })
                        .map(ldt -> ldt.atZone(ZoneId.systemDefault()).toInstant())
                );
    }
}
