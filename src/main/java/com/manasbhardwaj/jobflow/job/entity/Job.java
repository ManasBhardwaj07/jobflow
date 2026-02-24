package com.manasbhardwaj.jobflow.job.entity;

import com.manasbhardwaj.jobflow.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "handler_key", nullable = false, length = 100)
    private String handlerKey;

    @Column(columnDefinition = "json")
    private String payload;

    @Column(nullable = false)
    private Boolean enabled = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Job() {
        // JPA only
    }

    public Job(String name, String handlerKey, String payload, User createdBy) {
        this.name = name;
        this.handlerKey = handlerKey;
        this.payload = payload;
        this.createdBy = createdBy;
        this.enabled = true;
        this.createdAt = Instant.now();
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getHandlerKey() {
        return handlerKey;
    }

    public String getPayload() {
        return payload;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    // --- Setters (only for mutable fields) ---

    public void setName(String name) {
        this.name = name;
    }

    public void setHandlerKey(String handlerKey) {
        this.handlerKey = handlerKey;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
