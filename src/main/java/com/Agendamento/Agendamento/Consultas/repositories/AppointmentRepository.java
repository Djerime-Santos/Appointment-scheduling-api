package com.Agendamento.Agendamento.Consultas.repositories;

import com.Agendamento.Agendamento.Consultas.enums.AppointmentStatus;
import com.Agendamento.Agendamento.Consultas.models.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collection;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Page<Appointment> findByClientId(Long clientId, Pageable pageable);

    Page<Appointment> findByClientIdAndStatus(Long clientId, AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByProviderId(Long providerId, Pageable pageable);

    Page<Appointment> findByProviderIdAndStatus(Long providerId, AppointmentStatus status, Pageable pageable);

    @Query("""
            SELECT COUNT(a) > 0
            FROM Appointment a
            WHERE a.provider.id = :providerId
              AND a.status IN :activeStatuses
              AND a.startAt < :endAt
              AND a.endAt > :startAt
            """)
    boolean existsOverlappingAppointment(
            @Param("providerId") Long providerId,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt

    );

}
