package com.parking.parkinglot.ejb;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A. Unit test - PasswordBean has no dependencies, so it is simply instantiated with "new".
 */
class PasswordBeanTest {

    @Test
    void convertToSha256_admin_matchesTheHashStoredInTheDatabase() {
        // arrange
        PasswordBean passwordBean = new PasswordBean();

        // act
        String hash = passwordBean.convertToSha256("admin");

        // assert - this is the value the lab asks to store for the admin user (lab 8)
        assertEquals("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", hash);
    }

    @Test
    void convertToSha256_emptyString_returnsTheKnownSha256OfEmptyInput() {
        PasswordBean passwordBean = new PasswordBean();

        String hash = passwordBean.convertToSha256("");

        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", hash);
    }

    @Test
    void convertToSha256_alwaysReturns64LowercaseHexCharacters() {
        PasswordBean passwordBean = new PasswordBean();

        String hash = passwordBean.convertToSha256("a");

        assertEquals(64, hash.length());
        assertTrue(hash.matches("[0-9a-f]{64}"), "hash should be lowercase hex: " + hash);
    }

    @Test
    void convertToSha256_differentPasswords_produceDifferentHashes() {
        PasswordBean passwordBean = new PasswordBean();

        assertNotEquals(passwordBean.convertToSha256("admin"), passwordBean.convertToSha256("Admin"));
    }
}
