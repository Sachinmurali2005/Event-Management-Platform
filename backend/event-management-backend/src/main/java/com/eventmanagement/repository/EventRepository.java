package com.eventmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Organization;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Find all events created by a particular organization
    List<Event> findByOrganization(Organization organization);

    // Find event by ID and organization
    List<Event> findByIdAndOrganization(Long id, Organization organization);
    List<Event> findByOrganization_Email(String email);
    Optional<Event> findByIdAndOrganization_Email(Long id, String email);
    List<Event> findByStatus(String status);
    Optional<Event> findByIdAndStatus(Long id, String status);
}