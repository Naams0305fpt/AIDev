package com.airline.api.repository;

import com.airline.api.entity.Emplo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmploRepository extends JpaRepository<Emplo, String> {
    Optional<Emplo> findByEmpId(String empId);
}