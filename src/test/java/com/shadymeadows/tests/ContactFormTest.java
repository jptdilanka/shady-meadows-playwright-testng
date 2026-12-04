package com.shadymeadows.tests;

import com.shadymeadows.base.BaseTest;
import com.shadymeadows.pages.HomePage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ContactFormTest extends BaseTest {

    private static final String VALID_NAME = "Thanuji Perera";
    private static final String VALID_EMAIL = "thanuji@example.com";
    private static final String VALID_PHONE = "07712345678901";
    private static final String VALID_SUBJECT = "Room availability enquiry";
    private static final String VALID_MESSAGE = "I would like to know about room availability next month.";

    @Test(description = "TC-C01: Contact form submits with valid data")
    public void submitWithValidData() {
        HomePage home = new HomePage(page).open();
        home.fillContactForm(VALID_NAME, VALID_EMAIL, VALID_PHONE, VALID_SUBJECT, VALID_MESSAGE);
        home.submitContactForm();

        String message = home.getSuccessMessage();
        assertTrue(message.contains("Thanks for getting in touch"),
                "Unexpected confirmation text: " + message);
    }

    @Test(description = "TC-C02: Empty contact form shows validation errors")
    public void submitEmptyFormShowsErrors() {
        HomePage home = new HomePage(page).open();
        home.submitContactForm();

        String errors = home.getErrorMessage();
        assertFalse(errors.isBlank(), "Expected validation errors but the box was empty");
    }

    @DataProvider(name = "invalidInputs")
    public Object[][] invalidInputs() {
        // scenario, name, email, phone, subject, message, keyword expected in the error text
        return new Object[][]{
                {"invalid email", VALID_NAME, "not-an-email", VALID_PHONE, VALID_SUBJECT, VALID_MESSAGE, "email"},
                {"short phone",   VALID_NAME, VALID_EMAIL,    "123",       VALID_SUBJECT, VALID_MESSAGE, "phone"},
                {"short subject", VALID_NAME, VALID_EMAIL,    VALID_PHONE, "Hi",          VALID_MESSAGE, "subject"},
                {"short message", VALID_NAME, VALID_EMAIL,    VALID_PHONE, VALID_SUBJECT, "Too short",   "message"},
        };
    }

    @Test(dataProvider = "invalidInputs", description = "TC-C03: Invalid field values are rejected")
    public void invalidInputIsRejected(String scenario, String name, String email, String phone,
                                       String subject, String message, String keyword) {
        HomePage home = new HomePage(page).open();
        home.fillContactForm(name, email, phone, subject, message);
        home.submitContactForm();

        String errors = home.getErrorMessage().toLowerCase();
        assertTrue(errors.contains(keyword),
                "Scenario '" + scenario + "': expected error to mention '" + keyword + "' but was: " + errors);
    }
}
