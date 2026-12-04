package com.shadymeadows.tests;

import com.shadymeadows.base.BaseTest;
import com.shadymeadows.config.Config;
import com.shadymeadows.pages.AdminPage;
import org.testng.annotations.Test;

import java.util.concurrent.ThreadLocalRandom;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class AdminTest extends BaseTest {

    @Test(description = "TC-A01: Admin can log in with valid credentials")
    public void loginWithValidCredentials() {
        AdminPage admin = new AdminPage(page).open();
        admin.login(Config.ADMIN_USER, Config.ADMIN_PASSWORD);

        assertTrue(admin.isLoggedIn(), "Logout link not found - login did not succeed");
    }

    @Test(description = "TC-A02: Login fails with wrong password")
    public void loginWithInvalidCredentials() {
        AdminPage admin = new AdminPage(page).open();
        admin.login(Config.ADMIN_USER, "wrong-password");

        assertFalse(admin.isLoggedIn(), "Login should have failed but Logout link is visible");
    }

    @Test(description = "TC-A03: Admin can create a room")
    public void adminCanCreateRoom() {
        AdminPage admin = new AdminPage(page).open();
        admin.login(Config.ADMIN_USER, Config.ADMIN_PASSWORD);
        assertTrue(admin.isLoggedIn(), "Precondition failed: could not log in");

        String roomName = String.valueOf(ThreadLocalRandom.current().nextInt(1000, 9999));
        admin.createRoom(roomName, "Double", true, "150");

        assertTrue(admin.isRoomListed(roomName), "Room " + roomName + " not found in the room list");
    }

    @Test(description = "TC-A04: Creating a room with no details shows errors")
    public void createRoomWithoutDetailsShowsErrors() {
        AdminPage admin = new AdminPage(page).open();
        admin.login(Config.ADMIN_USER, Config.ADMIN_PASSWORD);
        assertTrue(admin.isLoggedIn(), "Precondition failed: could not log in");

        admin.clickCreateRoom();

        assertFalse(admin.getErrorMessage().isBlank(), "Expected validation errors");
    }
}
