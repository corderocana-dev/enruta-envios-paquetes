package com.enruta.controller;

import com.enruta.dto.AssignCourierRequest;
import com.enruta.dto.ShipmentRequest;
import com.enruta.dto.ShipmentResponse;
import com.enruta.dto.StatusHistoryResponse;
import com.enruta.entity.ShipmentStatus;
import com.enruta.service.ShipmentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de envíos. Solo recibe y responde: las reglas están en el servicio. */
@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    /** Responde 201 y, en la cabecera Location, la dirección del envío creado. */
    @PostMapping
    public ResponseEntity<ShipmentResponse> create(@Valid @RequestBody ShipmentRequest request) {
        ShipmentResponse created = shipmentService.create(request);
        return ResponseEntity.created(URI.create("/api/shipments/" + created.id())).body(created);
    }

    /** Ejemplo: /api/shipments?status=REGISTRADO&page=0&size=10 */
    @GetMapping
    public PagedModel<ShipmentResponse> findAll(
            @RequestParam(required = false) ShipmentStatus status,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(shipmentService.findAll(status, pageable));
    }

    @GetMapping("/{id}")
    public ShipmentResponse findById(@PathVariable Long id) {
        return shipmentService.findById(id);
    }

    @GetMapping("/{id}/history")
    public List<StatusHistoryResponse> findHistory(@PathVariable Long id) {
        return shipmentService.findHistory(id);
    }

    @PutMapping("/{id}")
    public ShipmentResponse update(@PathVariable Long id, @Valid @RequestBody ShipmentRequest request) {
        return shipmentService.update(id, request);
    }

    @PutMapping("/{id}/courier")
    public ShipmentResponse assignCourier(@PathVariable Long id, @Valid @RequestBody AssignCourierRequest request) {
        return shipmentService.assignCourier(id, request.courierId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        shipmentService.delete(id);
    }
}
