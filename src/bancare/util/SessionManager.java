package bancare.util;

import bancare.model.Pengguna;

public class SessionManager {
    private static Pengguna currentUser = null;

    public static void setCurrentUser(Pengguna user) {
        currentUser = user;
    }

    public static Pengguna getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isAdmin() {
        return currentUser != null && "admin".equals(currentUser.getRole());
    }

    public static boolean isPetugas() {
        return currentUser != null && "petugas".equals(currentUser.getRole());
    }
}
