package com.csv.csvimport.integration;

import java.time.LocalDate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="working-time-api",url="${app.external.base-url:http://localhost:9999}")
public interface WorkingTimeApiClient {
    @GetMapping("/api/working-time/{employeeId}/{date}")
    WorkingTimeDto getWorkingTime(@PathVariable("employeeId") Long employeeId, @PathVariable("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
    record WorkingTimeDto(int workedMinutes) { }
}
