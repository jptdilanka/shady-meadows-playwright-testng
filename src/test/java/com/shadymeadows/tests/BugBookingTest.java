package com.shadymeadows.tests;

import com.shadymeadows.base.BaseTest;
import com.shadymeadows.pages.BookingPage;
import com.shadymeadows.pages.HomePage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class BugBookingTest extends BaseTest {

    @Test(groups = "bug", description = "BUG-012: Short names such as 'Na Li' are accepted")
    public void shortNamesAreAccepted() {
        BookingPage booking = new HomePage(page).open().clickBookThisRoom();
        booking.selectRandomDate();
        booking.clickReserve();   // opens the guest form
        booking.fillGuestDetails("Na", "Li", "na.li@example.com", "07712345678901");
        booking.clickReserve();   // submit

        String confirmation = booking.tryGetConfirmationMessage();
        assertNotNull(confirmation,
                "BUG-012 reproduced: short names were rejected. Page said: " + booking.tryGetErrorMessage());
    }

    @Test(groups = "bug", description = "BUG-014: Booking error messages start with a capital letter")
    public void bookingErrorsStartWithCapital() {
        BookingPage booking = new HomePage(page).open().clickBookThisRoom();
        booking.selectRandomDate();
        booking.clickReserve();   // opens the guest form
        booking.clickReserve();   // submit with everything empty

        for (String line : booking.getErrorMessage().split("\\R")) {
            String text = line.trim();
            if (text.isEmpty()) continue;
            assertTrue(Character.isUpperCase(text.charAt(0)),
                    "BUG-014 reproduced: booking error starts with lower case: '" + text + "'");
        }
    }
}