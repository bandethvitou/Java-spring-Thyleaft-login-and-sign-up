package com.example.login_and_sign_out_part_2.dto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StudentsCardDTO {
    private Long id;
    private String fullName;
    private String course;
    private String role;
    private String studentId;
    private String email;
    private String validUntil;

    public StudentsCardDTO() {}

    public StudentsCardDTO(Long id, String fullName, String course, String role, String studentId, String email) {
        this.id = id;
        this.fullName = fullName;
        this.course = course;
        this.role = role;
        this.studentId = studentId;
        this.email = email;
        // Auto-generate valid until date (1 year from now)
        this.validUntil = LocalDate.now().plusYears(1)
                .format(DateTimeFormatter.ofPattern("MMM yyyy"));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getValidUntil() { return validUntil; }
    public void setValidUntil(String validUntil) { this.validUntil = validUntil; }
}