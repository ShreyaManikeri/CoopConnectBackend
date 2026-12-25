//package com.coop_connect.repository;
//
//public interface WorkerProfileRepository {
//
//}

package com.coop_connect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coop_connect.entities.WorkerProfile;
import com.coop_connect.enums.WorkerStatus;

public interface WorkerProfileRepository
        extends JpaRepository<WorkerProfile, Long> {

	
	// Get pending workers belonging to a particular society
    List<WorkerProfile> findByStatusAndUser_Society_Id(
            WorkerStatus status, Long societyId);

    // Find a worker only if they belong to the given society
    Optional<WorkerProfile> findByIdAndUser_Society_Id(
            Long workerId, Long societyId);
}