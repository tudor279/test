package org.example.rest;

import org.example.model.GameConfig;
import org.example.model.PlayerGameHistoryDto;
import org.example.rest.dto.ConfigurationRequest;
import org.example.services.AppException;
import org.example.services.ConfigService;
import org.example.services.GameHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class GameRestController {

    private final GameHistoryService gameHistoryService;
    private final ConfigService configService;

    public GameRestController(GameHistoryService gameHistoryService, ConfigService configService) {
        this.gameHistoryService = gameHistoryService;
        this.configService = configService;
    }

    @GetMapping("/players/{alias}/games")
    public List<PlayerGameHistoryDto> getPlayerGames(@PathVariable String alias) {
        return gameHistoryService.getFinishedGamesForPlayer(alias);
    }

    @PostMapping("/configurations")
    public ResponseEntity<GameConfig> addConfiguration(@RequestBody ConfigurationRequest request)
            throws AppException {
        GameConfig config = configService.addConfiguration(request.getN(), request.getValues());
        return ResponseEntity.status(HttpStatus.CREATED).body(config);
    }

    // folosita pentru un UPDATE gen
    @PutMapping("/configurations/{id}")
    public ResponseEntity<GameConfig> updateConfiguration(@PathVariable long id,
                                                        @RequestBody ConfigurationRequest request)
            throws AppException {
        GameConfig config = configService.updateConfiguration(id, request.getN(), request.getValues());
        return ResponseEntity.ok(config);
    }

    @DeleteMapping("/configurations/{id}")
    public ResponseEntity<Void> deleteConfiguration(@PathVariable long id) throws AppException {
        configService.deleteConfiguration(id);
        return ResponseEntity.noContent().build();
    }
}
