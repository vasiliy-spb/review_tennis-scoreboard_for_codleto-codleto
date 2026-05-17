package com.codleto.dao;

import com.codleto.entity.Player;
import org.hibernate.SessionFactory;

import java.util.Optional;

public class PlayerRepository extends BaseRepository<Player, Long> {

    public PlayerRepository(SessionFactory sessionFactory) {
        super(sessionFactory, Player.class);
    }

    // Ключевые слова в тексте HQL-запроса (`from`, `where`) написаны в нижнем регистре.
        // Хотя это и не влияет на работоспособность, написание ключевых слов SQL/HQL в верхнем регистре (`UPPERCASE`) является общепринятым стандартом.
        // Это значительно улучшает читаемость запросов, так как визуально отделяет синтаксические конструкции языка от имён сущностей и полей.

    // Текст HQL запроса удобнее читать, когда он логично разбит на строки, даже если он короткий.
        // Для визуального разделения запросов на строки лучше использовать текстовые блоки

    // Лучше вынести текст HQL запроса в `private static final` константу и дать ей понятное имя.

    // Название параметра "name" тоже лучше вынести в именованную константу

    // TODO: Тело метода стоит обернуть в try-catch и отлавливать HibernateException или PersistenceException.
        // Слой DAO должен перехватывать специфичные для технологии исключения (например, `HibernateException`)
        // и оборачивать их в свои, более общие исключения слоя доступа к данным (например, `DataBaseException`).
        // Это скрывает детали реализации от верхних слоёв и делает их независимыми от деталей реализации DAO.

    public Optional<Player> findByName(String name){
        return Optional.ofNullable(getSession()
                .createQuery("from Player where name = :name", Player.class)
                .setParameter("name", name)
                .uniqueResult() // можно использовать .uniqueResultOptional() — он сразу возвращает Optional
        );
    }
}
