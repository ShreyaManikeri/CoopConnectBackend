package com.coop_connect.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coop_connect.dtos.PendingSocietyResponseDto;
import com.coop_connect.dtos.SocietyRegisterRequest;
import com.coop_connect.entities.CooperativeSociety;
import com.coop_connect.entities.User;
import com.coop_connect.enums.SocietyLevel;
import com.coop_connect.enums.SocietyStatus;
import com.coop_connect.enums.UserRole;
import com.coop_connect.repository.CooperativeSocietyRepository;
import com.coop_connect.repository.UserRepository;
import java.util.List;
import com.coop_connect.dtos.PendingSocietyResponseDto;
import com.coop_connect.entities.CooperativeSociety;
import com.coop_connect.enums.SocietyStatus;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class SocietyServiceImpl implements SocietyService {

    private final CooperativeSocietyRepository societyRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Override
    public String registerSociety(SocietyRegisterRequest request) {

        // 1. Check duplicate society registration number
        if (societyRepo.existsByRegistrationNumber(
                request.registrationNumber())) {
            throw new RuntimeException(
                    "Society registration number already exists");
        }

        // 2. Check duplicate admin email
        if (userRepo.existsByEmail(request.adminEmail())) {
            throw new RuntimeException(
                    "Admin email already registered");
        }

        // 3. Check duplicate admin phone
        if (userRepo.existsByPhone(request.adminPhone())) {
            throw new RuntimeException(
                    "Admin phone already registered");
        }

        // 4. Fetch parent federation
        CooperativeSociety parentSociety =
                societyRepo.findById(request.parentSocietyId())
                .orElseThrow(() ->
                    new RuntimeException("Federation not found"));

        // 5. Verify parent is actually a federation
        if (parentSociety.getLevel() != SocietyLevel.FEDERATION) {
            throw new RuntimeException(
                    "Parent society must be a federation");
        }

        // 6. Create society
        CooperativeSociety society = new CooperativeSociety();

        society.setName(request.name());
        society.setRegistrationNumber(request.registrationNumber());
        society.setCity(request.city());
        society.setPincode(request.pincode());
        society.setLevel(SocietyLevel.SOCIETY);
        society.setStatus(SocietyStatus.PENDING);
        society.setParentSociety(parentSociety);

        // 7. Save society first to generate its ID
        societyRepo.save(society);

        // 8. Create Society Admin
        User admin = new User();

        admin.setFullName(request.adminFullName());
        admin.setEmail(request.adminEmail());
        admin.setPhone(request.adminPhone());
        admin.setPassword(encoder.encode(request.adminPassword()));
        admin.setRole(UserRole.ROLE_SOCIETY_ADMIN);
        admin.setSociety(society);

        // 9. Save admin
        userRepo.save(admin);

        return "Society registration submitted successfully. Awaiting approval.";
    }
    
    
    @Override
    public List<PendingSocietyResponseDto> getPendingSocieties(Long federationId) {

        List<CooperativeSociety> societies =
                societyRepo.findByParentSociety_IdAndStatus(
                        federationId, SocietyStatus.PENDING);

        return societies.stream()
                .map(society -> new PendingSocietyResponseDto(
                        society.getId(),
                        society.getName(),
                        society.getRegistrationNumber(),
                        society.getCity(),
                        society.getPincode()
                ))
                .toList();
    }

    @Override
    public String approveSociety(Long societyId, Long federationId) {

        CooperativeSociety society = societyRepo
                .findByIdAndParentSociety_Id(societyId, federationId)
                .orElseThrow(() -> new RuntimeException(
                        "Society not found under your federation"));

        if (society.getStatus() != SocietyStatus.PENDING) {
            throw new RuntimeException("Society is not pending approval");
        }

        society.setStatus(SocietyStatus.ACTIVE);
        societyRepo.save(society);

        return "Society approved successfully";
    }

    @Override
    public String rejectSociety(Long societyId, Long federationId) {

        CooperativeSociety society = societyRepo
                .findByIdAndParentSociety_Id(societyId, federationId)
                .orElseThrow(() -> new RuntimeException(
                        "Society not found under your federation"));

        if (society.getStatus() != SocietyStatus.PENDING) {
            throw new RuntimeException("Society is not pending approval");
        }

        society.setStatus(SocietyStatus.REJECTED);
        societyRepo.save(society);

        return "Society rejected successfully";
    }
    
    
}