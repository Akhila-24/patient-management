package com.patient.patientservice.controller;

import com.patient.patientservice.dto.PatientRequestDto;
import com.patient.patientservice.dto.PatientResponseDto;
import com.patient.patientservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients")
@Tag(name="patient", description = "API for managing patients")
public class PatientController {
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    @Operation(summary = "Get patients")
    public ResponseEntity<List<PatientResponseDto>> getPatients(){
        return ResponseEntity.ok().body(patientService.getAllPatients());
    }

    @PostMapping
    @Operation(summary = "create patients")
    public ResponseEntity<PatientResponseDto> createPatient(
            @Validated @RequestBody PatientRequestDto requestDTO) {
        PatientResponseDto patient = patientService.createPatient(requestDTO);
        return ResponseEntity.ok().body(patient);
    }

    @PutMapping("/{id}")
    @Operation(summary = "update patients")
    public ResponseEntity<PatientResponseDto> updatePatient(@PathVariable UUID id,
            @Validated @RequestBody PatientRequestDto requestDTO) {
        PatientResponseDto patient = patientService.updatePatient(id, requestDTO);
        return ResponseEntity.ok().body(patient);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "delete patients")
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}
