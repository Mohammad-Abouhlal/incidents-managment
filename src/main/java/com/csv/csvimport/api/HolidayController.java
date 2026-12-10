package com.csv.csvimport.api;

import com.csv.csvimport.domain.FederalState;
import com.csv.csvimport.domain.Holiday;
import com.csv.csvimport.service.HolidayCalendarService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/holidays")
public class HolidayController {
 private final HolidayCalendarService holidays;
 public HolidayController(HolidayCalendarService holidays){this.holidays=holidays;}
 @GetMapping("/{year}") public List<Holiday> year(@PathVariable int year,@RequestParam FederalState state,@RequestParam(required=false) String municipalityCode){return holidays.getOrCreate(year,state,municipalityCode);}
}

