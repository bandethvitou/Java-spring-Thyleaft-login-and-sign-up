package com.example.login_and_sign_out_part_2.service;

import com.example.login_and_sign_out_part_2.dto.StudentsCardDTO;
import com.example.login_and_sign_out_part_2.model.InfoModel;
import com.example.login_and_sign_out_part_2.repository.InfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentsCardService {

    @Autowired
    private InfoRepository infoRepository;

    public List<StudentsCardDTO> getAllStudentCards() {
        List<InfoModel> students = infoRepository.findByRole("STUDENT");

        return students.stream()
                .map(student -> new StudentsCardDTO(
                        student.getId(),
                        student.getFullName(),
                        student.getCourse(),
                        student.getRole(),
                        student.getUsername(), // Add studentId (username)
                        student.getEmail()     // Add email
                ))
                .collect(Collectors.toList());
    }

    public StudentsCardDTO getStudentCardById(Long id) {
        InfoModel student = infoRepository.findById(id).orElse(null);
        if (student != null && "STUDENT".equals(student.getRole())) {
            return new StudentsCardDTO(
                    student.getId(),
                    student.getFullName(),
                    student.getCourse(),
                    student.getRole(),
                    student.getUsername(), // Add studentId (username)
                    student.getEmail()     // Add email
            );
        }
        return null;
    }

    // Additional method to get student by studentId (username) and email
    public StudentsCardDTO getStudentByCredentials(String studentId, String email, String password) {
        InfoModel student = infoRepository.findByUsernameAndEmailAndPassword(studentId, email, password);
        if (student != null && "STUDENT".equals(student.getRole())) {
            return new StudentsCardDTO(
                    student.getId(),
                    student.getFullName(),
                    student.getCourse(),
                    student.getRole(),
                    student.getUsername(), // studentId
                    student.getEmail()     // email
            );
        }
        return null;
    }
}