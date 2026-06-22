package org.example.services;

import org.example.model.Player;
import org.example.persistence.PlayerRepository;

public class LoginService {

    private final PlayerRepository playerRepository;

    public LoginService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Player login(String alias) throws AppException {
        if (alias == null || alias.isBlank()) {
            throw new AppException("Aliasul este obligatoriu.");
        }
        return playerRepository.findByAlias(alias.trim())
                .orElseThrow(() -> new AppException("Jucatorul nu este inregistrat: " + alias));
    }
}
