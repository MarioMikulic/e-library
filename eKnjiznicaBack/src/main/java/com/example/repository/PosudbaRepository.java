package com.example.repository;

import com.example.model.Posudba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Transactional
public interface PosudbaRepository extends JpaRepository<Posudba, UUID> {

    public Optional<Posudba> findById(UUID id);
}
