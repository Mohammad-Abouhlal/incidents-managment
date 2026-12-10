package com.csv.csvimport.api;

import com.csv.csvimport.domain.*;
import com.csv.csvimport.repository.WorkLocationRepository;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/work-locations")
public class WorkLocationController {
 private final WorkLocationRepository repository;
 public WorkLocationController(WorkLocationRepository repository){this.repository=repository;}
 public record WorkLocationRequest(String name,FederalState federalState,String municipalityCode){}
 public record WorkLocationResponse(Long id,String name,FederalState federalState,String municipalityCode,boolean active){}
 @GetMapping public List<WorkLocationResponse> all(){return repository.findAll().stream().map(w->new WorkLocationResponse(w.getId(),w.getName(),w.getFederalState(),w.getMunicipalityCode(),w.isActive())).toList();}
 @PostMapping public ResponseEntity<WorkLocationResponse> create(@RequestBody WorkLocationRequest request){WorkLocation w=new WorkLocation(request.name(),request.federalState());w.setMunicipalityCode(request.municipalityCode());w=repository.save(w);return ResponseEntity.status(HttpStatus.CREATED).body(new WorkLocationResponse(w.getId(),w.getName(),w.getFederalState(),w.getMunicipalityCode(),w.isActive()));}
}

