package com.example.repository;

import com.example.model.Zanr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Transactional
public interface ZanrRepository extends JpaRepository<Zanr, UUID> {

    public Optional<Zanr> findById(UUID id);

}
