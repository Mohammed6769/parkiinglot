package com.parking.parkinglot.ejb;

import de.hilling.junit.cdi.annotations.GlobalTestImplementation;
import de.hilling.junit.cdi.jee.EntityManagerResourcesProvider;
import de.hilling.junit.cdi.scope.TestSuiteScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

/**
 * When a bean under test asks for an EntityManager (@PersistenceContext), give it one connected to the
 * in-memory "test-persistence" unit (H2) instead of the real MySQL database used on GlassFish.
 */
@TestSuiteScoped
public class PersistenceSetup {

    @Inject
    private EntityManagerResourcesProvider entityManagerResourcesProvider;

    @Produces
    @GlobalTestImplementation
    @RequestScoped
    protected EntityManager provideTestEntityManager() {
        return entityManagerResourcesProvider.resolveEntityManager("test-persistence");
    }
}
