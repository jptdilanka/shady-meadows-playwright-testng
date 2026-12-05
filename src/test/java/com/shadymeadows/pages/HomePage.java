package com.shadymeadows.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.shadymeadows.config.Config;
import java.util.regex.Pattern;
import com.microsoft.playwright.PlaywrightException;

/** Page Object for the public home page: room list + contact form. */
public class HomePage {

    private final Page page;

    private final Locator nameInput;
    private final Locator emailInput;
    private final Locator phoneInput;
    private final Locator subjectInput;
    private final Locator messageInput;
    private final Locator submitButton;
    private final Locator errorAlert;

    public HomePage(Page page) {
        this.page = page;
        this.nameInput = page.locator("#name");
        this.emailInput = page.locator("#email");
        this.phoneInput = page.locator("#phone");
        this.subjectInput = page.locator("#subject");
        this.messageInput = page.locator("#description");
        this.submitButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Submit").setExact(true));
        this.errorAlert = page.locator(".alert.alert-danger");
    }

    public HomePage open() {
        page.navigate(Config.BASE_URL);
        nameInput.waitFor(); // the page is rendered by JavaScript, so wait for the form
        return this;
    }

    // ----- Contact form -----

    public void fillContactForm(String name, String email, String phone, String subject, String message) {
        nameInput.fill(name);
        emailInput.fill(email);
        phoneInput.fill(phone);
        subjectInput.fill(subject);
        messageInput.fill(message);
    }

    public void submitContactForm() {
        submitButton.click();
    }

    /** Waits for the "Thanks for getting in touch" confirmation and returns its text. */
    public String getSuccessMessage() {
        Locator success = page.getByText("Thanks for getting in touch").first();
        success.waitFor();
        return success.innerText();
    }

    /** Waits for the red validation box and returns all of its text. */
    public String getErrorMessage() {
        Locator error = errorAlert.first();
        error.waitFor();
        return error.innerText();
    }

    // ----- Rooms -----

    public BookingPage clickBookThisRoom() {
        page.locator("div")
                .filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^\u00A3\\d+ per night\\s*Book now$")))
                .getByRole(AriaRole.LINK)
                .first()
                .click();
        return new BookingPage(page);
    }
    public boolean isErrorDisplayed(int timeoutMs) {
        try {
            errorAlert.first().waitFor(new Locator.WaitForOptions().setTimeout(timeoutMs));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    public boolean isSuccessDisplayed(int timeoutMs) {
        try {
            page.getByText("Thanks for getting in touch").first()
                    .waitFor(new Locator.WaitForOptions().setTimeout(timeoutMs));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    /** Each non-empty line of the red validation box, trimmed. */
    public java.util.List<String> getErrorLines() {
        String text = getErrorMessage();
        return java.util.Arrays.stream(text.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    /** Text of the whole confirmation block (the parent of the "Thanks..." heading). */
    public String getConfirmationBlockText() {
        Locator thanks = page.getByText("Thanks for getting in touch").first();
        thanks.waitFor();
        return thanks.locator("xpath=..").innerText();
    }

    public String getBodyText() {
        return page.locator("body").innerText();
    }
}
