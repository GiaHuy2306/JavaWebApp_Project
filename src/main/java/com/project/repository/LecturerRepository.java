package com.project.repository;

import com.project.model.entity.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LecturerRepository extends JpaRepository<Lecturer, Long> {
    Optional<Lecturer> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    List<Lecturer> findAllByDepartmentId(Long departmentId);
}
