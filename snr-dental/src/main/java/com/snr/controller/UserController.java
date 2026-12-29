package com.snr.controller;

import com.snr.dto.response.*;
import com.snr.service.UserService;
import com.snr.dto.request.PasswordRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/doctors")   // public, shown on the home page
    public List<DoctorResponse> doctors() { return userService.getDoctors(); }

    @PostMapping("/me/password")
    public void changePassword(@Valid @RequestBody PasswordRequest request, Authentication auth) {
        userService.changePassword(userService.findByEmail(auth.getName()), request);
    }

    @GetMapping("/patients")
    @PreAuthorize("hasAnyRole('RECEPTIONIST','DOCTOR','ADMIN')")
    public List<UserResponse> patients() { return userService.getPatients(); }
}
