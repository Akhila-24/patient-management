package com.patient.patientservice.mapper;

import com.patient.patientservice.dto.PatientRequestDto;
import com.patient.patientservice.dto.PatientResponseDto;
import com.patient.patientservice.model.Patient;

import java.time.LocalDate;

public class PatientMapper {
    public static PatientResponseDto toDto(Patient patient){
        PatientResponseDto patientResponseDto = new PatientResponseDto();

        patientResponseDto.setId(String.valueOf(patient.getId()));
        patientResponseDto.setEmail(String.valueOf(patient.getEmail()));
        patientResponseDto.setAddress(String.valueOf(patient.getAddress()));
        patientResponseDto.setDateOfBirth(String.valueOf(patient.getDateOfBirth()));

        return patientResponseDto;
    }

    public static Patient toModel(PatientRequestDto requestDTO) {
        Patient patient = new Patient();
        patient.setName(requestDTO.getName());
        patient.setEmail(requestDTO.getEmail());
        patient.setAddress(requestDTO.getAddress());
        patient.setDateOfBirth(LocalDate.parse(requestDTO.getDateOfBirth()));
        patient.setRegisteredDate(LocalDate.parse(requestDTO.getRegisteredDate()));
        return patient;
    }
}
