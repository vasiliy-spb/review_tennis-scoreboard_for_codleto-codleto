package com.codleto.dao;

import com.codleto.entity.Player;
import org.hibernate.SessionFactory;

import java.util.Optional;

public class PlayerRepository extends BaseRepository<Player, Long> {

    public PlayerRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Player.class);
    }

    public Optional<Player> findByName(String name){
        return Optional.ofNullable(getSession()
                .createQuery("from Player where name = :name", Player.class)
                .setParameter("name", name)
                .uniqueResult()
        );
    }
}
