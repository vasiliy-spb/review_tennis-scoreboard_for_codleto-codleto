package com.codleto.service;

import com.codleto.model.MatchScore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OngoingMatchesService {

    // TODO: Нет интерфейса для этого класса. (см. файл "service.md" в этом же пакете)

    // Реализация этого класса как синглтона создаёт жёсткую связь между OngoingMatchesService и классами,
        // которые его используют. Это затрудняет тестирование (нельзя подменить сервис мок-объектом) и делает систему менее гибкой.
        // Более предпочтительный вариант — использовать внедрение зависимостей (Dependency Injection), чтобы избежать подобных проблем.

    private static final OngoingMatchesService INSTANCE = new OngoingMatchesService();

    // TODO: Веб-приложения по своей природе являются многопоточными.
            // Поэтому стоит использовать потокобезопасную реализацию `Map`, специально предназначенную для многопоточной среды.
            // Лучшим выбором здесь является `java.util.concurrent.ConcurrentHashMap`.
    private final Map<UUID, MatchScore> matches = new HashMap<>();

    private OngoingMatchesService(){}

    public MatchScore getMatches(UUID uuid) {
        return matches.get(uuid);
    }

    public static OngoingMatchesService getInstance(){
        return INSTANCE;
    }

    public UUID add(MatchScore match){
        UUID uuid = UUID.randomUUID();
        matches.put(uuid, match);
        return uuid;
    }

    public void remove(UUID uuid){
        matches.remove(uuid);
    }
}
