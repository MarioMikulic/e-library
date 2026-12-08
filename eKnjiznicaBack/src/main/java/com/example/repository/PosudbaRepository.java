package com.example.repository;

import com.example.model.Posudba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface PosudbaRepository extends JpaRepository<Posudba, UUID> {

    public Optional<Posudba> findById(UUID id);

    @Query("select p.knjigaId.id from Posudba p where p.id = :id")
    Optional<UUID> findKnjigaIdByPosudbaId(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Posudba p where p.id = :id and p.knjigaId.id = :knjigaId")
    Optional<Posudba> findByIdAndKnjigaIdForUpdate(@Param("id") UUID id, @Param("knjigaId") UUID knjigaId);

    public List<Posudba> findByDatumVracanjaIsNull();

    public List<Posudba> findByKorisnikIdIdAndDatumVracanjaIsNull(UUID korisnikId);

    public List<Posudba> findByKnjigaIdIdAndDatumVracanjaIsNull(UUID knjigaId);
}
