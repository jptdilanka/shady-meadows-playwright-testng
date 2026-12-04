package com.shadymeadows.tests;

import com.shadymeadows.base.BaseTest;
import com.shadymeadows.pages.BookingPage;
import com.shadymeadows.pages.HomePage;
import org.testng.annotations.Test;
import static org.testng.Assert.assertNotNull;
import java.util.concurrent.ThreadLocalRandom;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class BookingTest extends BaseTest {

    @Test(description = "TC-B01: Guest can reserve a room")
    public void guestCanReserveRoom() {
        String confirmation = null;

        // the demo site is shared, so a random date may already be taken: retry with a fresh date
        for (int attempt = 1; attempt <= 5 && confirmation == null; attempt++) {
            BookingPage booking = new HomePage(page).open().clickBookThisRoom();

            booking.selectRandomDate();
            booking.clickReserve();   // first click opens the guest form
            booking.fillGuestDetails("Thanuji", "Dilanka", "thanuji@example.com", "07712345678901");
            booking.clickReserve();   // second click submits

            confirmation = booking.tryGetConfirmationMessage();
        }

        assertNotNull(confirmation, "No booking confirmation after 5 attempts (dates may be taken)");
        assertTrue(confirmation.toLowerCase().matches("(?s).*booking (successful|confirmed).*"),
                "Unexpected text: " + confirmation);
    }

    @Test(description = "TC-B02: Reserving without guest details shows errors")
    public void reserveWithoutDetailsShowsErrors() {
        BookingPage booking = new HomePage(page).open().clickBookThisRoom();

        booking.selectRandomDate();
        booking.clickReserve();   // opens the form
        booking.clickReserve();   // submit with everything empty

        String errors = booking.getErrorMessage();
        assertFalse(errors.isBlank(), "Expected validation errors but the box was empty");
    }
}
