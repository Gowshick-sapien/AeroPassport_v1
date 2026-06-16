package com.aeropassport.controller;

import com.aeropassport.model.Part;
import com.aeropassport.repository.PartPassportRepository;
import com.aeropassport.repository.PartRepository;
import com.aeropassport.service.PartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {

    private final PartService partService;
    private final PartRepository partRepository;
    private final PartPassportRepository partPassportRepository;
    private final MongoTemplate mongoTemplate;

    @PostMapping
    public ResponseEntity<Part> registerPart(@RequestBody Part part) {
        log.info("[API] Registering new part: {}", part);
        Part registered = partService.registerPart(part);
        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Part>> getAllParts() {
        return ResponseEntity.ok(partRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Part> getPartById(@PathVariable String id) {
        return partRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<Part>> getPartsBySupplier(@PathVariable String supplierId) {
        log.info("[API] Querying parts for supplier ID: {}", supplierId);
        return ResponseEntity.ok(partRepository.findBySupplierId(supplierId));
    }

    @GetMapping("/batch/{batchNumber}")
    public ResponseEntity<List<Part>> getPartsByBatch(@PathVariable String batchNumber) {
        log.info("[API] Querying parts for batch number: {}", batchNumber);
        return ResponseEntity.ok(partRepository.findByBatchNumber(batchNumber));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Part> updatePart(@PathVariable String id, @RequestBody Part partDetails) {
        return partRepository.findById(id)
                .map(part -> {
                    part.setName(partDetails.getName());
                    part.setCategory(partDetails.getCategory());
                    part.setSupplierId(partDetails.getSupplierId());
                    part.setBatchNumber(partDetails.getBatchNumber());
                    part.setStatus(partDetails.getStatus());
                    Part updated = partRepository.save(part);
                    log.info("[API] Updated part: {}", updated);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePart(@PathVariable String id) {
        if (!partRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        partRepository.deleteById(id);
        
        // Cascade delete passport if exists
        partPassportRepository.findByPartId(id).ifPresent(passport -> {
            partPassportRepository.deleteById(passport.getId());
            log.info("[API] Cascade deleted passport {} associated with part {}", passport.getId(), id);
        });

        log.info("[API] Deleted part with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<String> dropPartsCollection() {
        log.info("[ADMIN API] Dropping parts and part_passports collections");
        mongoTemplate.dropCollection(Part.class);
        return ResponseEntity.ok("Parts collection dropped successfully.");
    }
}
