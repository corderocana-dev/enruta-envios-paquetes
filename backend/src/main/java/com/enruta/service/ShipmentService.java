package com.enruta.service;

import com.enruta.dto.ShipmentRequest;
import com.enruta.dto.ShipmentResponse;
import com.enruta.dto.StatusHistoryResponse;
import com.enruta.entity.Shipment;
import com.enruta.entity.ShipmentStatus;
import com.enruta.entity.StatusHistory;
import com.enruta.entity.User;
import com.enruta.exception.BusinessRuleException;
import com.enruta.exception.ResourceNotFoundException;
import com.enruta.repository.ShipmentRepository;
import com.enruta.repository.StatusHistoryRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas de negocio de los envíos. */
@Service
@Transactional(readOnly = true)
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final CourierService courierService;
    private final TrackingCodeGenerator trackingCodeGenerator;
    private final DeliveryDateCalculator deliveryDateCalculator;
    private final Clock clock;

    /** Spring crea estas piezas y las entrega aquí: es la inyección de dependencias. */
    public ShipmentService(ShipmentRepository shipmentRepository, StatusHistoryRepository statusHistoryRepository,
                           CourierService courierService, TrackingCodeGenerator trackingCodeGenerator,
                           DeliveryDateCalculator deliveryDateCalculator, Clock clock) {
        this.shipmentRepository = shipmentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.courierService = courierService;
        this.trackingCodeGenerator = trackingCodeGenerator;
        this.deliveryDateCalculator = deliveryDateCalculator;
        this.clock = clock;
    }

    /** Guarda el envío y su primera línea de historial. Si algo falla, no se guarda ninguna de las dos cosas. */
    @Transactional
    public ShipmentResponse create(ShipmentRequest request) {
        LocalDate expectedDate = deliveryDateCalculator.calculate(LocalDate.now(clock), request.serviceType());
        Shipment shipment = new Shipment(newTrackingCode(), request.serviceType(), expectedDate);
        copyEditableFields(request, shipment);
        shipmentRepository.save(shipment);
        // Sin usuario hasta que exista el inicio de sesión (fase 4)
        statusHistoryRepository.save(
                new StatusHistory(shipment, shipment.getStatus(), null, "Envío registrado", null));
        return ShipmentResponse.from(shipment);
    }

    /** @param status si es {@code null}, devuelve los envíos en cualquier estado */
    public Page<ShipmentResponse> findAll(ShipmentStatus status, Pageable pageable) {
        Page<Shipment> shipments = status == null
                ? shipmentRepository.findAll(pageable)
                : shipmentRepository.findByStatus(status, pageable);
        return shipments.map(ShipmentResponse::from);
    }

    public Page<ShipmentResponse> findByCourier(Long courierId, Pageable pageable) {
        courierService.getCourier(courierId); // responde 404 si el repartidor no existe
        return shipmentRepository.findByCourierId(courierId, pageable).map(ShipmentResponse::from);
    }

    public ShipmentResponse findById(Long id) {
        return ShipmentResponse.from(getShipment(id));
    }

    public List<StatusHistoryResponse> findHistory(Long id) {
        getShipment(id); // responde 404 si el envío no existe
        return statusHistoryRepository.findByShipmentIdOrderByChangedAtAscIdAsc(id).stream()
                .map(StatusHistoryResponse::from)
                .toList();
    }

    @Transactional
    public ShipmentResponse update(Long id, ShipmentRequest request) {
        Shipment shipment = getShipment(id);
        if (shipment.getStatus() == ShipmentStatus.ENTREGADO) {
            throw new BusinessRuleException("No se puede modificar un envío ya entregado");
        }
        if (shipment.getServiceType() != request.serviceType()) {
            LocalDate registeredOn = LocalDate.ofInstant(shipment.getCreatedAt(), clock.getZone());
            shipment.changeService(request.serviceType(),
                    deliveryDateCalculator.calculate(registeredOn, request.serviceType()));
        }
        copyEditableFields(request, shipment);
        // flush: guarda ya, para devolver la fecha de modificación actualizada
        return ShipmentResponse.from(shipmentRepository.saveAndFlush(shipment));
    }

    /** Asigna el envío a un repartidor. Si ya tenía otro, lo sustituye. */
    @Transactional
    public ShipmentResponse assignCourier(Long id, Long courierId) {
        Shipment shipment = getShipment(id);
        if (shipment.getStatus() == ShipmentStatus.ENTREGADO) {
            throw new BusinessRuleException("No se puede asignar un envío ya entregado");
        }
        User courier = courierService.getCourier(courierId);
        if (!courier.isActive()) {
            throw new BusinessRuleException("No se pueden asignar envíos a un repartidor inactivo");
        }
        shipment.setCourier(courier);
        return ShipmentResponse.from(shipmentRepository.saveAndFlush(shipment));
    }

    @Transactional
    public void delete(Long id) {
        Shipment shipment = getShipment(id);
        if (shipment.getStatus() != ShipmentStatus.REGISTRADO) {
            throw new BusinessRuleException("Solo se puede eliminar un envío que aún no se ha recogido");
        }
        statusHistoryRepository.deleteByShipmentId(id);
        shipmentRepository.delete(shipment);
    }

    private Shipment getShipment(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún envío con id " + id));
    }

    private String newTrackingCode() {
        String code;
        do {
            code = trackingCodeGenerator.generate();
        } while (shipmentRepository.existsByTrackingCode(code));
        return code;
    }

    private void copyEditableFields(ShipmentRequest request, Shipment shipment) {
        shipment.setSenderName(request.senderName());
        shipment.setRecipientName(request.recipientName());
        shipment.setRecipientPhone(request.recipientPhone());
        shipment.setDeliveryAddress(request.deliveryAddress());
        shipment.setPostalCode(request.postalCode());
        shipment.setCity(request.city());
        shipment.setWeightKg(request.weightKg());
    }
}
