package com.sniper.notification.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProcessedEventTrackerTest {

    private ProcessedEventTracker eventTracker;

    @BeforeEach
    void setUp() {
        eventTracker = new ProcessedEventTracker();
    }

    @Test
    void newEventShouldReturnTrue() {
        assertTrue(eventTracker.isNewEvent("event-101"));
    }

    @Test
    void duplicateEventShouldReturnFalse() {
        assertTrue(eventTracker.isNewEvent("event-101"));
        assertFalse(eventTracker.isNewEvent("event-101"));
    }

    @Test
    void nullEventIdShouldReturnFalse() {
        assertFalse(eventTracker.isNewEvent(null));
    }

    @Test
    void blankEventIdShouldReturnFalse() {
        assertFalse(eventTracker.isNewEvent(" "));
    }

    @Test
    void newDeliveryShouldReturnTrue() {
        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));
    }

    @Test
    void duplicateDeliveryShouldReturnFalse() {
        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));

        assertFalse(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));
    }

    @Test
    void differentUsersShouldHaveIndependentDeliveries() {
        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));

        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-2", "EMAIL"));
    }

    @Test
    void differentChannelsShouldHaveIndependentDeliveries() {
        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));

        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "TELEGRAM"));
    }

    @Test
    void failedDeliveryShouldAllowRetry() {
        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));

        eventTracker.markDeliveryFailed(
                "event-101", "user-1", "EMAIL");

        assertTrue(eventTracker.isNewDelivery(
                "event-101", "user-1", "EMAIL"));
    }

    @Test
    void invalidDeliveryDetailsShouldReturnFalse() {
        assertFalse(eventTracker.isNewDelivery(
                null, "user-1", "EMAIL"));

        assertFalse(eventTracker.isNewDelivery(
                "event-101", null, "EMAIL"));

        assertFalse(eventTracker.isNewDelivery(
                "event-101", "user-1", null));

        assertFalse(eventTracker.isNewDelivery(
                " ", "user-1", "EMAIL"));
    }
}
