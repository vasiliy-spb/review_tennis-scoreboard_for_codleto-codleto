package com.codleto.service;

import com.codleto.dao.PlayerRepository;
import com.codleto.entity.Player;
import com.codleto.exсeption.BadRequestException;
import com.codleto.exсeption.InternalServerException;
import com.codleto.model.MatchScore;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class NewMatchService {

    private final PlayerRepository playerRepository;
    private final OngoingMatchesService ongoingMatchesService;
    private final SessionFactory sessionFactory;

    public UUID createMatch(String player1Name, String player2Name) {

        Transaction tx = null;

        try {
            tx = sessionFactory.getCurrentSession().beginTransaction();

            checkName(player1Name);
            checkName(player2Name);

            String correctionNamePlayer1 = normalizeName(player1Name);
            String correctionNamePlayer2 = normalizeName(player2Name);

            if (correctionNamePlayer1.equals(correctionNamePlayer2)) {
                throw new BadRequestException("Игрок не может играть сам с собой");
            }

            Player player1 = getOrCreate(correctionNamePlayer1);
            Player player2 = getOrCreate(correctionNamePlayer2);

            MatchScore match = new MatchScore(player1, player2);

            tx.commit();

            return ongoingMatchesService.add(match);

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new InternalServerException("Ошибка при работе с базой данных", e);
        }
    }

    private void checkName(String name){

        if(name == null || name.trim().isEmpty()){
            throw new BadRequestException("Имя не должно быть пустым");
        }

        if(!name.matches("[a-zA-Zа-яА-Я\\- ]+")){
            throw new BadRequestException("Имя должно содержать только буквы");
        }
    }

    private String normalizeName(String name) {

        if (name == null || name.isBlank()){
            return name;
        }

        name = name.trim().toLowerCase();

        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private Player getOrCreate (String name){
        Optional<Player> byName = playerRepository.findByName(name);

        if (byName.isPresent()) {
            return byName.get();
        }

        return playerRepository.save(new Player(name));
    }
}
