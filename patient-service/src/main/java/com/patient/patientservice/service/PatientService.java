package com.patient.patientservice.service;

import com.patient.patientservice.dto.PatientRequestDto;
import com.patient.patientservice.dto.PatientResponseDto;
import com.patient.patientservice.exception.EmailAlreadyExistsException;
import com.patient.patientservice.exception.PatientNotFoundException;
import com.patient.patientservice.grpc.BillingServiceGrpcClient;
import com.patient.patientservice.kafka.KafkaProducer;
import com.patient.patientservice.mapper.PatientMapper;
import com.patient.patientservice.model.Patient;
import com.patient.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    public List<PatientResponseDto> getAllPatients(){
        List<Patient> patients = patientRepository.findAll();
       return patients.stream().map(PatientMapper::toDto).toList();
    }

    public PatientResponseDto createPatient(PatientRequestDto requestDTO) {

        if(patientRepository.existsByEmail(requestDTO.getEmail())){
            throw new EmailAlreadyExistsException("email already exists"+ requestDTO.getEmail());
        }
        Patient newPatient = patientRepository.save(
                PatientMapper.toModel(requestDTO));

        billingServiceGrpcClient.createBillingAccount(newPatient.getEmail(), newPatient.getName()
                ,newPatient.getId().toString());

        kafkaProducer.sendEvent(newPatient);
        return PatientMapper.toDto(newPatient);
    }

    public PatientResponseDto updatePatient(UUID id, PatientRequestDto requestDTO) {

       Patient patient= patientRepository.findById(id).orElseThrow(()-> new PatientNotFoundException("patient not found"));
        if(patientRepository.existsByEmailAndIdNot(requestDTO.getEmail(), id)){
            throw new EmailAlreadyExistsException("email already exists"+ requestDTO.getEmail());
        }
        patient.setAddress(requestDTO.getAddress());
        patient.setDateOfBirth(LocalDate.parse(requestDTO.getDateOfBirth()));
        patient.setEmail(requestDTO.getEmail());
        patient.setName(requestDTO.getName());


        Patient updatedPatient = patientRepository.save(
                patient);
        return PatientMapper.toDto(updatedPatient);
    }

    public void deletePatient(UUID id) {
        Patient patient = patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException("not found"));
        patientRepository.deleteById(patient.getId());
    }
}

