package com.aeropassport.controller;

import com.aeropassport.model.Event;
import com.aeropassport.model.Inspection;
import com.aeropassport.model.Part;
import com.aeropassport.model.PartPassport;
import com.aeropassport.repository.PartPassportRepository;
import com.aeropassport.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/passports")
@RequiredArgsConstructor
public class PartPassportController {

    private final PartPassportRepository partPassportRepository;
    private final PartRepository partRepository;

    @GetMapping
    public ResponseEntity<List<PartPassport>> getAllPassports() {
        return ResponseEntity.ok(partPassportRepository.findAll());
    }

    @GetMapping("/{partId}")
    public ResponseEntity<PartPassport> getPassportByPartId(@PathVariable String partId) {
        return partPassportRepository.findByPartId(partId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{partId}/inspections")
    public ResponseEntity<PartPassport> addInspection(
            @PathVariable String partId, 
            @RequestBody Inspection inspection) {
        
        Optional<PartPassport> passportOpt = partPassportRepository.findByPartId(partId);
        Optional<Part> partOpt = partRepository.findById(partId);

        if (passportOpt.isEmpty() || partOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PartPassport passport = passportOpt.get();
        Part part = partOpt.get();

        if (inspection.getDate() == null) {
            inspection.setDate(new Date());
        }

        // Add to embedded list
        passport.getInspections().add(inspection);

        // Update part status based on inspection result
        String newStatus = "Failed".equalsIgnoreCase(inspection.getResult()) ? "Failed" : "Inspected";
        part.setStatus(newStatus);
        partRepository.save(part);

        // Auto-append event
        Event event = Event.builder()
                .eventType("Inspected")
                .timestamp(new Date())
                .remarks("Logged " + inspection.getTestType() + " inspection. Result: " + 
                        inspection.getResult() + ". Inspector: " + inspection.getInspector())
                .statusAfterEvent(newStatus)
                .build();
        passport.getEvents().add(event);

        PartPassport savedPassport = partPassportRepository.save(passport);

        log.info("[AUDIT LOG] Logged inspection for part {}: {} -> {}", partId, inspection.getTestType(), inspection.getResult());
        System.out.println("[AUDIT LOG] Logged inspection for part " + partId + ": " + inspection.getTestType() + " -> " + inspection.getResult());

        return ResponseEntity.ok(savedPassport);
    }

    @PutMapping("/{partId}/readiness")
    public ResponseEntity<PartPassport> updateFlightReadiness(
            @PathVariable String partId, 
            @RequestParam String status, 
            @RequestParam(required = false) String remarks) {
        
        Optional<PartPassport> passportOpt = partPassportRepository.findByPartId(partId);

        if (passportOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PartPassport passport = passportOpt.get();
        passport.setFlightReadiness(status);
        if (remarks != null && !remarks.trim().isEmpty()) {
            passport.setRemarks(remarks);
        }

        // Auto-append event
        Event event = Event.builder()
                .eventType("ReadinessChange")
                .timestamp(new Date())
                .remarks("Flight readiness state changed to " + status + ". Remarks: " + remarks)
                .statusAfterEvent(status)
                .build();
        passport.getEvents().add(event);

        PartPassport savedPassport = partPassportRepository.save(passport);

        log.info("[AUDIT LOG] Updated flight readiness for part {} to {}", partId, status);
        System.out.println("[AUDIT LOG] Updated flight readiness for part " + partId + " to " + status);

        return ResponseEntity.ok(savedPassport);
    }

    @PostMapping("/{partId}/certifications")
    public ResponseEntity<PartPassport> addCertification(
            @PathVariable String partId, 
            @RequestParam String certification) {
        
        Optional<PartPassport> passportOpt = partPassportRepository.findByPartId(partId);

        if (passportOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        PartPassport passport = passportOpt.get();
        passport.getCertifications().add(certification);

        Event event = Event.builder()
                .eventType("Certified")
                .timestamp(new Date())
                .remarks("Added certification: " + certification)
                .statusAfterEvent(passport.getFlightReadiness())
                .build();
        passport.getEvents().add(event);

        PartPassport savedPassport = partPassportRepository.save(passport);
        log.info("[AUDIT LOG] Added certification for part {}: {}", partId, certification);
        System.out.println("[AUDIT LOG] Added certification for part " + partId + ": " + certification);

        return ResponseEntity.ok(savedPassport);
    }
}
