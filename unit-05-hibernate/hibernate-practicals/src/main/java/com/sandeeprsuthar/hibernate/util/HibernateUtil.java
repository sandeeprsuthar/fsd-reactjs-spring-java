package com.sandeeprsuthar.hibernate.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Builds a SessionFactory for the given annotated entity classes.
 * Settings (URL, user, password, hbm2ddl) are read from hibernate.properties on the classpath.
 *
 * SessionFactory : heavy, thread-safe, ONE per application (per database)
 * Session        : light, NOT thread-safe, one per unit of work / request
 * Transaction    : begin -> commit / rollback
 *
 * Author: sandeeprsuthar
 */
public final class HibernateUtil {

    private HibernateUtil() {
    }

    public static SessionFactory buildSessionFactory(Class<?>... entities) {
        Configuration cfg = new Configuration();          // reads hibernate.properties automatically
        for (Class<?> entity : entities) {
            cfg.addAnnotatedClass(entity);
        }
        return cfg.buildSessionFactory();
    }
}
