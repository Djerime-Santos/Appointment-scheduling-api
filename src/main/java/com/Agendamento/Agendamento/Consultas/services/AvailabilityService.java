package com.Agendamento.Agendamento.Consultas.services;

import com.Agendamento.Agendamento.Consultas.dtos.availability.AvailabilityRequest;
import com.Agendamento.Agendamento.Consultas.dtos.availability.AvailabilityResponse;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.exceptions.BadRequestException;
import com.Agendamento.Agendamento.Consultas.exceptions.ConflictException;
import com.Agendamento.Agendamento.Consultas.exceptions.ForbiddenException;
import com.Agendamento.Agendamento.Consultas.exceptions.NotFoundException;
import com.Agendamento.Agendamento.Consultas.models.AvailabilitySlot;
import com.Agendamento.Agendamento.Consultas.models.ServiceOffering;
import com.Agendamento.Agendamento.Consultas.models.User;
import com.Agendamento.Agendamento.Consultas.repositories.AvailabilitySlotRepository;
import com.Agendamento.Agendamento.Consultas.repositories.ServiceOfferingRepository;
import com.Agendamento.Agendamento.Consultas.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.util.List;

@Service
public class AvailabilityService {

    private final UserRepository userRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final ServiceOfferingRepository serviceOfferingRepository;

    public AvailabilityService(UserRepository userRepository, AvailabilitySlotRepository availabilitySlotRepository, ServiceOfferingRepository serviceOfferingRepository) {
        this.userRepository = userRepository;
        this.availabilitySlotRepository = availabilitySlotRepository;
        this.serviceOfferingRepository = serviceOfferingRepository;
    }

    @Transactional
    public AvailabilityResponse addSlot(Long providerId, AvailabilityRequest req) {

        User provider = userRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Prestador não encontrado."));

        if (provider.getRole() != Role.PROVIDER && provider.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Apenas prestadores (PROVIDER) ou administradores (ADMIN) podem adicionar disponibilidade.");
        }

        if (req.serviceId() != null) {
            ServiceOffering service = serviceOfferingRepository.findById(req.serviceId())
                    .orElseThrow(() -> new NotFoundException("Serviço não encontrado."));

            boolean isOwner = service.getProvider() != null && service.getProvider().getId().equals(providerId);
            if (!isOwner && provider.getRole() != Role.ADMIN) {
                throw new ForbiddenException("O prestador não é o proprietário deste serviço.");
            }
        }

        if (req.dayOfWeek() == null || req.startTime() == null || req.endTime() == null) {
            throw new BadRequestException("Dia da semana, hora de início e hora de fim são obrigatórios.");
        }

        if (!req.startTime().isBefore(req.endTime())) {
            throw new BadRequestException(("A hora de inicio(startTime) deve ser anterior da data do fim(endTime)."));
        }

        List<AvailabilitySlot> existingSlots = availabilitySlotRepository
                .findByProviderIdAndDayOfWeekAndActiveTrue(providerId, req.dayOfWeek());

        boolean overlaps = existingSlots.stream()
                .anyMatch(slot -> intervalOverlap(
                        req.startTime(), req.endTime(),
                        slot.getStartTime(), slot.getEndTime()
                ));

        if (overlaps) {
            throw new ConflictException("O novo bloco de disponibilidade sobrepõe-se a um bloco ativo existente.");
        }

        AvailabilitySlot slot = new AvailabilitySlot();
        slot.setProvider(provider);
        slot.setDayOfWeek(req.dayOfWeek());
        slot.setStartTime(req.startTime());
        slot.setEndTime(req.endTime());
        slot.setActive(true);

        AvailabilitySlot saved = availabilitySlotRepository.save(slot);
        return AvailabilityResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> listByProvider(Long providerId){
        if (!userRepository.existsById(providerId)) {
            throw new NotFoundException("Prestador não encontrado.");
        }

        return availabilitySlotRepository.findByProviderIdAndActiveTrue(providerId)
                .stream()
                .map(AvailabilityResponse::from)
                .toList();
    }

    private boolean intervalOverlap(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }
}
