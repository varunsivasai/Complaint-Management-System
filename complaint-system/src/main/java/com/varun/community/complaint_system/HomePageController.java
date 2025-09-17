package com.varun.community.complaint_system;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomePageController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AdminRepository adminRepo;

    // Home Page
    @GetMapping("/test")
    public String homepage() {
        System.out.print("hi");
        return "HomePage"; //
    }

    // ================= USER REGISTRATION =================

    @GetMapping("/register/User")
    public String registerUserPage() {
        return "RegisterUser"; // JSP: RegisterUser.jsp
    }

    @PostMapping("/register/User")
    public String registerUser(@RequestParam String username, @RequestParam String password) {
        try {
            Users existingUser = userRepo.findByUsername(username);
            if (existingUser != null) {
                return "redirect:/register/User?error=Username already exists";
            }

            Users newUser = new Users();
            newUser.setUsername(username);
            newUser.setPassword(password);
            userRepo.save(newUser);

            return "redirect:/register/User?success=Registration successful";
        } catch (Exception e) {
            System.err.println("Error registering user: " + e.getMessage());
            return "redirect:/register/User?error=Registration failed";
        }
    }

    // ================= ADMIN REGISTRATION =================

    @GetMapping("/register/admin")
    public String registerAdminPage() {
        return "RegisterAdmin"; // JSP: RegisterAdmin.jsp
    }

    @PostMapping("/register/admin")
    public String registerAdmin(@RequestParam String username, @RequestParam String password) {
        try {
            Admin existingAdmin = adminRepo.findByUsername(username);
            if (existingAdmin != null) {
                return "redirect:/register/admin?error=Username already exists";
            }

            Admin newAdmin = new Admin();
            newAdmin.setUsername(username);
            newAdmin.setPassword(password);
            adminRepo.save(newAdmin);

            return "redirect:/register/admin?success=Registration successful";
        } catch (Exception e) {
            System.err.println("Error registering admin: " + e.getMessage());
            return "redirect:/register/admin?error=Registration failed";
        }
    }

    // ================= LOGIN =================

    @GetMapping("/login/User")
    public String loginUserPage() {
        return "LoginUserPage"; // JSP: LoginUserPage.jsp
    }

    @GetMapping("/login/Admin")
    public String loginAdminPage() {
        return "LoginAdminPage"; // JSP: LoginAdminPage.jsp
    }

    @PostMapping("/login/User")
    public String loginUser(@RequestParam String username,
                            @RequestParam String password,
                            HttpSession session) {
        Users user = userRepo.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("username", username);
            session.setAttribute("role", "user");
            return "redirect:/user/dashboard";
        }
        return "redirect:/login/User?error=Invalid credentials";
    }

    @PostMapping("/login/Admin")
    public String loginAdmin(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session) {
        Admin admin = adminRepo.findByUsername(username);
        if (admin != null && admin.getPassword().equals(password)) {
            session.setAttribute("username", username);
            session.setAttribute("role", "admin");
            return "redirect:/admin/dashboard";
        }
        return "redirect:/login/Admin?error=Invalid credentials";
    }
}