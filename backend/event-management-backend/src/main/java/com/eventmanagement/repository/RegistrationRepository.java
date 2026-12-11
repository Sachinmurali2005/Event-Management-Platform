package com.eventmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eventmanagement.entity.Registration;

@Repository
public interface RegistrationRepository
        extends JpaRepository<Registration, Long> {

    List<Registration> findByEvent_Id(Long eventId);

    boolean existsByRegistrationCode(String registrationCode);

    List<Registration> findByEvent_Organization_Email(String email);
}