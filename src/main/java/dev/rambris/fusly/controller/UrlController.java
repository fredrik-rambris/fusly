package dev.rambris.fusly.controller;

import dev.rambris.fusly.config.ApplicationConfiguration;
import dev.rambris.fusly.exception.NotFoundException;
import dev.rambris.fusly.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import java.net.URI;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UrlController {
    private final UrlRepository urlRepository;
    private final ApplicationConfiguration appConfig;

    @GetMapping("{slug:[\\w-]+}")
    public ResponseEntity<Object> handleSlugUrl(@PathVariable String slug, @RequestHeader HttpHeaders headers) {
        var domainName = Optional.ofNullable(headers.getFirst("Host"))
                .map(String::trim)
                .map(String::toLowerCase)
                .map(d -> d.split(":")[0])
                .filter(s -> !s.isEmpty())
                .filter(d -> !d.equals("localhost"))
                .orElse(null);

        var url = urlRepository.getRedirectUrl(domainName, slug);

        var result = url
                .map(r -> {
                    log.atInfo()
                            .setMessage("{} GET {}/{} -> {}")
                            .addArgument(r.httpStatus())
                            .addArgument(Optional.ofNullable(domainName).orElse("[default]"))
                            .addArgument(slug)
                            .addArgument(Optional.ofNullable(r.destination()).map(URI::toString).orElse("GONE"))
                            .addKeyValue("url_id", r.urlId())
                            .addKeyValue("domain_id", r.domainId())
                            .addKeyValue("visits", r.visits())
                            .addKeyValue("max_visits", r.maxVisits().orElse(null))
                            .log();
                    return ResponseEntity.status(r.httpStatus()).location(r.destination()).build();
                })
                .orElseThrow(() -> {
                    log.info("404 GET {}/{}", domainName, slug);
                    return new NotFoundException();
                });

        return result;
    }
}
