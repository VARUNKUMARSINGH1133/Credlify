package com.Credlify.demo.repository;

import com.Credlify.demo.model.BusinessProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessProfileRepository extends JpaRepository<BusinessProfile,Long> {
    List<BusinessProfile> findByOwner_Id(Long ownerId);
}