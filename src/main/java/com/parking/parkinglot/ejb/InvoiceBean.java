package com.parking.parkinglot.ejb;

import jakarta.ejb.Stateful;
import jakarta.enterprise.context.SessionScoped;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Keeps, for the duration of the HTTP session, the ids of the users selected for invoicing.
 * The state is lost on log out (the session is invalidated).
 */
@Stateful
@SessionScoped
public class InvoiceBean implements Serializable {

    private Set<Long> userIds = new HashSet<>();

    public Set<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(Set<Long> userIds) {
        this.userIds = userIds;
    }
}
