package com.rebootchan.service;

import com.rebootchan.config.AppProperties;
import com.rebootchan.domain.AccountRole;
import com.rebootchan.domain.Actor;
import com.rebootchan.domain.UserAccount;
import com.rebootchan.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    public AccountService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder, AppProperties appProperties) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.appProperties = appProperties;
    }

    public boolean canRegister(Actor actor) {
        return actor.getAcceptedPostCount() >= appProperties.getAccountPostThreshold()
            && !userAccountRepository.existsByActor(actor);
    }

    public int remainingPosts(Actor actor) {
        return Math.max(0, appProperties.getAccountPostThreshold() - actor.getAcceptedPostCount());
    }

    @Transactional
    public UserAccount register(Actor actor, String username, String password) {
        if (!canRegister(actor)) {
            throw new IllegalStateException("Accounts unlock after enough accepted posts from this anonymous identity.");
        }
        String cleanUsername = username == null ? "" : username.trim().toLowerCase();
        if (!cleanUsername.matches("[a-z0-9_]{3,24}")) {
            throw new IllegalArgumentException("Usernames must be 3-24 characters using lowercase letters, numbers, or underscores.");
        }
        if (password == null || password.length() < 10) {
            throw new IllegalArgumentException("Password must be at least 10 characters.");
        }
        if (userAccountRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        UserAccount account = new UserAccount();
        account.setUsername(cleanUsername);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRole(AccountRole.USER);
        account.setActor(actor);
        return userAccountRepository.save(account);
    }
}
