package com.project.repository;

import com.project.model.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    @Modifying
    @Query("UPDATE Equipment e SET e.quantity = e.quantity + :amount WHERE e.id = :id")
    void restoreStock(@Param("id") Long id, @Param("amount") int amount);

    @Modifying
    @Query("UPDATE Equipment e SET e.quantity = e.quantity - :amount WHERE e.id = :id AND e.quantity >= :amount")
    int decreaseStock(@Param("id") Long id, @Param("amount") int amount);
}
