package com.aeropassport.controller;

import com.aeropassport.model.Event;
import com.aeropassport.model.Module;
import com.aeropassport.model.Part;
import com.aeropassport.model.PartPassport;
import com.aeropassport.repository.ModuleRepository;
import com.aeropassport.repository.PartPassportRepository;
import com.aeropassport.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleRepository moduleRepository;
    private final PartRepository partRepository;
    private final PartPassportRepository partPassportRepository;
    private final MongoTemplate mongoTemplate;

    @PostMapping
    public ResponseEntity<Module> createModule(@RequestBody Module module) {
        log.info("[API] Creating subsystem module: {}", module);
        Module saved = moduleRepository.save(module);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Module>> getAllModules() {
        return ResponseEntity.ok(moduleRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Module> getModuleById(@PathVariable String id) {
        return moduleRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Module> updateModule(@PathVariable String id, @RequestBody Module moduleDetails) {
        return moduleRepository.findById(id)
                .map(module -> {
                    module.setName(moduleDetails.getName());
                    module.setType(moduleDetails.getType());
                    module.setStatus(moduleDetails.getStatus());
                    module.setPartIds(moduleDetails.getPartIds());
                    Module updated = moduleRepository.save(module);
                    log.info("[API] Updated module: {}", updated);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable String id) {
        if (!moduleRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        moduleRepository.deleteById(id);
        log.info("[API] Deleted module with id: {}", id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{moduleId}/parts/{partId}")
    public ResponseEntity<Module> assignPartToModule(
            @PathVariable String moduleId, 
            @PathVariable String partId) {
        
        Optional<Module> moduleOpt = moduleRepository.findById(moduleId);
        Optional<Part> partOpt = partRepository.findById(partId);
        Optional<PartPassport> passportOpt = partPassportRepository.findByPartId(partId);

        if (moduleOpt.isEmpty() || partOpt.isEmpty() || passportOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Module module = moduleOpt.get();
        Part part = partOpt.get();
        PartPassport passport = passportOpt.get();

        // Add part to module if not already mapped
        if (!module.getPartIds().contains(partId)) {
            module.getPartIds().add(partId);
            moduleRepository.save(module);
        }

        // Update passport's module assignment
        passport.setCurrentModuleId(moduleId);

        // Update part status to Integrated
        part.setStatus("Integrated");
        partRepository.save(part);

        // Append Integrated event to passport history
        Event integrationEvent = Event.builder()
                .eventType("Integrated")
                .timestamp(new Date())
                .remarks("Integrated into module: " + module.getName() + " (" + module.getType() + ")")
                .statusAfterEvent("Integrated")
                .build();
        passport.getEvents().add(integrationEvent);
        partPassportRepository.save(passport);

        log.info("[AUDIT LOG] Integrated part {} into module {} ({})", partId, moduleId, module.getName());
        System.out.println("[AUDIT LOG] Integrated part " + partId + " into module " + moduleId + " (" + module.getName() + ")");

        return ResponseEntity.ok(module);
    }

    @DeleteMapping
    public ResponseEntity<String> dropModulesCollection() {
        log.info("[ADMIN API] Dropping modules collection");
        mongoTemplate.dropCollection(Module.class);
        return ResponseEntity.ok("Modules collection dropped successfully.");
    }
}
