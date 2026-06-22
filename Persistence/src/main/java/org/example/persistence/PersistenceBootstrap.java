package org.example.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PersistenceBootstrap {

    private static final Logger LOG = LoggerFactory.getLogger(PersistenceBootstrap.class);

    private PersistenceBootstrap() {
    }

    public static void init() {
        HibernateUtil.getSessionFactory();
        SampleDataSeeder.seedIfEmpty();
        LOG.info("Baza de date initializata: {}", DatabasePathResolver.resolveJdbcUrl());
    }
}
