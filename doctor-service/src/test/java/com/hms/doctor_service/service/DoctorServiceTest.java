package com.hms.doctor_service.service;

import com.hms.doctor_service.dto.DoctorRequestDTO;
import com.hms.doctor_service.dto.DoctorResponseDTO;
import com.hms.doctor_service.entity.Doctor;
import com.hms.doctor_service.exception.BadRequestException;
import com.hms.doctor_service.exception.ResourceNotFoundException;
import com.hms.doctor_service.repository.DoctorRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorService doctorService;

    private Doctor doctor;
    private DoctorRequestDTO requestDTO;

    @BeforeEach
    void setUp() {

        doctor = new Doctor();
        doctor.setId(1L);
        doctor.setName("Rahul Sharma");
        doctor.setSpecialization("Cardiologist");
        doctor.setPhone("9876543210");
        doctor.setEmail("doctor@example.com");
        doctor.setExperience(5);
        doctor.setAvailable(true);

        requestDTO = new DoctorRequestDTO();
        requestDTO.setName("Rahul Sharma");
        requestDTO.setSpecialization("Cardiologist");
        requestDTO.setPhone("9876543210");
        requestDTO.setEmail("doctor@example.com");
        requestDTO.setExperience(5);
        requestDTO.setAvailable(true);
    }

    // TEST 1: Get Doctor Successfully

    @Test
    void testGetDoctorByIdSuccess() {

        when(doctorRepository.findById(1L))
                .thenReturn(Optional.of(doctor));

        DoctorResponseDTO response =
                doctorService.getDoctorById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Rahul Sharma", response.getName());
        assertEquals("Cardiologist", response.getSpecialization());

        verify(doctorRepository, times(1))
                .findById(1L);
    }

    // TEST 2: Doctor Not Found

    @Test
    void testGetDoctorByIdNotFound() {

        when(doctorRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> doctorService.getDoctorById(99L)
                );

        assertEquals(
                "Doctor not found with id: 99",
                exception.getMessage()
        );

        verify(doctorRepository, times(1))
                .findById(99L);
    }

    // TEST 3: Create Doctor Successfully

    @Test
    void testCreateDoctorSuccess() {

        when(doctorRepository.findByEmail(
                requestDTO.getEmail()))
                .thenReturn(Optional.empty());

        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> {
                    Doctor saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        DoctorResponseDTO response =
                doctorService.createDoctor(requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Rahul Sharma", response.getName());
        assertEquals("doctor@example.com", response.getEmail());

        verify(doctorRepository, times(1))
                .save(any(Doctor.class));
    }

    // TEST 4: Duplicate Email

    @Test
    void testCreateDoctorDuplicateEmail() {

        when(doctorRepository.findByEmail(
                requestDTO.getEmail()))
                .thenReturn(Optional.of(doctor));

        BadRequestException exception =
                assertThrows(
                        BadRequestException.class,
                        () -> doctorService.createDoctor(requestDTO)
                );

        assertEquals(
                "Doctor with this email already exists",
                exception.getMessage()
        );

        verify(doctorRepository, never())
                .save(any(Doctor.class));
    }
}