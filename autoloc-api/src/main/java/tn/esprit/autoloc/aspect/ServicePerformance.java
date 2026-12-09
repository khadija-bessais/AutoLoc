
package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class ServicePerformance {

    private static final Logger logger =
            Logger.getLogger(ServicePerformance.class.getName());

    @Around("execution(public * tn.esprit.autoloc.service..*(..))")
    public Object calculateExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        long startTime = System.currentTimeMillis();

        try {
            return joinPoint.proceed();
        } finally {
            long executionTime =
                    System.currentTimeMillis() - startTime;

            logger.info(() ->
                    "Temps d'exécution de "
                            + joinPoint.getTarget().getClass().getSimpleName()
                            + "."
                            + joinPoint.getSignature().getName()
                            + " : "
                            + executionTime
                            + " ms"
            );
        }
    }
}
