package com.aeropassport.service;

import com.aeropassport.dto.AdminStatistics;
import com.aeropassport.dto.HardwareGenealogyReport;
import com.aeropassport.model.Module;
import com.aeropassport.model.Part;
import com.aeropassport.model.PartPassport;
import com.aeropassport.model.Supplier;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.LookupOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final MongoTemplate mongoTemplate;

    public AdminStatistics getAdminStatistics() {
        long totalSuppliers = mongoTemplate.count(new Query(), Supplier.class);
        long totalParts = mongoTemplate.count(new Query(), Part.class);
        
        // Count passports where flightReadiness is Ready
        long flightReadyPartsCount = mongoTemplate.count(
                Query.query(Criteria.where("flightReadiness").is("Ready")), 
                PartPassport.class
        );
        
        // Count parts under inspection (status is Inspected or Under Inspection)
        long partsUnderInspectionCount = mongoTemplate.count(
                Query.query(Criteria.where("status").in("Inspected", "Under Inspection")), 
                Part.class
        );
        
        long totalModules = mongoTemplate.count(new Query(), Module.class);

        log.info("[ADMIN STATS] Calculated stats - Suppliers: {}, Parts: {}, Flight Ready: {}, Under Inspection: {}, Modules: {}", 
                totalSuppliers, totalParts, flightReadyPartsCount, partsUnderInspectionCount, totalModules);

        return AdminStatistics.builder()
                .totalSuppliers(totalSuppliers)
                .totalParts(totalParts)
                .flightReadyPartsCount(flightReadyPartsCount)
                .partsUnderInspectionCount(partsUnderInspectionCount)
                .totalModules(totalModules)
                .build();
    }

    public Optional<HardwareGenealogyReport> getHardwareGenealogyReport(String partId) {
        log.info("[GENEALOGY REPORT] Generating traceability report for part ID: {}", partId);

        // Define Lookup Operations for Aggregation
        LookupOperation lookupSupplier = LookupOperation.newLookup()
                .from("suppliers")
                .localField("supplierId")
                .foreignField("_id")
                .as("supplierList");

        LookupOperation lookupPassport = LookupOperation.newLookup()
                .from("part_passports")
                .localField("_id")
                .foreignField("partId")
                .as("passportList");

        LookupOperation lookupModule = LookupOperation.newLookup()
                .from("modules")
                .localField("_id")
                .foreignField("partIds")
                .as("moduleList");

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(partId)),
                lookupSupplier,
                lookupPassport,
                lookupModule
        );

        AggregationResults<GenealogyAggregationResult> results = mongoTemplate.aggregate(
                aggregation, "parts", GenealogyAggregationResult.class
        );

        List<GenealogyAggregationResult> mappedResults = results.getMappedResults();
        if (mappedResults.isEmpty()) {
            log.warn("[GENEALOGY REPORT] No part found with ID: {}", partId);
            return Optional.empty();
        }

        GenealogyAggregationResult rawResult = mappedResults.get(0);

        // Map lookup lists to objects
        Supplier supplier = (rawResult.getSupplierList() != null && !rawResult.getSupplierList().isEmpty()) 
                ? rawResult.getSupplierList().get(0) : null;
        
        PartPassport passport = (rawResult.getPassportList() != null && !rawResult.getPassportList().isEmpty()) 
                ? rawResult.getPassportList().get(0) : null;
        
        Module module = (rawResult.getModuleList() != null && !rawResult.getModuleList().isEmpty()) 
                ? rawResult.getModuleList().get(0) : null;

        // Build report DTO
        HardwareGenealogyReport.SupplierSummary supplierSummary = null;
        if (supplier != null) {
            supplierSummary = HardwareGenealogyReport.SupplierSummary.builder()
                    .id(supplier.getId())
                    .name(supplier.getName())
                    .country(supplier.getCountry())
                    .status(supplier.getStatus())
                    .build();
        }

        HardwareGenealogyReport.ModuleSummary moduleSummary = null;
        if (module != null) {
            moduleSummary = HardwareGenealogyReport.ModuleSummary.builder()
                    .id(module.getId())
                    .name(module.getName())
                    .type(module.getType())
                    .status(module.getStatus())
                    .build();
        }

        HardwareGenealogyReport report = HardwareGenealogyReport.builder()
                .partId(rawResult.getId())
                .partName(rawResult.getName())
                .category(rawResult.getCategory())
                .batchNumber(rawResult.getBatchNumber())
                .receivedDate(rawResult.getReceivedDate())
                .status(rawResult.getStatus())
                .supplier(supplierSummary)
                .currentModule(moduleSummary)
                .build();

        if (passport != null) {
            report.setFlightReadiness(passport.getFlightReadiness());
            report.setCertifications(passport.getCertifications());
            report.setInspections(passport.getInspections());
            report.setEvents(passport.getEvents());

            // Derive overall genealogy status
            // COMPROMISED if any failed events/inspections exist.
            // FLIGHT_READY if flightReadiness is Ready.
            // QUALIFICATION_PENDING otherwise.
            boolean hasFailedEvent = passport.getEvents().stream()
                    .anyMatch(e -> "Failed".equalsIgnoreCase(e.getEventType()) || 
                                   "Failed".equalsIgnoreCase(e.getStatusAfterEvent()));
            boolean hasFailedInspection = passport.getInspections().stream()
                    .anyMatch(i -> "Failed".equalsIgnoreCase(i.getResult()));

            if (hasFailedEvent || hasFailedInspection) {
                report.setOverallGenealogyStatus("COMPROMISED");
            } else if ("Ready".equalsIgnoreCase(passport.getFlightReadiness())) {
                report.setOverallGenealogyStatus("FLIGHT_READY");
            } else {
                report.setOverallGenealogyStatus("QUALIFICATION_PENDING");
            }
        } else {
            report.setFlightReadiness("Unknown");
            report.setCertifications(new ArrayList<>());
            report.setInspections(new ArrayList<>());
            report.setEvents(new ArrayList<>());
            report.setOverallGenealogyStatus("QUALIFICATION_PENDING");
        }

        return Optional.of(report);
    }

    // Helper structure for Aggregation mapping
    @Data
    private static class GenealogyAggregationResult {
        private String id;
        private String name;
        private String category;
        private String batchNumber;
        private Date receivedDate;
        private String status;
        
        private List<Supplier> supplierList;
        private List<PartPassport> passportList;
        private List<Module> moduleList;
    }
}
