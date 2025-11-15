package com.example.login_and_sign_out_part_2.controller;

import com.example.login_and_sign_out_part_2.dto.StudentsCardDTO;
import com.example.login_and_sign_out_part_2.service.StudentsCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class StudentsCardController
{
    @Autowired
    private StudentsCardService studentCardService;

    @GetMapping("/students/cards")
    public String showAllStudentCards(Model model) {
        List<StudentsCardDTO> studentCards = studentCardService.getAllStudentCards();
        model.addAttribute("studentCards", studentCards);
        return "student-cards";
    }

    @GetMapping("/students/card/{id}")
    public String showStudentCard(@PathVariable Long id, Model model) {
        StudentsCardDTO studentCard = studentCardService.getStudentCardById(id);
        model.addAttribute("studentCard", studentCard);
        return "student-card-single";
    }





}
