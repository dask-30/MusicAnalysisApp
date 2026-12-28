package org.example.backend.utils.security;

import org.example.backend.user.model.User;
import org.example.backend.user.model.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

public final class Ownership {

    private Ownership() {}

    public static User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public static void checkOwnership(Long ownerId) {
        User currentUser = getCurrentUser();

        if (currentUser.getUserRole() == UserRole.ADMIN) {
            return;
        }

        if (!currentUser.getId().equals(ownerId)) {
            throw new AccessDeniedException("You are not allowed to manage this resource");
        }
    }
}
