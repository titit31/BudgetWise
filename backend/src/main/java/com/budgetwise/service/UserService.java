package com.budgetwise.service;

import com.budgetwise.dto.AdminDashboardResponse;
import com.budgetwise.dto.UserResponse;
import com.budgetwise.entity.Role;
import com.budgetwise.entity.User;
import com.budgetwise.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(int page, int size, String search) {
        if (page < 0 || size < 1 || size > 100 || search.length() > 150)
            throw new IllegalArgumentException("Invalid pagination or search.");
        String term = search.strip().toLowerCase(Locale.ROOT);
        Specification<User> criteria = (root, query, cb) -> {
            if (term.isEmpty()) return cb.conjunction();
            // Escape wildcard characters; treat user search as literal text.
            String literal = "%" + term.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            var matches = new ArrayList<Predicate>();
            matches.add(cb.like(cb.lower(root.<String>get("fullName")), literal, '!'));
            matches.add(cb.like(cb.lower(root.<String>get("email")), literal, '!'));
            for (Role role : Role.values()) {
                if (role.name().toLowerCase(Locale.ROOT).contains(term))
                    matches.add(cb.equal(root.get("role"), role));
            }
            return cb.or(matches.toArray(Predicate[]::new));
        };
        return userRepository.findAll(criteria, PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id"))).map(UserResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboardStats(int page, int size, String search) {
        long totalUsers = userRepository.count();
        long totalStudents = userRepository.countByRole(Role.ROLE_STUDENT);
        long totalAdmins = userRepository.countByRole(Role.ROLE_ADMIN);
        Page<UserResponse> users = getAllUsers(page, size, search);
        return new AdminDashboardResponse(totalUsers, totalStudents, totalAdmins, users.getContent(),
                users.getNumber(), users.getTotalPages(), users.getTotalElements());
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        return UserResponse.fromEntity(user);
    }
}
