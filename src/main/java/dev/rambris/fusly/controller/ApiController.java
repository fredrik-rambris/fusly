package dev.rambris.fusly.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.rambris.fusly.exception.NotFoundException;
import dev.rambris.fusly.model.Domain;
import dev.rambris.fusly.model.UrlConfig;
import dev.rambris.fusly.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ApiController {
    private final UrlRepository urlRepository;
    private final ObjectMapper objectMapper;

    @GetMapping("/url")
    public List<UrlConfig> listUrls() {
        log.info("GET /api/url");
        return urlRepository.listUrls();
    }

    @GetMapping("/url/{urlId:\\d+}")
    public UrlConfig getUrl(@PathVariable int urlId) {
        log.info("GET /api/url/{}", urlId);
        return urlRepository.getUrlById(urlId)
                .orElseThrow(NotFoundException::new);
    }

    @PostMapping("/url")
    public UrlConfig createUrl(@RequestBody UrlConfig urlConfig) {
        log.info("POST /api/url with data: {}", urlConfig);
        return urlRepository.insertUrl(urlConfig);
    }

    private Optional<Instant> getOptionalInstant(JsonNode json, String fieldName, Optional<Instant> defaultValue) {
        return json.has(fieldName) ? Optional.ofNullable(json.get(fieldName)).filter(JsonNode::isTextual).map(node -> {
            try {
                return objectMapper.treeToValue(node, Instant.class);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }) : defaultValue;
    }

    private static Optional<Integer> getOptionalInteger(JsonNode json, String fieldName, UrlConfig oldUrl) {
        return json.has(fieldName) ? Optional.ofNullable(json.get(fieldName)).filter(JsonNode::isNumber).map(JsonNode::asInt).filter(n -> n > 0) : oldUrl.maxVisits();
    }


    @PutMapping("/url/{urlId:\\d+}")
    public UrlConfig updateUrl(@PathVariable int urlId, @RequestBody JsonNode json) throws IOException {
        log.info("PUT /api/url/{} with data: {}", urlId, json);
        var oldUrl = getUrl(urlId);

        var updatedUrl = new UrlConfig(
                urlId,
                json.hasNonNull("domainId") ? json.get("domainId").asInt() : oldUrl.domainId(),
                json.hasNonNull("domainName") ? json.get("domainName").asText() : oldUrl.domainName(),
                json.hasNonNull("shortId") ? json.get("shortId").asText() : oldUrl.shortId(),
                json.hasNonNull("destination") ? objectMapper.treeToValue(json.get("destination"), java.net.URI.class) : oldUrl.destination(),
                json.hasNonNull("active") ? json.get("active").asBoolean() : oldUrl.active(),
                getOptionalInstant(json, "activeFrom", oldUrl.activeFrom()),
                getOptionalInstant(json, "activeTo", oldUrl.activeFrom()),
                oldUrl.visits(),
                getOptionalInteger(json, "maxVisits", oldUrl),
                json.hasNonNull("httpStatus") ? json.get("httpStatus").asInt() : oldUrl.httpStatus(),
                oldUrl.insertedAt(),
                oldUrl.updatedAt()
        );

        return urlRepository.updateUrl(updatedUrl);
    }

    @DeleteMapping("/url/{urlId:\\d+}")
    public void deleteUrl(@PathVariable int urlId) {
        log.info("DELETE /api/url/{}", urlId);
        urlRepository.deleteUrl(urlId);
    }


    //--------------------------------------------------------------------------------//

    @GetMapping("/domain")
    public List<Domain> listDomains() {
        log.info("GET /api/domain");
        return urlRepository.listDomains();
    }

    @PostMapping("/domain")
    public Domain createDomain(@RequestBody Domain domain) {
        log.info("POST /api/domain with data: {}", domain);
        return urlRepository.insertDomain(domain);
    }

    @PutMapping("/domain/{domainId:\\d+}")
    public Domain updateDomain(@PathVariable int domainId, @RequestBody Domain domain) {
        log.info("PUT /api/domain/{} with data: {}", domainId, domain);
        return urlRepository.updateDomain(domain.withDomainId(domainId));
    }

    @GetMapping("/domain/{domainId:\\d+}")
    public Domain getDomain(@PathVariable int domainId) {
        log.info("GET /api/domain/{}", domainId);
        return urlRepository.getDomainById(domainId)
                .orElseThrow(NotFoundException::new);
    }

    @DeleteMapping("/domain/{domainId:\\d+}")
    public void deleteDomain(@PathVariable int domainId) {
        log.info("DELETE /api/domain/{}", domainId);
        urlRepository.deleteDomain(domainId);
    }
}
