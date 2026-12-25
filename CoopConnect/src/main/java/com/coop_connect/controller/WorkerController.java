//package com.coop_connect.controller;
//
//public class WorkerController {
//
//}

package com.coop_connect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coop_connect.dtos.PendingWorkerResponseDto;
import com.coop_connect.dtos.WorkerRegisterRequest;
import com.coop_connect.security.CustomUserDetails;
import com.coop_connect.service.WorkerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    @PostMapping("/register")
    public ResponseEntity<String> registerWorker(
            @RequestBody @Valid WorkerRegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workerService.registerWorker(request));
    }
    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('ROLE_SOCIETY_ADMIN')")
    public ResponseEntity<List<PendingWorkerResponseDto>> getPendingWorkers(
            @AuthenticationPrincipal CustomUserDetails principal) {

        Long societyId = principal.getDetails().getSociety().getId();

        return ResponseEntity.ok(
                workerService.getPendingWorkers(societyId)
        );
    }
}
