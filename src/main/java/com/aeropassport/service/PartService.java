package com.aeropassport.service;

import com.aeropassport.model.Event;
import com.aeropassport.model.Part;
import com.aeropassport.model.PartPassport;
import com.aeropassport.repository.PartPassportRepository;
import com.aeropassport.repository.PartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartService {

    private final PartRepository partRepository;
    private final PartPassportRepository partPassportRepository;

    @Transactional
    public Part registerPart(Part part) {
        if (part.getId() == null || part.getId().trim().isEmpty()) {
            part.setId("PAR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        part.setReceivedDate(new Date());
        part.setStatus("Received");

        Part savedPart = partRepository.save(part);
        log.info("[AUDIT LOG] Registered flight hardware part: {} - {} (Batch: {})", 
                savedPart.getId(), savedPart.getName(), savedPart.getBatchNumber());
        System.out.println("[AUDIT LOG] Registered flight hardware part: " + savedPart.getId() + " - " + savedPart.getName() + " (Batch: " + savedPart.getBatchNumber() + ")");

        // Auto-create corresponding PartPassport
        Event initialEvent = Event.builder()
                .eventType("Received")
                .timestamp(new Date())
                .remarks("Part received and logged in the AeroPassport tracking system.")
                .statusAfterEvent("Received")
                .build();

        PartPassport passport = PartPassport.builder()
                .id("PAS-" + savedPart.getId())
                .partId(savedPart.getId())
                .certifications(new ArrayList<>())
                .flightReadiness("Not Ready")
                .remarks("Awaiting initial inspection and qualification.")
                .events(new ArrayList<>())
                .inspections(new ArrayList<>())
                .build();
        
        passport.getEvents().add(initialEvent);
        partPassportRepository.save(passport);
        
        log.info("[AUDIT LOG] Created digital PartPassport {} for part {}", passport.getId(), savedPart.getId());
        System.out.println("[AUDIT LOG] Created digital PartPassport " + passport.getId() + " for part " + savedPart.getId());

        return savedPart;
    }
}
