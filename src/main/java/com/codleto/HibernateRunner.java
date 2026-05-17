package com.codleto;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

// В веб-приложении класс с методом public static void main(String[] args) не является точкой входа в приложение,
    // а также HibernateRunner не выполняет никакой полезной работы, поэтому его нужно удалить.

public class HibernateRunner {
    public static void main(String[] args) {

        Configuration configuration = new Configuration();
        configuration.configure();


        SessionFactory sessionFactory = configuration.buildSessionFactory();
        Transaction session = sessionFactory.getCurrentSession().beginTransaction();

            session.commit();


    }
}