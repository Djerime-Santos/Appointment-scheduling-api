package com.Agendamento.Agendamento.Consultas.repositories;

import com.Agendamento.Agendamento.Consultas.models.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {

    List<AvailabilitySlot> findByProviderIdAndDayOfWeekAndActiveTrue(Long providerId, DayOfWeek dayOfWeek);
    List<AvailabilitySlot> findByProviderIdAndActiveTrue(Long providerId);
}
