package com.codleto.model;

import com.codleto.entity.Match;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public class MatchesPage {

    private final List<Match> matches;
    private final int currentPage;
    private final int totalPages;
    private final String filterByName;

}
