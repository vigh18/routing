package com.example.routing.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoutingServiceTest {

    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        // Small synthetic graph:
        //   CZE - AUT - ITA
        //   CZE - DEU - AUT
        //   ISL (island, no borders)
        Map<String, List<String>> graph = Map.of(
                "CZE", List.of("AUT", "DEU"),
                "DEU", List.of("CZE", "AUT"),
                "AUT", List.of("CZE", "DEU", "ITA"),
                "ITA", List.of("AUT"),
                "ISL", List.of()
        );
        CountryDataService data = mock(CountryDataService.class);
        when(data.getAdjacency()).thenReturn(graph);
        routingService = new RoutingService(data);
    }

    @Test
    void findsShortestRoute() {
        assertThat(routingService.findRoute("CZE", "ITA"))
                .containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void sameOriginAndDestinationReturnsSingleton() {
        assertThat(routingService.findRoute("CZE", "CZE"))
                .containsExactly("CZE");
    }

    @Test
    void normalizesLowercaseInput() {
        assertThat(routingService.findRoute("cze", "ita"))
                .containsExactly("CZE", "AUT", "ITA");
    }

    @Test
    void noLandRouteToIslandThrows() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "ISL"))
                .isInstanceOf(RouteNotFoundException.class);
    }

    @Test
    void unknownCountryThrows() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "XXX"))
                .isInstanceOf(RouteNotFoundException.class);
    }
}
