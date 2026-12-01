package service;

import datastructures.CustomLinkedList;

/**
 * Provides backward-compatible access to the single shared CustomLinkedList
 * managed by SalonService.
 */
public final class AppointmentService {

    private AppointmentService() {
    }

    /**
     * Returns the single shared CustomLinkedList instance.
     *
     * @return shared CustomLinkedList of appointments
     */
    public static CustomLinkedList getSharedList() {
        return SalonService.getSharedList();
    }
}
