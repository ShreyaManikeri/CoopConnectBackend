//package com.coop_connect.service;
//
//public interface WorkerService {
//
//}

package com.coop_connect.service;

import java.util.List;

import com.coop_connect.dtos.PendingWorkerResponseDto;
import com.coop_connect.dtos.WorkerRegisterRequest;

public interface WorkerService {

    String registerWorker(WorkerRegisterRequest request);
    List<PendingWorkerResponseDto> getPendingWorkers(Long societyId);
    String approveWorker(Long workerId, Long societyId);
    String rejectWorker(Long workerId, Long societyId);
}