package com.csv.csvimport.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("EmployeeDailyProcessing External-API-Integration: reale OpenFeign-Aufrufe gegen lokale WireMock-Endpunkte")
class EmployeeDailyProcessingExternalApiIT {
    private static final WireMockServer wireMock = new WireMockServer(0);

    @Autowired HolidayApiClient holidayApi;
    @Autowired WorkingTimeApiClient workingTimeApi;
    @Autowired DepartmentApiClient departmentApi;

    @DynamicPropertySource
    static void externalApiProperties(DynamicPropertyRegistry registry) {
        registry.add("app.external.base-url", () -> "http://localhost:" + wireMock.port());
    }

    @BeforeAll
    static void startLocalExternalApis() { wireMock.start(); }

    @AfterAll
    static void stopLocalExternalApis() { wireMock.stop(); }

    @Test
    @DisplayName("liefert bei HTTP 200 ein gültiges Feiertags-DTO über OpenFeign")
    void mapsSuccessfulHolidayResponse() {
        wireMock.stubFor(get(urlEqualTo("/api/holidays/2026-11-22"))
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"name\":\"Buß- und Bettag\",\"holiday\":true}")));

        HolidayApiClient.HolidayDto result = holidayApi.getHoliday(LocalDate.of(2026, 11, 22));

        assertThat(result.name()).isEqualTo("Buß- und Bettag");
        assertThat(result.holiday()).isTrue();
    }

    @Test
    @DisplayName("übersetzt einen HTTP-500-Fehler der Arbeitszeit-API in eine FeignException")
    void mapsWorkingTimeServerError() {
        wireMock.stubFor(get(urlEqualTo("/api/working-time/100/2026-11-22"))
                .willReturn(aResponse().withStatus(500).withBody("Internal Error")));

        assertThatThrownBy(() -> workingTimeApi.getWorkingTime(100L, LocalDate.of(2026, 11, 22)))
                .isInstanceOf(feign.FeignException.class);
    }

    @Test
    @DisplayName("übersetzt einen HTTP-404-Fehler der Department-API in eine FeignException")
    void mapsDepartmentNotFound() {
        wireMock.stubFor(get(urlEqualTo("/api/departments/10"))
                .willReturn(aResponse().withStatus(404).withBody("Not Found")));

        assertThatThrownBy(() -> departmentApi.getDepartment(10L))
                .isInstanceOf(feign.FeignException.class);
    }
}
