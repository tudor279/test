package org.example.services;

import org.example.model.GameConfig;
import org.example.persistence.GameConfigRepository;

import java.util.Arrays;
import java.util.stream.Collectors;
public class ConfigService {

    public static final int POSITION_COUNT = 5;

    private final GameConfigRepository gameConfigRepository;

    public ConfigService(GameConfigRepository gameConfigRepository) {
        this.gameConfigRepository = gameConfigRepository;
    }

    public GameConfig addConfiguration(int n, String values) throws AppException {

        validateConfiguration(n, values);
        String normalized = normalizeValues(parseValues(values));

        return gameConfigRepository.save(new GameConfig(n, normalized));
    }



    public GameConfig updateConfiguration(long id , int n , String values) throws AppException {
        GameConfig config = gameConfigRepository.findById(id)
                .orElseThrow(() -> new AppException("Configuratia nu exista: id=" + id));
        validateConfiguration(n, values);
        String normalized = normalizeValues(parseValues(values));
        config.setN(n);
        config.setValuesText(normalized);
        return gameConfigRepository.update(config);
    }

    public void deleteConfiguration(long id) throws AppException {
        if (gameConfigRepository.findById(id).isEmpty()) {
            throw new AppException("Configuratia nu exista: id=" + id);
        }
        gameConfigRepository.deleteById(id);
    }

    private void validateConfiguration(int n , String values) throws AppException {
        if (n != POSITION_COUNT) {
            throw new AppException("Configuratia trebuie sa aiba exact " + POSITION_COUNT + " pozitii.");
        }
        int[] parsed = parseValues(values);
        if (parsed.length != POSITION_COUNT) {
            throw new AppException("Trebuie furnizate exact " + POSITION_COUNT + " valori numerice.");
        }
        for (int value : parsed) {
            if (value <= 0) {
                throw new AppException("Valorile trebuie sa fie numere pozitive.");
            }
        }
    }

    private String normalizeValues(int[] parsed) {
        return Arrays.stream(parsed)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));
    }

    public static int[] parseValues(String valuesText) throws AppException {
        if (valuesText == null || valuesText.isBlank()) {
            throw new AppException("Valorile configuratiei sunt obligatorii.");
        }
        String[] parts = valuesText.split(",");
        int[] result = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                result[i] = Integer.parseInt(parts[i].trim());
            }
        } catch (NumberFormatException e) {
            throw new AppException("Valorile trebuie sa fie numere intregi separate prin virgula.");
        }
        return result;
    }
}
