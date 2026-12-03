package com.Agendamento.Agendamento.Consultas.repositories;

import com.Agendamento.Agendamento.Consultas.models.ServiceOffering;
import com.Agendamento.Agendamento.Consultas.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    List<ServiceOffering> findByProviderAndActiveTrue(User provider);
    Page<ServiceOffering> findByProviderIdAndActiveTrue(Long providerId, Pageable pageable);
    Page<ServiceOffering> findByActiveTrue(Pageable pageable);
    Optional<ServiceOffering> findByIdAndProviderId (Long id, Long providerId);
}
