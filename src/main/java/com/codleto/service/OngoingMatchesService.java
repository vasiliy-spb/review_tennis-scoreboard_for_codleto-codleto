package com.codleto.service;

import com.codleto.model.MatchScore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OngoingMatchesService {

    private static final OngoingMatchesService INSTANCE = new OngoingMatchesService();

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
