package com.artgallery.util;

import com.artgallery.model.User;
import com.artgallery.model.Artwork;

public final class UserSession {

    private static User currentUser;
    private static Artwork selectedArtwork;

    private UserSession() {
        // Utility class
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
        selectedArtwork = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void setSelectedArtwork(Artwork artwork) {
        selectedArtwork = artwork;
    }

    public static Artwork getSelectedArtwork() {
        return selectedArtwork;
    }

    public static void clear() {
        currentUser = null;
        selectedArtwork = null;
    }
}
