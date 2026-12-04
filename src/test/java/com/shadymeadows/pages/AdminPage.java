package com.shadymeadows.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.AriaRole;
import com.shadymeadows.config.Config;
import com.microsoft.playwright.options.WaitForSelectorState;

/** Page Object for the admin login and the room management screen. */
public class AdminPage {

    private final Page page;

    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator logoutLink;

    private final Locator roomNameInput;
    private final Locator typeSelect;
    private final Locator accessibleSelect;
    private final Locator priceInput;
    private final Locator createRoomButton;
    private final Locator errorAlert;

    public AdminPage(Page page) {
        this.page = page;
        this.usernameInput = page.locator("#username");
        this.passwordInput = page.locator("#password");
        this.loginButton = page.locator("#doLogin");
        this.logoutLink = page.getByText("Logout").first();

        this.roomNameInput = page.locator("#roomName");
        this.typeSelect = page.locator("#type");
        this.accessibleSelect = page.locator("#accessible");
        this.priceInput = page.locator("#roomPrice");
        this.createRoomButton = page.locator("#createRoom");
        this.errorAlert = page.locator(".alert.alert-danger");
    }

    /** Opens the home page and follows the "Admin" link, so it works whatever the URL format is. */
    public AdminPage open() {
        page.navigate(Config.BASE_URL);
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Admin")).first().click();
        usernameInput.waitFor();
        return this;
    }

    public void login(String username, String password) {
        usernameInput.fill(username);
        passwordInput.fill(password);
        loginButton.click();
    }

    public boolean isLoggedIn() {
        try {
            usernameInput.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.HIDDEN)
                    .setTimeout(5_000));
            return true;   // login form is gone -> logged in
        } catch (PlaywrightException e) {
            return false;  // login form still showing -> not logged in
        }
    }

    public void createRoom(String roomName, String type, boolean accessible, String price) {
        roomNameInput.fill(roomName);
        typeSelect.selectOption(type);
        accessibleSelect.selectOption(String.valueOf(accessible));
        priceInput.fill(price);
        createRoomButton.click();
    }

    public void clickCreateRoom() {
        createRoomButton.click();
    }

    public boolean isRoomListed(String roomName) {
        Locator room = page.getByText(roomName, new Page.GetByTextOptions().setExact(true)).first();
        try {
            room.waitFor(new Locator.WaitForOptions().setTimeout(8_000));
            return true;
        } catch (PlaywrightException e) {
            return false;
        }
    }

    public String getErrorMessage() {
        Locator error = errorAlert.first();
        error.waitFor();
        return error.innerText();
    }
}
