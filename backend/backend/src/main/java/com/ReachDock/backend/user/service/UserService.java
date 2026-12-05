package com.ReachDock.backend.user.service;

import com.ReachDock.backend.user.entity.User;
import com.ReachDock.backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User findOrCreateUser(
            String googleSub,
            String email,
            String fullName,
            String picture
    ) {

        // 1. Check whether this Google account already exists
        return userRepository.findByGoogleSub(googleSub)
                .orElseGet(() -> createNewUser(
                        googleSub,
                        email,
                        fullName,
                        picture
                ));
    }

    private User createNewUser(
            String googleSub,
            String email,
            String fullName,
            String picture
    ) {

        // 2. Avoid silently linking a different Google identity
        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "This email is already associated with another account."
            );
        }

        // 3. Create a new local user
        User user = new User(
                googleSub,
                email,
                fullName,
                picture
        );

        // 4. Save user in PostgreSQL
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findByGoogleSub(String googleSub) {
        return userRepository.findByGoogleSub(googleSub)
                .orElseThrow(() ->
                        new IllegalStateException("User not found")
                );
    }
}
