package com.coop_connect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coop_connect.entities.CooperativeSociety;
import com.coop_connect.enums.SocietyStatus;

public interface CooperativeSocietyRepository
        extends JpaRepository<CooperativeSociety, Long> {

    boolean existsByRegistrationNumber(String registrationNumber);
    List<CooperativeSociety> findByParentSociety_IdAndStatus(
            Long federationId, SocietyStatus status);

    Optional<CooperativeSociety> findByIdAndParentSociety_Id(
            Long societyId, Long federationId);
}