package util;

import model.Userdata;

/** Remembers who is logged in. Logout clears it. */
public class Session {

    private static Userdata currentUser;

    public static void login(Userdata user) {
        currentUser = user;
    }

    public static Userdata getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
    }
}