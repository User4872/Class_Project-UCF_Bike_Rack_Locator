package com.example.campus_bike_rack_locator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InputsValidatorTest {

    // ---------- cleanUsername ----------

    @Test
    public void cleanUsername_trimsAndLowercases() {
        assertEquals("jdoe", InputValidator.cleanUsername("  JDoe "));
    }

    @Test
    public void cleanUsername_null_becomesEmpty() {
        assertEquals("", InputValidator.cleanUsername(null));
    }

    // ---------- isValidUsername ----------

    @Test
    public void username_acceptsLettersDigitsDotsUnderscores() {
        assertTrue(InputValidator.isValidUsername("jdoe"));
        assertTrue(InputValidator.isValidUsername("j.doe_99"));
        assertTrue(InputValidator.isValidUsername("123"));
    }

    @Test
    public void username_lengthLimits_are3to20() {
        assertFalse(InputValidator.isValidUsername("ab"));                      // 2 chars
        assertTrue(InputValidator.isValidUsername("abc"));                      // 3 chars
        assertTrue(InputValidator.isValidUsername("a".repeat(20)));             // 20 chars
        assertFalse(InputValidator.isValidUsername("a".repeat(21)));            // 21 chars
    }

    @Test
    public void username_rejectsSpacesAndSpecialCharacters() {
        assertFalse(InputValidator.isValidUsername("jane doe"));
        assertFalse(InputValidator.isValidUsername("jdoe!"));
        assertFalse(InputValidator.isValidUsername("jdoe@ucf.edu"));
        assertFalse(InputValidator.isValidUsername("jos\u00e9"));
    }

    @Test
    public void username_rejectsEmptyAndNull() {
        assertFalse(InputValidator.isValidUsername(""));
        assertFalse(InputValidator.isValidUsername(null));
    }

    @Test
    public void username_uppercaseOnlyPassesAfterCleaning() {
        assertFalse(InputValidator.isValidUsername("JDoe"));
        assertTrue(InputValidator.isValidUsername(InputValidator.cleanUsername("JDoe")));
    }

    // ---------- isValidPassword ----------

    @Test
    public void password_needsAtLeastSixCharacters() {
        assertFalse(InputValidator.isValidPassword("12345"));
        assertTrue(InputValidator.isValidPassword("123456"));
        assertTrue(InputValidator.isValidPassword("a much longer passphrase"));
    }

    @Test
    public void password_rejectsNullAndEmpty() {
        assertFalse(InputValidator.isValidPassword(null));
        assertFalse(InputValidator.isValidPassword(""));
    }

    // ---------- isValidName ----------

    @Test
    public void name_mustNotBeBlank() {
        assertTrue(InputValidator.isValidName("Jane"));
        assertFalse(InputValidator.isValidName(""));
        assertFalse(InputValidator.isValidName("   "));
        assertFalse(InputValidator.isValidName(null));
    }

    // ---------- toEmail ----------

    @Test
    public void toEmail_cleansUsernameAndAddsHiddenDomain() {
        assertEquals("jane.doe@bikerack.example", InputValidator.toEmail(" Jane.Doe "));
    }

    @Test
    public void toEmail_sameAccountRegardlessOfCase() {
        assertEquals(InputValidator.toEmail("JDOE"), InputValidator.toEmail("jdoe"));
    }
}