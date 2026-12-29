package com.snr.repository;

import com.snr.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

// Spring writes the SQL for us, based on the method names.
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
}
