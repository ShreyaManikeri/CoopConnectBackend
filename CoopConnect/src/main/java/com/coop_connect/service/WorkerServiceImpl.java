//package com.coop_connect.service;
//
//public class WorkerServiceImpl {
//
//}
package com.coop_connect.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coop_connect.dtos.PendingWorkerResponseDto;
import com.coop_connect.dtos.WorkerRegisterRequest;
import com.coop_connect.entities.CooperativeSociety;
import com.coop_connect.entities.User;
import com.coop_connect.entities.WorkerProfile;
import com.coop_connect.enums.SocietyStatus;
import com.coop_connect.enums.UserRole;
import com.coop_connect.enums.WorkerStatus;
import com.coop_connect.repository.CooperativeSocietyRepository;
import com.coop_connect.repository.UserRepository;
import com.coop_connect.repository.WorkerProfileRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class WorkerServiceImpl implements WorkerService {

    private final UserRepository userRepo;
    private final WorkerProfileRepository workerRepo;
    private final CooperativeSocietyRepository societyRepo;
    private final PasswordEncoder encoder;

    @Override
    public String registerWorker(WorkerRegisterRequest request) {

        // 1. Check whether email already exists
        if (userRepo.existsByEmail(request.email())) {
            throw new RuntimeException("Email already registered");
        }

        // 2. Check whether phone already exists
        if (userRepo.existsByPhone(request.phone())) {
            throw new RuntimeException("Phone already registered");
        }

        // 3. Find the selected society
        CooperativeSociety society = societyRepo.findById(request.societyId())
                .orElseThrow(() ->
                    new RuntimeException("Society not found"));

        // 4. Check whether society is active
        if (society.getStatus() != SocietyStatus.ACTIVE) {
            throw new RuntimeException("Society is not active");
        }

        // 5. Create User
        User user = new User();

        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setPassword(encoder.encode(request.password()));
        user.setRole(UserRole.ROLE_WORKER);
        user.setSociety(society);

        userRepo.save(user);

        // 6. Create WorkerProfile
        WorkerProfile worker = new WorkerProfile();

        worker.setUser(user);
        worker.setMembershipId(request.membershipId());
        worker.setSkills(request.skills());
        worker.setBaseRate(request.baseRate());
        worker.setStatus(WorkerStatus.PENDING);

        workerRepo.save(worker);

        return "Worker registration submitted successfully. Awaiting approval.";
    }
    
    
    @Override
    public List<PendingWorkerResponseDto> getPendingWorkers(Long societyId) {

        List<WorkerProfile> list =
                workerRepo.findByStatusAndUser_Society_Id(
                        WorkerStatus.PENDING, societyId);

        return list.stream()
                .map(worker -> new PendingWorkerResponseDto(
                        worker.getId(),
                        worker.getUser().getFullName(),
                        worker.getUser().getEmail(),
                        worker.getUser().getPhone(),
                        worker.getMembershipId(),
                        worker.getSkills(),
                        worker.getBaseRate()
                ))
                .toList();
    }
    
    @Override
    public String approveWorker(Long workerId, Long societyId) {

        WorkerProfile worker = workerRepo
                .findByIdAndUser_Society_Id(workerId, societyId)
                .orElseThrow(() ->
                    new RuntimeException("Worker not found in your society"));

        if (worker.getStatus() != WorkerStatus.PENDING) {
            throw new RuntimeException("Worker is not in pending status");
        }

        worker.setStatus(WorkerStatus.APPROVED);

        workerRepo.save(worker);

        return "Worker approved successfully!";
    }
    
    @Override
    public String rejectWorker(Long workerId, Long societyId) {

        WorkerProfile worker = workerRepo
                .findByIdAndUser_Society_Id(workerId, societyId)
                .orElseThrow(() ->
                    new RuntimeException("Worker not found in your society"));

        if (worker.getStatus() != WorkerStatus.PENDING) {
            throw new RuntimeException("Worker is not in pending status");
        }

        worker.setStatus(WorkerStatus.REJECTED);

        workerRepo.save(worker);

        return "Worker rejected successfully!";
    }
}