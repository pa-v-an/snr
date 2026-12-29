package com.snr.controller;

import com.snr.dto.request.StaffRequest;
import com.snr.dto.response.UserResponse;
import com.snr.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Only ADMIN can reach /api/admin/** (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;

    @GetMapping
    public List<UserResponse> all() { return userService.getAllUsers(); }

    @PostMapping
    public UserResponse addStaff(@Valid @RequestBody StaffRequest request) { return userService.createStaff(request); }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Authentication auth) { userService.deleteUser(id, userService.findByEmail(auth.getName())); }
}
