package com.snr.service;

import com.snr.dto.request.*;
import com.snr.dto.response.*;
import com.snr.entity.*;
import com.snr.exception.*;
import com.snr.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor   // Lombok creates a constructor so Spring can inject the fields below
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Creates any kind of user. The password is encrypted before saving. */
    public User createUser(String name, String email, String phone, String rawPassword, Role role) {
        String cleanEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(cleanEmail)) {
            throw new BadRequestException("Email already registered");
        }
        User user = new User();
        user.setName(name.trim());
        user.setEmail(cleanEmail);
        user.setPhone(phone);
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }

    public List<DoctorResponse> getDoctors() {
        return userRepository.findByRole(Role.DOCTOR).stream().map(DoctorResponse::from).toList();
    }

    public List<UserResponse> getPatients() {
        return userRepository.findByRole(Role.PATIENT).stream().map(UserResponse::from).toList();
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse createStaff(StaffRequest request) {
        User user = createUser(request.name(), request.email(), null, request.password(), request.role());
        return UserResponse.from(user);
    }

    public void deleteUser(Long id, User currentUser) {
        if (id.equals(currentUser.getId())) throw new BadRequestException("You cannot delete your own account");
        userRepository.deleteById(id);
    }

    public void changePassword(User user, PasswordRequest request) {
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is wrong");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}
