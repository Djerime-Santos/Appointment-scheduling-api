package com.Agendamento.Agendamento.Consultas.services;

import com.Agendamento.Agendamento.Consultas.dtos.appointments.AppointmentRequest;
import com.Agendamento.Agendamento.Consultas.dtos.appointments.AppointmentResponse;
import com.Agendamento.Agendamento.Consultas.enums.AppointmentStatus;
import com.Agendamento.Agendamento.Consultas.enums.Role;
import com.Agendamento.Agendamento.Consultas.exceptions.BadRequestException;
import com.Agendamento.Agendamento.Consultas.exceptions.ConflictException;
import com.Agendamento.Agendamento.Consultas.exceptions.ForbiddenException;
import com.Agendamento.Agendamento.Consultas.exceptions.NotFoundException;
import com.Agendamento.Agendamento.Consultas.models.Appointment;
import com.Agendamento.Agendamento.Consultas.models.AvailabilitySlot;
import com.Agendamento.Agendamento.Consultas.models.ServiceOffering;
import com.Agendamento.Agendamento.Consultas.models.User;
import com.Agendamento.Agendamento.Consultas.repositories.AppointmentRepository;
import com.Agendamento.Agendamento.Consultas.repositories.AvailabilitySlotRepository;
import com.Agendamento.Agendamento.Consultas.repositories.ServiceOfferingRepository;
import com.Agendamento.Agendamento.Consultas.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final ServiceOfferingRepository serviceOfferingRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;

    public AppointmentService(UserRepository userRepository, AppointmentRepository appointmentRepository, ServiceOfferingRepository serviceOfferingRepository, AvailabilitySlotRepository availabilitySlotRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.serviceOfferingRepository = serviceOfferingRepository;
        this.availabilitySlotRepository = availabilitySlotRepository;
    }

    @Transactional
    public AppointmentResponse create(Long clientId, AppointmentRequest req) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado"));

        ServiceOffering service = serviceOfferingRepository.findById(req.serviceId())
                .filter(ServiceOffering::isActive)
                .orElseThrow(() -> new NotFoundException("Serviço ativo não encontrado"));

        User provider = service.getProvider();
        if (provider == null) {
            throw new NotFoundException("Prestador do serviço não encontrado.");
        }

        if (req.startAt() == null) {
            throw new NotFoundException("A data e hora de início (startAt) são obrigatórias.");
        }

        LocalDateTime startAt = req.startAt();
        if (!startAt.isAfter(LocalDateTime.now())) {
            throw new BadRequestException("A data da consulta deve ser futura.");
        }

        LocalDateTime endAt = startAt.plusMinutes(service.getDurationMinutes());

        // 2. Disponibilidade no mesmo DayOfWeek
        DayOfWeek dayOfWeek = startAt.getDayOfWeek();
        if (!endAt.toLocalDate().equals(startAt.toLocalDate())) {
            throw new BadRequestException("A consulta deve iniciar e terminar no mesmo dia.");
        }

        LocalTime startTime = startAt.toLocalTime();
        LocalTime endTime = endAt.toLocalTime();

        List<AvailabilitySlot> slots = availabilitySlotRepository.findByProviderIdAndDayOfWeekAndActiveTrue(provider.getId(), dayOfWeek);

        boolean fitsInAvailability = slots.stream()
                .anyMatch(slot -> !startTime.isBefore(slot.getStartTime()) && !endTime.isAfter(slot.getEndTime()));

        if (!fitsInAvailability) {
            throw new BadRequestException("O horário solicitado está fora da disponibilidade ativa do prestador.");
        }

        // 3. Sem conflito com agendamentos PENDING ou CONFIRMED
        List<AppointmentStatus> activeStatuses = List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);

        boolean hasConflict = appointmentRepository.existsOverlappingAppointment(
                provider.getId(),
                activeStatuses,
                startAt,
                endAt
        );

        if (hasConflict) {
            throw new ConflictException("Já existe um agendamento em conflito neste intervalo de horário.");
        }

        Appointment appointment = new Appointment();
        appointment.setClient(client);
        appointment.setProvider(provider);
        appointment.setService(service);
        appointment.setStartAt(startAt);
        appointment.setEndAt(endAt);
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setNotes(req.notes() != null ? req.notes().trim() : null);

        Appointment saved = appointmentRepository.save(appointment);
        return AppointmentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> listMine(Long userId, Role role, AppointmentStatus status, Pageable pageable) {
        Page<Appointment> page;

        if (role == Role.CLIENT) {
            page = (status != null)
                    ? appointmentRepository.findByClientIdAndStatus(userId, status, pageable)
                    : appointmentRepository.findByClientId(userId, pageable);
        } else if (role == Role.PROVIDER) {
            page = (status != null)
                    ? appointmentRepository.findByProviderIdAndStatus(userId, status, pageable)
                    : appointmentRepository.findByProviderId(userId, pageable);
        } else {
            throw new ForbiddenException("Perfil sem permissão para listar estes agendamentos.");
        }
        return page.map(AppointmentResponse::from);
    }

    @Transactional
    public AppointmentResponse changeStatus(Long id, Long actorId, Role role, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Agendamento não encontrado."));

        Long clientId = appointment.getClient() != null ? appointment.getClient().getId() : null;
        Long providerId = appointment.getProvider() != null ? appointment.getProvider().getId() : null;

        boolean isClient = clientId != null && clientId.equals(actorId);
        boolean isPorvider = providerId != null && providerId.equals(actorId);

        if (!isClient && !isPorvider) {
            throw new ForbiddenException("Apenas o cliente ou o prestador associado podem alterar o estado deste agendamento.");
        }

        if (newStatus == null) {
            throw new BadRequestException("O novo estado é obrigatório.");
        }

        AppointmentStatus currentStatus = appointment.getStatus();

        if (currentStatus == AppointmentStatus.COMPLETED || currentStatus == AppointmentStatus.CANCELLED) {
            throw new BadRequestException("Agendamentos concluídos ou cancelados não podem alterar de estado.");
        }

        boolean validTransition;
        if (role == Role.CLIENT && isClient) {
            validTransition = newStatus == AppointmentStatus.CANCELLED
                    && (currentStatus == AppointmentStatus.PENDING || currentStatus == AppointmentStatus.CONFIRMED);
        } else if (role == Role.PROVIDER && isPorvider) {
            validTransition = switch (currentStatus) {
                case PENDING -> newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED;
                case CONFIRMED -> newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED;
                default -> false;
            };
        } else {
            throw new ForbiddenException("O perfil atual não tem permissão para esta alteração de estado.");
        }

        if (!validTransition) {
            throw new BadRequestException("Transição de estado inválida de " + currentStatus + " para " + newStatus + ".");
        }

        appointment.setStatus(newStatus);
        Appointment updated = appointmentRepository.save(appointment);
        return AppointmentResponse.from(updated);
    }
}
