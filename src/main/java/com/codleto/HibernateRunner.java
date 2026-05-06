package com.codleto;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateRunner {
    public static void main(String[] args) {

        Configuration configuration = new Configuration();
        configuration.configure();


        SessionFactory sessionFactory = configuration.buildSessionFactory();
        Transaction session = sessionFactory.getCurrentSession().beginTransaction();

            session.commit();


    }
}