package com.example.login_and_sign_out_part_2.controller;

import com.example.login_and_sign_out_part_2.dto.StudentsCardDTO;
import com.example.login_and_sign_out_part_2.model.InfoModel;
import com.example.login_and_sign_out_part_2.repository.InfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class ViewController {

    @Autowired
    private InfoRepository infoRepository;

    // Main page
    @GetMapping("/")
    public String home() {
        return "main_form";
    }

    // Show login form
    @GetMapping("/login")
    public String showLogin(Model model) {
        return "login";
    }

    // Show signup form
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("user", new InfoModel());
        return "signup";
    }

    // FIXED: Login method - parameter name matches form field
    @PostMapping("/login/student")
    public String loginStudent(
            @RequestParam("id") Long id, // FIXED: Added parameter name to match form
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        try {
            System.out.println("=== LOGIN ATTEMPT ===");
            System.out.println("Student ID: " + id);
            System.out.println("Email: '" + email + "'");
            System.out.println("Password: '" + password + "'");

            // Find user by ID
            Optional<InfoModel> userOptional = infoRepository.findById(id);

            if (userOptional.isEmpty()) {
                System.out.println("❌ No user found with ID: " + id);
                redirectAttributes.addFlashAttribute("error", "Invalid Student ID or Password!");
                return "redirect:/login";
            }

            InfoModel user = userOptional.get();
            System.out.println("✅ User found: " + user.getFullName());
            System.out.println("DB Email: '" + user.getEmail() + "'");
            System.out.println("DB Password: '" + user.getPassword() + "'");

            // Check email and password
            if (email.equals(user.getEmail()) && password.equals(user.getPassword())) {
                System.out.println("✅ CREDENTIALS MATCHED!");

                if ("ACTIVE".equals(user.getStatus())) {
                    // Create student card for display
                    StudentsCardDTO studentCard = new StudentsCardDTO(
                            user.getId(),
                            user.getFullName(),
                            user.getCourse(),
                            user.getRole(),
                            user.getUsername(),
                            user.getEmail()
                    );

                    redirectAttributes.addFlashAttribute("studentCard", studentCard);
                    redirectAttributes.addFlashAttribute("success", "Login successful! Welcome back, " + user.getFullName());

                    return "redirect:/dashboard";
                } else {
                    redirectAttributes.addFlashAttribute("error", "Account is inactive!");
                    return "redirect:/login";
                }
            } else {
                System.out.println("❌ Email or password mismatch");
                redirectAttributes.addFlashAttribute("error", "Invalid Student ID, Email, or Password!");
                return "redirect:/login";
            }

        } catch (Exception e) {
            System.out.println("❌ Login error: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Login failed: " + e.getMessage());
            return "redirect:/login";
        }
    }

    // Dashboard after successful login
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        if (!model.containsAttribute("studentCard")) {
            return "redirect:/login";
        }
        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("success", "You have been logged out successfully!");
        return "redirect:/login";
    }

    @PostMapping("/signup")
    public String addSignupStudents(@ModelAttribute("user") InfoModel infoModel,
                                    RedirectAttributes redirectAttributes) {
        try {
            infoModel.setRole("STUDENT");
            infoModel.setStatus("ACTIVE");

            InfoModel savedStudent = infoRepository.save(infoModel);

            if (savedStudent != null) {
                StudentsCardDTO studentCard = new StudentsCardDTO(
                        savedStudent.getId(),
                        savedStudent.getFullName(),
                        savedStudent.getCourse(),
                        savedStudent.getRole(),
                        savedStudent.getUsername(),
                        savedStudent.getEmail()
                );

                redirectAttributes.addFlashAttribute("studentCard", studentCard);
                redirectAttributes.addFlashAttribute("success", "Registration successful! Here is your student ID card.");

                return "redirect:/studentsCardinfo";
            } else {
                redirectAttributes.addFlashAttribute("error", "Registration failed: Could not save student.");
                return "redirect:/signup";
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Registration failed: " + e.getMessage());
            return "redirect:/signup";
        }
    }

    @GetMapping("/studentsCardinfo")
    public String showStudentCardInfo(Model model) {
        if (!model.containsAttribute("studentCard")) {
            return "redirect:/signup";
        }
        return "studentsCardinfo";
    }

    @GetMapping("/debug-db")
    @ResponseBody
    public String debugDatabase() {
        List<InfoModel> allUsers = infoRepository.findAll();
        StringBuilder result = new StringBuilder();
        result.append("<h1>Database Contents</h1>");
        result.append("<table border='1'><tr><th>ID</th><th>Username</th><th>Email</th><th>Password</th><th>Full Name</th><th>Course</th><th>Role</th><th>Status</th></tr>");

        for (InfoModel user : allUsers) {
            result.append("<tr>")
                    .append("<td>").append(user.getId()).append("</td>")
                    .append("<td>").append(user.getUsername()).append("</td>")
                    .append("<td>").append(user.getEmail() != null ? user.getEmail() : "NULL").append("</td>")
                    .append("<td>").append(user.getPassword()).append("</td>")
                    .append("<td>").append(user.getFullName()).append("</td>")
                    .append("<td>").append(user.getCourse()).append("</td>")
                    .append("<td>").append(user.getRole()).append("</td>")
                    .append("<td>").append(user.getStatus()).append("</td>")
                    .append("</tr>");
        }
        result.append("</table>");

        return result.toString();
    }

    // Create a test user with known credentials
    @GetMapping("/create-test-user")
    public String createTestUser(RedirectAttributes redirectAttributes) {
        try {
            // Delete if exists
            InfoModel existing = infoRepository.findByUsername("testuser");
            if (existing != null) {
                infoRepository.delete(existing);
            }

            // Create test user
            InfoModel testUser = new InfoModel();
            testUser.setUsername("testuser");
            testUser.setEmail("test@student.com");
            testUser.setPassword("test123");
            testUser.setFullName("Test Student");
            testUser.setCourse("Java Programming");
            testUser.setRole("STUDENT");
            testUser.setStatus("ACTIVE");

            infoRepository.save(testUser);
            redirectAttributes.addFlashAttribute("success", "Test user created: ID will be auto-generated");
            return "redirect:/check-all-ids";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create test user: " + e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/check-all-ids")
    @ResponseBody
    public String checkAllIds() {
        List<InfoModel> allUsers = infoRepository.findAll();
        StringBuilder result = new StringBuilder();
        result.append("<h1>All Student IDs and Credentials</h1>");
        result.append("<table border='1' style='border-collapse: collapse; width: 100%;'>");
        result.append("<tr style='background: #007bff; color: white;'>")
                .append("<th>Student ID</th><th>Username</th><th>Email</th><th>Password</th><th>Full Name</th>")
                .append("</tr>");

        for (InfoModel user : allUsers) {
            result.append("<tr>")
                    .append("<td style='padding: 8px; background: #e3f2fd;'><strong>").append(user.getId()).append("</strong></td>")
                    .append("<td style='padding: 8px;'>").append(user.getUsername()).append("</td>")
                    .append("<td style='padding: 8px;'>").append(user.getEmail()).append("</td>")
                    .append("<td style='padding: 8px; background: #fff3cd;'><strong>").append(user.getPassword()).append("</strong></td>")
                    .append("<td style='padding: 8px;'>").append(user.getFullName()).append("</td>")
                    .append("</tr>");
        }
        result.append("</table>");

        result.append("<h2>Login Instructions:</h2>");
        result.append("<p>Use the <strong>Student ID</strong> number from the first column above.</p>");
        result.append("<p><a href='/login'>Go to Login</a></p>");

        return result.toString();
    }
}