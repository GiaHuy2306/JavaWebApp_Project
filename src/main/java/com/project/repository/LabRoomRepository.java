package com.project.repository;

import com.project.model.entity.LabRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface LabRoomRepository extends JpaRepository<LabRoom, Long> {
    List<LabRoom> findAllByActiveTrue();
    @Modifying
    @Transactional
    @Query("UPDATE LabRoom l SET l.active = :status WHERE l.id = :id")
    void updateLabStatus(@Param("id") Long id, @Param("status") boolean status);
}
