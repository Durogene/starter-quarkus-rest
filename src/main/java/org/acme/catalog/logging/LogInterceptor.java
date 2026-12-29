package org.acme.catalog.logging;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Code execute autour de chaque methode annotee avec @Log. */
@Log
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class LogInterceptor {

    private static final Logger LOG = LoggerFactory.getLogger(LogInterceptor.class);

    @AroundInvoke
    Object log(InvocationContext context) throws Exception {
        String method = context.getMethod().getDeclaringClass().getSimpleName()
                + "." + context.getMethod().getName();

        LOG.info("J'entre dans {}", method);
        try {
            return context.proceed(); // execute la vraie methode
        } finally {
            LOG.info("Je sors de {}", method);
        }
    }
}
