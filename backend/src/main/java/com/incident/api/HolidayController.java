package com.incident.api;

import com.incident.domain.FederalState;
import com.incident.domain.Holiday;
import com.incident.service.HolidayCalendarService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/holidays")
public class HolidayController {
 private final HolidayCalendarService holidays;
 public HolidayController(HolidayCalendarService holidays){this.holidays=holidays;}
 @GetMapping("/{year}") public List<Holiday> year(@PathVariable int year,@RequestParam FederalState state,@RequestParam(required=false) String municipalityCode){return holidays.getOrCreate(year,state,municipalityCode);}
}

