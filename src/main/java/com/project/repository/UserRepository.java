package com.project.repository;

import com.project.model.entity.User;
import com.project.model.entity.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
    boolean existsByEmail(String email);

    // Phương thức bạn đang thiếu: Lấy danh sách user theo Role
    List<User> findAllByRole(Role role);

    @Query("SELECT u, p FROM User u LEFT JOIN UserProfile p ON u.id = p.user.id")
    List<Object[]> findAllUsersWithProfiles();
}
