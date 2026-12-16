package com.hms.doctor_service.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DoctorResponseDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String specialization;
    private String phone;
    private String email;
    private boolean available;   // 🔥 VERY IMPORTANT
    private Integer experience;
    private LocalDateTime createdAt;
}
