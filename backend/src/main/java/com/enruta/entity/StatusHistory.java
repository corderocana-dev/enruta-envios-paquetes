package com.enruta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/** Un cambio de estado de un envío. No tiene setters: el historial no se modifica. */
@Entity
@Table(name = "status_history")
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false, updatable = false)
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private ShipmentStatus status;

    /** Solo tiene valor cuando el estado es INCIDENCIA. */
    @Enumerated(EnumType.STRING)
    @Column(updatable = false, length = 30)
    private IncidentType incidentType;

    @Column(updatable = false, length = 500)
    private String comment;

    /** Quién hizo el cambio; {@code null} si fue automático. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_id", updatable = false)
    private User changedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant changedAt;

    protected StatusHistory() {
    }

    public StatusHistory(Shipment shipment, ShipmentStatus status, IncidentType incidentType,
                         String comment, User changedBy) {
        this.shipment = shipment;
        this.status = status;
        this.incidentType = incidentType;
        this.comment = comment;
        this.changedBy = changedBy;
    }

    public Long getId() {
        return id;
    }

    public Shipment getShipment() {
        return shipment;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public IncidentType getIncidentType() {
        return incidentType;
    }

    public String getComment() {
        return comment;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public Instant getChangedAt() {
        return changedAt;
    }
}
