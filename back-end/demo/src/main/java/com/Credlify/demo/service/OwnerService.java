package com.Credlify.demo.service;

import com.Credlify.demo.config.UserPrincipal;
import com.Credlify.demo.dto.BusinessProfileDTO;
import com.Credlify.demo.dto.StaffDTO;
import com.Credlify.demo.model.BusinessProfile;
import com.Credlify.demo.model.Users;
import com.Credlify.demo.repository.BusinessProfileRepository;
import com.Credlify.demo.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private static final Logger logger = LoggerFactory.getLogger(OwnerService.class);

    @Autowired
    UsersRepository usersRepository;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    private JWTService jwtService;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    private final BusinessProfileRepository businessProfileRepository;

    public BusinessProfileDTO createBusinessProfile(BusinessProfileDTO dto, Long ownerId) {
        logger.info("Creating business profile for ownerId={}", ownerId);
        Users owner = usersRepository.findById(ownerId)
                .orElseThrow(() -> {
                    logger.error("Owner not found for id={}", ownerId);
                    return new RuntimeException("Owner not found");
                });

        BusinessProfile businessProfile = BusinessProfile.builder()
                .businessName(dto.getBusinessName())
                .address(dto.getAddress())
                .contactEmail(dto.getContactEmail())
                .contactPhone(dto.getContactPhone())
                .owner(owner)
                .build();

        BusinessProfile savedProfile = businessProfileRepository.save(businessProfile);

        owner.getBusinessProfiles().add(savedProfile);
        usersRepository.save(owner);

        logger.info("Business profile created with id={} for ownerId={}", savedProfile.getId(), ownerId);

        return BusinessProfileDTO.builder()
                .id(savedProfile.getId())
                .businessName(savedProfile.getBusinessName())
                .address(savedProfile.getAddress())
                .contactEmail(savedProfile.getContactEmail())
                .contactPhone(savedProfile.getContactPhone())
                .ownerId(owner.getId())
                .build();
    }

    public Users addStaffToBusiness(Long businessId, StaffDTO dto, Long ownerId) {
        logger.info("Adding staff to businessId={} by ownerId={}", businessId, ownerId);
        BusinessProfile businessProfile = businessProfileRepository.findById(businessId)
                .orElseThrow(() -> {
                    logger.error("Business profile not found for id={}", businessId);
                    return new RuntimeException("Business profile not found");
                });

        if (!businessProfile.getOwner().getId().equals(ownerId)) {
            logger.warn("Unauthorized attempt to add staff to businessId={} by ownerId={}", businessId, ownerId);
            throw new RuntimeException("Not authorized to add staff to this business");
        }

        String encodedpassword = encoder.encode(dto.getPassword());

        Users staff = Users.builder()
                .username(dto.getUsername())
                .password(encodedpassword)
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .role(dto.getRole())
                .isAccountVerified(true)
                .businessProfiles(new ArrayList<>())
                .build();

        staff.getBusinessProfiles().add(businessProfile);
        staff = usersRepository.save(staff);

        businessProfile.getUsers().add(staff);
        businessProfileRepository.save(businessProfile);

        logger.info("Staff added with id={} to businessId={}", staff.getId(), businessId);

        return staff;
    }

    public void deleteStaffAndCashier(Long Id, Long ownerId) {
        logger.info("Deleting staff/cashier with id={} by ownerId={}", Id, ownerId);
        Users staff = usersRepository.findById(Id)
                .orElseThrow(() -> {
                    logger.error("Staff not found for id={}", Id);
                    return new RuntimeException("Staff not found");
                });

        boolean isStaffOfOwner = staff.getBusinessProfiles().stream()
                .anyMatch(bp -> bp.getOwner().getId().equals(ownerId));

        if (!isStaffOfOwner) {
            logger.warn("Unauthorized attempt to delete staffId={} by ownerId={}", Id, ownerId);
            throw new RuntimeException("Not authorized to delete this staff member");
        }

        usersRepository.delete(staff);
        logger.info("Staff deleted with id={}", Id);
    }

    public List<Users> getAllStaff(Long ownerId) {
        logger.info("Fetching all staff for ownerId={}", ownerId);
        List<BusinessProfile> ownerBusinesses = businessProfileRepository.findByOwner_Id(ownerId);
        Set<Users> staffSet = new HashSet<>();
        for (BusinessProfile bp : ownerBusinesses) {
            staffSet.addAll(bp.getUsers());
        }
        logger.info("Found {} staff for ownerId={}", staffSet.size(), ownerId);
        return new ArrayList<>(staffSet);
    }

    public List<BusinessProfile> getAllBusinesses(Long ownerId) {
        logger.info("Fetching all businesses for ownerId={}", ownerId);
        List<BusinessProfile> businesses = businessProfileRepository.findByOwner_Id(ownerId);
        logger.info("Found {} businesses for ownerId={}", businesses.size(), ownerId);
        return businesses;
    }

    public Users updateStaff(Long staffId, StaffDTO dto, Authentication authentication) {
        logger.info("Updating staffId={} by user={}", staffId, authentication.getName());
        Users staff = usersRepository.findById(staffId)
                .orElseThrow(() -> {
                    logger.error("Staff not found for id={}", staffId);
                    return new RuntimeException("Staff not found");
                });
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        Long currentUserId = principal.getId();
        boolean isSelf = staff.getId().equals(currentUserId);
        boolean isOwner = staff.getBusinessProfiles().stream()
                .anyMatch(bp -> bp.getOwner().getId().equals(currentUserId));

        if (!isSelf && !isOwner) {
            logger.warn("Unauthorized attempt to update staffId={} by userId={}", staffId, currentUserId);
            throw new RuntimeException("Not authorized to update this staff member");
        }

        staff.setUsername(dto.getUsername());
        staff.setEmail(dto.getEmail());
        staff.setPhone(dto.getPhone());
        usersRepository.save(staff);

        logger.info("Staff updated with id={}", staffId);

        return staff;
    }

    public BusinessProfile updateBusiness(Long businessId, BusinessProfileDTO dto, Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        Long currentOwnerId = principal.getId();

        logger.info("Updating businessId={} by ownerId={}", businessId, currentOwnerId);

        BusinessProfile business = businessProfileRepository.findById(businessId)
                .orElseThrow(() -> {
                    logger.error("Business not found for id={}", businessId);
                    return new RuntimeException("Business not found");
                });

        if (!business.getOwner().getId().equals(currentOwnerId)) {
            logger.warn("Unauthorized attempt to update businessId={} by ownerId={}", businessId, currentOwnerId);
            throw new RuntimeException("Not authorized to update this business");
        }

        business.setBusinessName(dto.getBusinessName());
        business.setAddress(dto.getAddress());
        business.setContactEmail(dto.getContactEmail());
        business.setContactPhone(dto.getContactPhone());

        businessProfileRepository.save(business);

        logger.info("Business updated with id={}", businessId);

        return business;
    }

    public Long getCurrentOwnerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();
        logger.debug("Fetched current owner id={}", userDetails.getId());
        return userDetails.getId();
    }

    public BusinessProfile getBusinessById(Long businessId, Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        Long currentOwnerId = principal.getId();

        logger.info("Fetching businessId={} by ownerId={}", businessId, currentOwnerId);

        BusinessProfile businessProfile = businessProfileRepository.findById(businessId)
                .orElseThrow(() -> {
                    logger.error("Business profile not found for id={}", businessId);
                    return new RuntimeException("Business profile not found");
                });

        if (!businessProfile.getOwner().getId().equals(currentOwnerId)) {
            logger.warn("Unauthorized attempt to view businessId={} by ownerId={}", businessId, currentOwnerId);
            throw new RuntimeException("Not authorized to view this business");
        }

        logger.info("Business profile fetched with id={}", businessId);

        return businessProfile;
    }

    public Users getStaffById(Long staffId) {
        Long currentOwnerId = getCurrentOwnerId();
        logger.info("Fetching staffId={} by ownerId={}", staffId, currentOwnerId);
        Users staff = usersRepository.findById(staffId)
                .orElseThrow(() -> {
                    logger.error("Staff not found for id={}", staffId);
                    return new RuntimeException("Staff not found");
                });

        boolean isStaffOfOwner = staff.getBusinessProfiles().stream()
                .anyMatch(bp -> bp.getOwner().getId().equals(currentOwnerId));

        if (!isStaffOfOwner) {
            logger.warn("Unauthorized attempt to view staffId={} by ownerId={}", staffId, currentOwnerId);
            throw new RuntimeException("Not authorized to view this staff member");
        }

        logger.info("Staff fetched with id={}", staffId);

        return staff;
    }

    public String ChangePassword(Long id, String currentpassword, String newpassword) {
        logger.info("Changing password for userId={}", id);
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("User not found for id={}", id);
                    return new NoSuchElementException("User not found");
                });

        if (!encoder.matches(currentpassword, user.getPassword())) {
            logger.warn("Incorrect current password for userId={}", id);
            return "Current password is incorrect";
        }

        user.setPassword(encoder.encode(newpassword));
        usersRepository.save(user);
        logger.info("password changed successfully for userId={}", id);
        return "password changed successfully";
    }
}

//    public void deleteBusinessProfile(Long businessId, Long ownerId) {
//        BusinessProfile businessProfile = businessProfileRepository.findById(businessId)
//                .orElseThrow(() -> new RuntimeException("Business profile not found"));
//
//        if (!businessProfile.getOwner().getId().equals(ownerId)) {
//            throw new RuntimeException("Not authorized to delete this business");
//        }
//
//        businessProfileRepository.delete(businessProfile);
//    }