package com.shadymeadows.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import com.microsoft.playwright.PlaywrightException;

/** Page Object for the booking panel that opens after clicking "Book this room". */
public class BookingPage {

    private final Page page;

    private final Locator firstnameInput;
    private final Locator lastnameInput;
    private final Locator emailInput;
    private final Locator phoneInput;
    private final Locator reserveButton;
    private final Locator errorAlert;

    public BookingPage(Page page) {
        this.page = page;
        // Class/name selectors are used because the contact form on the same page
        // also has an "Email" and "Phone" placeholder.
        this.firstnameInput = page.getByPlaceholder("Firstname");
        this.lastnameInput = page.getByPlaceholder("Lastname");
        this.emailInput = page.getByPlaceholder("Email");
        this.phoneInput = page.getByPlaceholder("Phone");
        this.reserveButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Reserve Now"));
        this.errorAlert = page.locator(".alert.alert-danger");
    }

    public void fillGuestDetails(String first, String last, String email, String phone) {
        firstnameInput.fill(first);
        lastnameInput.fill(last);
        emailInput.fill(email);
        phoneInput.fill(phone);
    }


    public int selectRandomDate() {
        int monthsAhead = ThreadLocalRandom.current().nextInt(1, 11);
        goToMonthsAhead(monthsAhead);
        Locator cells = page.locator(".rbc-month-row .rbc-day-bg:not(.rbc-off-range-bg)");
        cells.first().waitFor();
        cells.nth(ThreadLocalRandom.current().nextInt(cells.count())).click();
        return monthsAhead;
    }

    public void goToMonthsAhead(int months) {
        Locator next = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Next"));
        for (int i = 0; i < months; i++) {
            next.click();
        }
    }

    public void clickReserve() {
        reserveButton.click();
    }

    public String getConfirmationMessage() {
        Locator confirmation = page.getByText(
                Pattern.compile("Booking (Successful|Confirmed)", Pattern.CASE_INSENSITIVE)).first();
        confirmation.waitFor();
        return confirmation.innerText();
    }
    /** Returns the confirmation text, or null if it does not appear within 5 seconds. */
    public String tryGetConfirmationMessage() {
        Locator confirmation = page.getByText(
                Pattern.compile("Booking (Successful|Confirmed)", Pattern.CASE_INSENSITIVE)).first();
        try {
            confirmation.waitFor(new Locator.WaitForOptions().setTimeout(5_000));
            return confirmation.innerText();
        } catch (PlaywrightException e) {
            return null;
        }
    }

    public String getErrorMessage() {
        Locator error = errorAlert.first();
        error.waitFor();
        return error.innerText();
    }
    /** Returns the validation text if it appears within 2 seconds, otherwise null. */
    public String tryGetErrorMessage() {
        Locator error = errorAlert.first();
        try {
            error.waitFor(new Locator.WaitForOptions().setTimeout(2_000));
            return error.innerText();
        } catch (PlaywrightException e) {
            return null;
        }
    }

}
