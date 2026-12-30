package com.enruta.controller;

import com.enruta.dto.CourierResponse;
import com.enruta.dto.CreateCourierRequest;
import com.enruta.dto.ShipmentResponse;
import com.enruta.dto.UpdateCourierRequest;
import com.enruta.service.CourierService;
import com.enruta.service.ShipmentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de repartidores. No se eliminan: se desactivan, para conservar su historial. */
@RestController
@RequestMapping("/api/couriers")
public class CourierController {

    private final CourierService courierService;
    private final ShipmentService shipmentService;

    public CourierController(CourierService courierService, ShipmentService shipmentService) {
        this.courierService = courierService;
        this.shipmentService = shipmentService;
    }

    @PostMapping
    public ResponseEntity<CourierResponse> create(@Valid @RequestBody CreateCourierRequest request) {
        CourierResponse created = courierService.create(request);
        return ResponseEntity.created(URI.create("/api/couriers/" + created.id())).body(created);
    }

    @GetMapping
    public List<CourierResponse> findAll() {
        return courierService.findAll();
    }

    @GetMapping("/{id}")
    public CourierResponse findById(@PathVariable Long id) {
        return courierService.findById(id);
    }

    @PutMapping("/{id}")
    public CourierResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCourierRequest request) {
        return courierService.update(id, request);
    }

    @GetMapping("/{id}/shipments")
    public PagedModel<ShipmentResponse> findShipments(@PathVariable Long id,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(shipmentService.findByCourier(id, pageable));
    }
}
