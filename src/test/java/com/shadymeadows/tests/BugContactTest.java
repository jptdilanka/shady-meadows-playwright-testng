package com.shadymeadows.tests;

import com.shadymeadows.base.BaseTest;
import com.shadymeadows.pages.HomePage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.List;

import static org.testng.Assert.*;

public class BugContactTest extends BaseTest {

    private static final String NAME = "Thanuji Perera";
    private static final String EMAIL = "thanuji@example.com";
    private static final String PHONE = "07712345678901";
    private static final String SUBJECT = "Room availability enquiry";
    private static final String MESSAGE = "I would like to know about room availability next month.";

    private HomePage submit(String name, String email, String phone, String subject, String message) {
        HomePage home = new HomePage(page).open();
        home.fillContactForm(name, email, phone, subject, message);
        home.submitContactForm();
        return home;
    }

    @DataProvider(name = "badPhones")
    public Object[][] badPhones() {
        return new Object[][]{{"abcdefghijk"}, {"!@#$%^&*()_+"}, {"0771-ABC-45678"}};
    }

    @Test(dataProvider = "badPhones", groups = "bug",
            description = "BUG-007: Phone field rejects letters and special characters")
    public void phoneRejectsInvalidCharacters(String phone) {
        HomePage home = submit(NAME, EMAIL, phone, SUBJECT, MESSAGE);
        assertTrue(home.isErrorDisplayed(5000),
                "BUG-007 reproduced: phone '" + phone + "' was accepted");
    }

    @DataProvider(name = "shortPhones")
    public Object[][] shortPhones() {
        return new Object[][]{{"0771234567"}, {"5551234"}};   // 10 digits and 7 digits
    }

    @Test(dataProvider = "shortPhones", groups = "bug",
            description = "BUG-008: Legitimate short phone numbers are accepted")
    public void shortPhoneIsAccepted(String phone) {
        HomePage home = submit(NAME, EMAIL, phone, SUBJECT, MESSAGE);
        assertTrue(home.isSuccessDisplayed(8000),
                "BUG-008 reproduced: valid short phone '" + phone + "' was rejected");
    }

    @Test(groups = "bug", description = "BUG-009: A short but meaningful message is accepted")
    public void shortMessageIsAccepted() {
        HomePage home = submit(NAME, EMAIL, PHONE, SUBJECT, "Need a room.");   // 12 characters
        assertTrue(home.isSuccessDisplayed(8000),
                "BUG-009 reproduced: 12-character message was rejected");
    }

    @Test(groups = "bug", description = "BUG-010: Each empty field shows one error message only")
    public void emptyFieldsShowOneMessageEach() {
        HomePage home = new HomePage(page).open();
        home.submitContactForm();
        List<String> lines = home.getErrorLines();

        assertEquals(new HashSet<>(lines).size(), lines.size(),
                "BUG-010 reproduced: identical messages repeated: " + lines);
        for (String field : List.of("name", "email", "phone", "subject", "message")) {
            long count = lines.stream().filter(l -> l.toLowerCase().contains(field)).count();
            assertTrue(count <= 1,
                    "BUG-010 reproduced: " + count + " messages mention '" + field + "': " + lines);
        }
    }

    @DataProvider(name = "badEmails")
    public Object[][] badEmails() {
        return new Object[][]{{"user@gmailcom"}};
    }

    @Test(dataProvider = "badEmails", groups = "bug",
            description = "BUG-011: Email without a valid domain is rejected")
    public void invalidEmailIsRejected(String email) {
        HomePage home = submit(NAME, email, PHONE, SUBJECT, MESSAGE);
        assertTrue(home.isErrorDisplayed(5000),
                "BUG-011 reproduced: email '" + email + "' was accepted");
    }

    @Test(groups = "bug", description = "BUG-013: Error messages appear in a consistent order")
    public void errorOrderIsConsistent() {
        List<String> first = null;
        for (int attempt = 1; attempt <= 5; attempt++) {
            HomePage home = new HomePage(page).open();
            home.submitContactForm();
            List<String> lines = home.getErrorLines();
            if (first == null) {
                first = lines;
            } else {
                assertEquals(lines, first, "BUG-013 reproduced on attempt " + attempt);
            }
        }
    }

    @Test(groups = "bug", description = "BUG-024: Confirmation message is one clear line")
    public void confirmationIsSingleLine() {
        HomePage home = submit(NAME, EMAIL, PHONE, SUBJECT, MESSAGE);
        assertTrue(home.isSuccessDisplayed(8000), "Precondition failed: valid form was not accepted");

        String block = home.getConfirmationBlockText().trim();
        assertFalse(block.contains("\n"),
                "BUG-024 reproduced: confirmation spans several lines: " + block.replace("\n", " | "));
    }
}