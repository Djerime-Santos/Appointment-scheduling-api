package com.Agendamento.Agendamento.Consultas.services;

import com.Agendamento.Agendamento.Consultas.dtos.services.ServiceRequest;
import com.Agendamento.Agendamento.Consultas.dtos.services.ServiceResponse;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.exceptions.BadRequestException;
import com.Agendamento.Agendamento.Consultas.exceptions.ForbiddenException;
import com.Agendamento.Agendamento.Consultas.exceptions.NotFoundException;
import com.Agendamento.Agendamento.Consultas.models.ServiceOffering;
import com.Agendamento.Agendamento.Consultas.models.User;
import com.Agendamento.Agendamento.Consultas.repositories.ServiceOfferingRepository;
import com.Agendamento.Agendamento.Consultas.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import org.springframework.data.domain.Pageable;

@Service
public class ServiceCatalogService {

    private final UserRepository userRepository;
    private final ServiceOfferingRepository serviceOfferingRepository;

    public ServiceCatalogService(UserRepository userRepository, ServiceOfferingRepository serviceOfferingRepository) {
        this.userRepository = userRepository;
        this.serviceOfferingRepository = serviceOfferingRepository;
    }

    @Transactional
    public ServiceResponse create (Long providerId, ServiceRequest req) {
        String normalizedName = req.name() != null ? req.name().trim() : "";

        User provider = userRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Utilizador não encontrado."));

        if (provider.getRole() != Role.PROVIDER && provider.getRole() != Role.ADMIN) {
            throw new BadRequestException("Apenas prestadores (PROVIDER) ou administradores (ADMIN) podem criar serviços.");
        }

        if (req.durationMinutes() == null || req.durationMinutes() <= 0) {
            throw new BadRequestException("A duração do serviço deve ser maior que zero.");
        }

        if (req.price() == null || req.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("O preço do serviço não pode ser negativo.");
        }

        ServiceOffering serviceOffering = new ServiceOffering();
        serviceOffering.setName(normalizedName);
        serviceOffering.setDescription(req.description() != null ? req.description().trim() : null);
        serviceOffering.setDurationMinutes(req.durationMinutes());
        serviceOffering.setPrice(req.price());
        serviceOffering.setActive(true);
        serviceOffering.setProvider(provider);

        ServiceOffering service =  serviceOfferingRepository.save(serviceOffering);
        return ServiceResponse.from(service);
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> listActive (Long providerId, Pageable pageable) {
        Page<ServiceOffering> page = (providerId != null)
                ? serviceOfferingRepository.findByProviderIdAndActiveTrue(providerId, pageable)
                : serviceOfferingRepository.findByActiveTrue(pageable);

        return page.map(ServiceResponse::from);
    }

    @Transactional
    public ServiceResponse update (Long serviceId, Long actorId, boolean isAdmin, ServiceRequest req) {
        ServiceOffering service = serviceOfferingRepository.findById(serviceId)
                .orElseThrow(() -> new NotFoundException("Servico não encontrado."));

        boolean isOwner = service.getProvider() != null && service.getProvider().getId().equals(actorId);
        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("Acesso negado.");
        }

        if (req.name() != null) {
            String normalizedName = req.name().trim();
            if (normalizedName.isEmpty()) {
                throw new BadRequestException("O nome do serviço não pode estar em branco.");
            }
            service.setName(normalizedName);
        }

        if (req.description() != null) {
            service.setDescription(req.description().trim());
        }

        if (req.durationMinutes() != null) {
            if (req.durationMinutes() <= 0) {
                throw new BadRequestException("A duração do serviço deve ser maior que zero.");
            }
            service.setDurationMinutes(req.durationMinutes());
        }

        if (req.price() != null) {
            if (req.price().compareTo(BigDecimal.ZERO) < 0) {
                throw new BadRequestException("O preço do serviço não pode ser negativo.");
            }
            service.setPrice(req.price());
        }

        ServiceOffering serviceUpdated = serviceOfferingRepository.save(service);
        return ServiceResponse.from(serviceUpdated);
    }


}

























