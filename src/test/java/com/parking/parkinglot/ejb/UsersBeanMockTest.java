package com.parking.parkinglot.ejb;

import com.parking.parkinglot.entities.User;
import com.parking.parkinglot.entities.UserGroup;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * B. Test with a mocked dependency - UsersBean depends on PasswordBean. The PasswordBean is replaced by a
 * Mockito mock (@Mock), so this test checks only that UsersBean stores whatever hash PasswordBean returns,
 * and that it creates one usergroup row per requested group.
 */
@ExtendWith(CdiTestJunitExtension.class)
@ExtendWith(MockitoExtension.class)
class UsersBeanMockTest {

    @Mock
    PasswordBean passwordBean;

    @Inject
    UsersBean usersBean;

    @Inject
    EntityManager entityManager;

    @Test
    void createUser_storesTheHashReturnedByPasswordBean_andAssignsGroups() {
        // arrange
        when(passwordBean.convertToSha256("secret")).thenReturn("fake-hash");

        // act
        usersBean.createUser("mockeduser", "mocked@test.com", "secret", List.of("READ_CARS", "WRITE_CARS"));

        // assert
        verify(passwordBean).convertToSha256("secret");

        User saved = entityManager
                .createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", "mockeduser")
                .getSingleResult();
        assertEquals("mocked@test.com", saved.getEmail());
        assertEquals("fake-hash", saved.getPassword());

        List<String> groups = entityManager
                .createQuery("SELECT g FROM UserGroup g WHERE g.username = :username ORDER BY g.userGroup", UserGroup.class)
                .setParameter("username", "mockeduser")
                .getResultList()
                .stream()
                .map(UserGroup::getUserGroup)
                .toList();
        assertEquals(List.of("READ_CARS", "WRITE_CARS"), groups);
    }
}
