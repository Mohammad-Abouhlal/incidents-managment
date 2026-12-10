package com.csv.csvimport.integration;

import java.time.LocalDate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "holiday-api", url = "${app.external.base-url:http://localhost:9999}")
public interface HolidayApiClient {
    @GetMapping("/api/holidays/{date}")
    HolidayDto getHoliday(@PathVariable("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    record HolidayDto(String name, boolean holiday) { }
}
