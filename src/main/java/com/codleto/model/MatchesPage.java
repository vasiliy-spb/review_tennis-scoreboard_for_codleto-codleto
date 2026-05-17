package com.codleto.model;

import com.codleto.entity.Match;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public class MatchesPage {

    // Класс можно сделать record.

    // Класс используется как DTO для передачи данных во View, поэтому лучше переместить его в пакет 'dto'
        // и реализовать соответствующим образом.

    // Класс содержит JPA Entity (List<Match>), а его экземпляр напрямую передаются во View.
        // Прямое использование JPA Entity в слое представления (View) или DTO (Data Transfer Object) не является хорошим подходом
        // и нарушает принцип разделения ответственности между слоями приложения.
        // (см. файл "Принцип разделения ответственности (Separation of Concerns).md" в этом же пакете)
        //
        // Это создает жесткую связь между слоями и усложняет их независимое изменение или замену.
        // А также порождает проблемы с безопасностью: JPA Entity часто содержат поля, которые не должны быть напрямую доступны
        // или отображаться в UI (например, хеши паролей, служебные или конфиденциальные данные).
        //
        // Слой представления (View), который будет использовать этот DTO, не должен ничего знать о JPA-сущностях.
        // Все поля в DTO тоже должны быть DTO или примитивными/простыми типами.

    private final List<Match> matches;
    private final int currentPage;
    private final int totalPages;
    private final String filterByName;

}
