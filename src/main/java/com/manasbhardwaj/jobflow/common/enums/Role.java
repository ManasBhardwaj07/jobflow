package com.manasbhardwaj.jobflow.common.enums;

/**
 * Application roles. Stored as VARCHAR in the database,
 * mapped via {@code @Enumerated(EnumType.STRING)} on entities.
 */
public enum Role {
    USER,
    ADMIN
}
