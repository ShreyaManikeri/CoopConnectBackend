//package com.coop_connect.controller;
//
//public class SocietyController {
//
//}

package com.coop_connect.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coop_connect.dtos.PendingSocietyResponseDto;
import com.coop_connect.dtos.SocietyRegisterRequest;
import com.coop_connect.security.CustomUserDetails;
import com.coop_connect.service.SocietyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.coop_connect.dtos.PendingSocietyResponseDto;
import com.coop_connect.security.CustomUserDetails;
@RestController
@RequestMapping("/societies")
@RequiredArgsConstructor
public class SocietyController {

    private final SocietyService societyService;

    /*
     * Society Registration
     * URI - /societies/register
     * Method - POST
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerSociety(
            @RequestBody @Valid SocietyRegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(societyService.registerSociety(request));
    }
    
    @GetMapping("/pending")
    public ResponseEntity<List<PendingSocietyResponseDto>> getPendingSocieties(
            @AuthenticationPrincipal CustomUserDetails principal) {

        Long federationId = principal.getDetails().getSociety().getId();

        return ResponseEntity.ok(
                societyService.getPendingSocieties(federationId));
    }


    @PatchMapping("/{societyId}/approve")
    public ResponseEntity<String> approveSociety(
            @PathVariable Long societyId,
            @AuthenticationPrincipal CustomUserDetails principal) {

        Long federationId = principal.getDetails().getSociety().getId();

        return ResponseEntity.ok(
                societyService.approveSociety(societyId, federationId));
    }


    @PatchMapping("/{societyId}/reject")
    public ResponseEntity<String> rejectSociety(
            @PathVariable Long societyId,
            @AuthenticationPrincipal CustomUserDetails principal) {

        Long federationId = principal.getDetails().getSociety().getId();

        return ResponseEntity.ok(
                societyService.rejectSociety(societyId, federationId));
    }
}
