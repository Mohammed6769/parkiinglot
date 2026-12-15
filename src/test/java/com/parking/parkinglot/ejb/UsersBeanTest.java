package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.UserDto;
import de.hilling.junit.cdi.CdiTestJunitExtension;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * C. Integration test - UsersBean runs inside a simulated CDI container, with the real PasswordBean and an
 * EntityManager connected to the in-memory H2 database (see PersistenceSetup).
 * The H2 database is shared by all tests of the run, so every test uses its own usernames.
 */
@ExtendWith(CdiTestJunitExtension.class)
class UsersBeanTest {

    @Inject
    UsersBean usersBean;

    @Test
    void createUser_thenFindAllUsers_containsTheNewUser() {
        usersBean.createUser("alice", "alice@test.com", "alice123", List.of("READ_CARS"));

        List<UserDto> users = usersBean.findAllUsers();

        UserDto alice = users.stream().filter(u -> u.getUsername().equals("alice")).findFirst().orElseThrow();
        assertEquals("alice@test.com", alice.getEmail());
    }

    @Test
    void usernameExists_andEmailExists() {
        usersBean.createUser("bob", "bob@test.com", "bob12345", List.of());

        assertTrue(usersBean.usernameExists("bob"));
        assertTrue(usersBean.emailExists("bob@test.com"));
        assertFalse(usersBean.usernameExists("nobody"));
        assertFalse(usersBean.emailExists("nobody@test.com"));
    }

    @Test
    void findUsernamesByUserIds_returnsOnlyTheRequestedUsers() {
        usersBean.createUser("carol", "carol@test.com", "carol123", List.of());
        usersBean.createUser("dave", "dave@test.com", "dave1234", List.of());
        Long carolId = idOf("carol");
        Long daveId = idOf("dave");

        Collection<String> onlyCarol = usersBean.findUsernamesByUserIds(List.of(carolId));
        Collection<String> both = usersBean.findUsernamesByUserIds(List.of(carolId, daveId));

        assertEquals(List.of("carol"), List.copyOf(onlyCarol));
        assertEquals(2, both.size());
        assertTrue(both.containsAll(List.of("carol", "dave")));
    }

    @Test
    void findUsernamesByUserIds_emptyOrNull_returnsEmptyList() {
        assertTrue(usersBean.findUsernamesByUserIds(List.of()).isEmpty());
        assertTrue(usersBean.findUsernamesByUserIds(null).isEmpty());
    }

    private Long idOf(String username) {
        return usersBean.findAllUsers().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElseThrow()
                .getId();
    }
}
