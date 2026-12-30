package com.enruta.service;

import com.enruta.dto.CourierResponse;
import com.enruta.dto.CreateCourierRequest;
import com.enruta.dto.UpdateCourierRequest;
import com.enruta.entity.Role;
import com.enruta.entity.ShipmentStatus;
import com.enruta.entity.User;
import com.enruta.exception.BusinessRuleException;
import com.enruta.exception.ResourceNotFoundException;
import com.enruta.repository.ShipmentRepository;
import com.enruta.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestión de repartidores: usuarios con el rol REPARTIDOR. */
@Service
@Transactional(readOnly = true)
public class CourierService {

    private final UserRepository userRepository;
    private final ShipmentRepository shipmentRepository;
    private final PasswordEncoder passwordEncoder;

    public CourierService(UserRepository userRepository, ShipmentRepository shipmentRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.shipmentRepository = shipmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CourierResponse create(CreateCourierRequest request) {
        checkEmailIsFree(request.email());
        User courier = new User(request.fullName(), request.email(),
                passwordEncoder.encode(request.password()), Role.REPARTIDOR);
        return CourierResponse.from(userRepository.save(courier));
    }

    public List<CourierResponse> findAll() {
        return userRepository.findByRoleOrderByFullNameAsc(Role.REPARTIDOR).stream()
                .map(CourierResponse::from)
                .toList();
    }

    public CourierResponse findById(Long id) {
        return CourierResponse.from(getCourier(id));
    }

    @Transactional
    public CourierResponse update(Long id, UpdateCourierRequest request) {
        User courier = getCourier(id);
        if (!courier.getEmail().equals(User.normalizeEmail(request.email()))) {
            checkEmailIsFree(request.email());
        }
        if (courier.isActive() && !request.active()
                && shipmentRepository.existsByCourierIdAndStatusNot(id, ShipmentStatus.ENTREGADO)) {
            throw new BusinessRuleException(
                    "El repartidor tiene envíos pendientes. Asígnalos a otro antes de desactivarlo");
        }
        courier.update(request.fullName(), request.email(), request.active());
        return CourierResponse.from(courier);
    }

    /** Busca por id y rol: un administrador no es un repartidor. */
    User getCourier(Long id) {
        return userRepository.findByIdAndRole(id, Role.REPARTIDOR)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún repartidor con id " + id));
    }

    private void checkEmailIsFree(String email) {
        if (userRepository.existsByEmail(User.normalizeEmail(email))) {
            throw new BusinessRuleException("Ya existe un usuario con ese email");
        }
    }
}
