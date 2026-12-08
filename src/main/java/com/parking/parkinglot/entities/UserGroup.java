package com.parking.parkinglot.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "usergroups")
public class UserGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    // Matches the "Group Table User Name Column" of the jdbcRealmParkingLot security realm
    @Column(name = "username", nullable = false, length = 100)
    private String username;

    // Matches the "Group Name Column" of the jdbcRealmParkingLot security realm
    @Column(name = "usergroup", nullable = false, length = 100)
    private String userGroup;

    public UserGroup() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserGroup() {
        return userGroup;
    }

    public void setUserGroup(String userGroup) {
        this.userGroup = userGroup;
    }
}
