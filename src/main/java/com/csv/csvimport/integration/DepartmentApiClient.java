package com.csv.csvimport.integration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name="department-api",url="${app.external.base-url:http://localhost:9999}")
public interface DepartmentApiClient {
    @GetMapping("/api/departments/{departmentId}")
    DepartmentDto getDepartment(@PathVariable("departmentId") Long departmentId);

    record DepartmentDto(String name) { }
}
