package com.project.repository;

import com.project.model.entity.User;
import com.project.model.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUser(User user);
    Optional<UserProfile> findByFullName(String fullName);
    Optional<UserProfile> findByUserUsername(String username);
}
