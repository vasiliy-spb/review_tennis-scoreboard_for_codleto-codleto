package com.codleto.util;

import com.codleto.entity.Match;
import com.codleto.entity.Player;
import com.codleto.exсeption.DataBaseException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    // TODO: В текущей реализации отсутствует метод для закрытия `SessionFactory` при остановке приложения.
        // `SessionFactory` владеет важными ресурсами, включая пул соединений с базой данных.
        // Если эти ресурсы не освободить корректно, это может привести к утечкам памяти и проблемам с подключением к БД,
        // особенно в окружениях, которые не управляют жизненным циклом приложения автоматически.
        //
        // Стоит добавить статический метод `shutdown()` (покажу в примере к следующему пункту),
        // который будет закрывать `SessionFactory` и вызывать его при завершении работы приложения (например, в `contextDestroyed` для `ServletContextListener`).
        // Такой подход гарантирует, что все ресурсы, удерживаемые Hibernate, будут освобождены при остановке приложения
        // и предотвращает потенциальные утечки и ошибки, связанные с "висячими" соединениями.

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    // Лучше сделать этот метод private
    public static SessionFactory buildSessionFactory() {
        try {
            return new Configuration().configure()
                    .addAnnotatedClass(Player.class)
                    .addAnnotatedClass(Match.class)
                    .buildSessionFactory();
        } catch (Exception e) {

            // Текст сообщения в исключениях принято писать на английском языке
            throw new DataBaseException("Ошибка создания SessionFactory", e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }
}
