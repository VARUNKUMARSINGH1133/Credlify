package com.Credlify.demo.controller;

import com.Credlify.demo.config.UserPrincipal;
import com.Credlify.demo.dto.BusinessProfileDTO;
import com.Credlify.demo.dto.ChangePasswordRequest;
import com.Credlify.demo.dto.StaffDTO;
import com.Credlify.demo.model.BusinessProfile;
import com.Credlify.demo.model.Users;
import com.Credlify.demo.repository.UsersRepository;
import com.Credlify.demo.service.OwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequiredArgsConstructor
public class OwnerController {
    private final OwnerService ownerService;
    private final UsersRepository usersRepository;
    private Long getAuthenticatedOwnerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();
        return userDetails.getId();
    }

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/business")
    public ResponseEntity<BusinessProfileDTO> createBusiness(@RequestBody BusinessProfileDTO dto) {
        Long ownerId = getAuthenticatedOwnerId();
        BusinessProfileDTO businessProfile = ownerService.createBusinessProfile(dto, ownerId);
        return ResponseEntity.ok(businessProfile);
    }

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/business/{businessId}/staff")
    public ResponseEntity<Users> addStaff(@PathVariable Long businessId, @RequestBody StaffDTO dto) {
        Long ownerId = getAuthenticatedOwnerId();
        System.out.println(ownerId);
        Users staff = ownerService.addStaffToBusiness(businessId, dto, ownerId);
        return ResponseEntity.ok(staff);
    }

//    @PreAuthorize("hasRole('OWNER')")
//    @DeleteMapping("/business/{businessId}")
//    public ResponseEntity<Void> deleteBusiness(@PathVariable Long businessId) {
//        Long ownerId = getAuthenticatedOwnerId();
//        ownerService.deleteBusinessProfile(businessId, ownerId);
//        return ResponseEntity.ok().build();
//    }

//    @PreAuthorize("hasRole('OWNER')")
//    @DeleteMapping("/staff/{Id}")
//    public ResponseEntity<Void> deleteStaff(@PathVariable Long Id) {
//        Long ownerId = getAuthenticatedOwnerId();
//        ownerService.deleteStaffAndCashier(Id, ownerId);
//        return ResponseEntity.ok().build();
//    }

    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/allbusiness/{ownerId}")
    public ResponseEntity<List<BusinessProfile>> getAllBusinesses(@PathVariable Long ownerId) {
        return ResponseEntity.ok(ownerService.getAllBusinesses(ownerId));
    }
    @PreAuthorize("hasRole('OWNER')")
    @PutMapping("/update-staff/{staffId}")
    public ResponseEntity<Users> updateStaff(
            @PathVariable Long staffId,
            @RequestBody StaffDTO staffDTO,
            Authentication authentication) {
        Users updatedStaff = ownerService.updateStaff(staffId, staffDTO, authentication);
        return ResponseEntity.ok(updatedStaff);
    }
    @PreAuthorize("hasRole('OWNER')")
    @PutMapping("/update/{businessId}")
    public ResponseEntity<BusinessProfile> updateBusiness(
            @PathVariable Long businessId,
            @RequestBody BusinessProfileDTO businessProfileDTO, Authentication authentication) {
        BusinessProfile updatedProfile = ownerService.updateBusiness(businessId, businessProfileDTO, authentication);
        return ResponseEntity.ok(updatedProfile);
    }

    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/get-all-staff/{ownerId}")
    public ResponseEntity<List<Users>> getAllStaff(@PathVariable Long ownerId) {
        return ResponseEntity.ok(ownerService.getAllStaff(ownerId));
    }

    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/getstaffbyid/{staffId}")
    public ResponseEntity<Users> getStaffById(@PathVariable Long staffId) {
        return ResponseEntity.ok(ownerService.getStaffById(staffId));
    }
    @PostMapping("/change-password/{id}")
    public ResponseEntity<String> ChangePassword(
            @PathVariable Long id,
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {


        String authenticatedUsername = authentication.getName();

        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (!user.getUsername().equals(authenticatedUsername)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only change your own password.");
        }

        String result = ownerService.ChangePassword(id, request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(result);
    }
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/getBusinessById/{businessId}")
    public ResponseEntity<BusinessProfile> getBusinessById(@PathVariable Long businessId,Authentication authentication) {
        return ResponseEntity.ok(ownerService.getBusinessById(businessId,authentication));
    }
//    @PreAuthorize("hasRole('OWNER')")
//    @GetMapping("")
}