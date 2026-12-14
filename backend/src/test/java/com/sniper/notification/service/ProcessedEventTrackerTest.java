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
}
