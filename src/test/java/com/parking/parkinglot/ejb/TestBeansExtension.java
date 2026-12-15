package com.parking.parkinglot.ejb;

import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.spi.Extension;
import jakarta.enterprise.inject.spi.ProcessAnnotatedType;

/**
 * Test-only CDI extension (registered in src/test/resources/META-INF/services).
 *
 * cdi-test-jee simulates every @Stateful EJB by adding @ApplicationScoped to it. InvoiceBean is also
 * @SessionScoped (lab 9), so Weld would reject it with "WELD-000046: At most one scope may be specified".
 * No test uses InvoiceBean, so it is simply left out of the test container. The application code is unchanged.
 */
public class TestBeansExtension implements Extension {

    void vetoInvoiceBean(@Observes ProcessAnnotatedType<InvoiceBean> event) {
        event.veto();
    }
}
