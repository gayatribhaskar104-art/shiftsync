
package com.shiftsync.controller;

import com.shiftsync.dto.CreateHandoverRequest;
import com.shiftsync.dto.HandoverAnalysisResponse;
import com.shiftsync.model.Handover;
import com.shiftsync.repository.HandoverRepository;
import com.shiftsync.service.GeminiAnalysisService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/handovers")
public class HandoverController {

    private final HandoverRepository repository;
    private final GeminiAnalysisService geminiAnalysisService;

    public HandoverController(
            HandoverRepository repository,
            GeminiAnalysisService geminiAnalysisService) {

        this.repository = repository;
        this.geminiAnalysisService = geminiAnalysisService;
    }

    // AI HANDOVER ANALYSIS
    @PostMapping("/analyze")
    public HandoverAnalysisResponse analyzeHandover(
            @Valid @RequestBody CreateHandoverRequest request) {

        try {
            return geminiAnalysisService.analyze(request);

        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    ex.getMessage()
            );
        }
    }

    // CREATE HANDOVER
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Handover createHandover(
            @Valid @RequestBody CreateHandoverRequest request) {

        Handover handover = new Handover();

        handover.setOutgoingShift(request.getOutgoingShift());
        handover.setIncomingShift(request.getIncomingShift());
        handover.setDepartment(request.getDepartment());
        handover.setEquipment(request.getEquipment());
        handover.setNotes(request.getNotes());

        handover.setPriority(calculatePriority(request.getNotes()));
        handover.setStatus("PENDING");

        return repository.save(handover);
    }

    // GET ALL HANDOVERS
    @GetMapping
    public List<Handover> getAllHandovers() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    // GET PENDING HANDOVERS
    @GetMapping("/pending")
    public List<Handover> getPendingHandovers() {
        return repository.findByStatusOrderByCreatedAtDesc("PENDING");
    }

    // GET ALL UNRESOLVED HANDOVERS
    @GetMapping("/unresolved")
    public List<Handover> getUnresolvedHandovers() {
        return repository.findByStatusInOrderByCreatedAtDesc(
                List.of("PENDING", "ACKNOWLEDGED", "IN_PROGRESS")
        );
    }

    // ACKNOWLEDGE HANDOVER
    @PatchMapping("/{id}/acknowledge")
    public Handover acknowledge(@PathVariable Long id) {

        Handover handover = getHandover(id);

        validateTransition(
                handover.getStatus(),
                "ACKNOWLEDGED"
        );

        handover.setStatus("ACKNOWLEDGED");

        return repository.save(handover);
    }

    // UPDATE HANDOVER STATUS
    @PatchMapping("/{id}/status")
    public Handover updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        String requestedStatus =
                status.trim().toUpperCase(Locale.ROOT);

        Handover handover = getHandover(id);

        validateTransition(
                handover.getStatus(),
                requestedStatus
        );

        handover.setStatus(requestedStatus);

        return repository.save(handover);
    }

    // CHECK WHETHER STATUS TRANSITION IS VALID
    private void validateTransition(
            String currentStatus,
            String requestedStatus) {

        if (currentStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current status is missing"
            );
        }

        boolean validTransition = switch (
                currentStatus.toUpperCase(Locale.ROOT)) {

            case "PENDING" ->
                    requestedStatus.equals("ACKNOWLEDGED");

            case "ACKNOWLEDGED" ->
                    requestedStatus.equals("IN_PROGRESS");

            case "IN_PROGRESS" ->
                    requestedStatus.equals("RESOLVED");

            default -> false;
        };

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status transition: "
                            + currentStatus + " to " + requestedStatus
            );
        }
    }

    // FIND HANDOVER BY ID
    private Handover getHandover(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Handover not found"
                ));
    }

    // AUTOMATIC PRIORITY CLASSIFICATION
    private String calculatePriority(String notes) {

        if (notes == null || notes.isBlank()) {
            return "LOW";
        }

        String text = notes.toLowerCase(Locale.ROOT);

        // CRITICAL PRIORITY
        if (text.contains("fire") ||
                text.contains("smoke") ||
                text.contains("sparking") ||
                text.contains("gas leak")) {

            return "CRITICAL";
        }

        // HIGH PRIORITY
        if (text.contains("overheating") ||
                text.contains("leak") ||
                text.contains("breakdown") ||
                text.contains("pressure") ||
                text.contains("stopped")) {

            return "HIGH";
        }

        // MEDIUM PRIORITY
        if (text.contains("noise") ||
                text.contains("vibration") ||
                text.contains("maintenance")) {

            return "MEDIUM";
        }

        return "LOW";
    }
}
