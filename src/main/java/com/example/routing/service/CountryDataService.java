package com.example.routing.service;

import com.example.routing.model.Country;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads the country dataset once at startup and exposes an immutable adjacency
 * map (cca3 -> list of bordering cca3 codes) used by the routing algorithm.
 *
 * The data is fetched from the configured remote URL; if that fails for any
 * reason (e.g. no network), it falls back to the bundled classpath copy so the
 * service always starts.
 */
@Service
public class CountryDataService {

    private static final Logger log = LoggerFactory.getLogger(CountryDataService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${countries.data.url:https://raw.githubusercontent.com/mledoze/countries/master/countries.json}")
    private String dataUrl;

    @Value("${countries.data.fallback:countries.json}")
    private String fallbackResource;

    private Map<String, List<String>> adjacency = Collections.emptyMap();

    @PostConstruct
    void load() {
        List<Country> countries = fetchRemote();
        if (countries == null) {
            countries = loadFromClasspath();
        }
        this.adjacency = buildAdjacency(countries);
        log.info("Loaded border data for {} countries", adjacency.size());
    }

    private List<Country> fetchRemote() {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(dataUrl))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();
            HttpResponse<byte[]> response =
                    client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200) {
                log.warn("Remote country data returned HTTP {}, falling back to bundled copy",
                        response.statusCode());
                return null;
            }
            return parse(response.body());
        } catch (Exception e) {
            log.warn("Failed to fetch remote country data ({}), falling back to bundled copy",
                    e.getMessage());
            return null;
        }
    }

    private List<Country> loadFromClasspath() {
        try (var in = new ClassPathResource(fallbackResource).getInputStream()) {
            return parse(in.readAllBytes());
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to load country data from remote URL or classpath fallback", e);
        }
    }

    private List<Country> parse(byte[] body) throws java.io.IOException {
        return objectMapper.readValue(body, new com.fasterxml.jackson.core.type.TypeReference<List<Country>>() {});
    }

    private Map<String, List<String>> buildAdjacency(List<Country> countries) {
        Map<String, List<String>> map = new HashMap<>();
        for (Country c : countries) {
            if (c.getCca3() != null) {
                map.put(c.getCca3(), List.copyOf(c.getBorders()));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    /** @return immutable adjacency map: cca3 -> bordering cca3 codes. */
    public Map<String, List<String>> getAdjacency() {
        return adjacency;
    }

    public boolean isKnownCountry(String cca3) {
        return adjacency.containsKey(cca3);
    }
}
