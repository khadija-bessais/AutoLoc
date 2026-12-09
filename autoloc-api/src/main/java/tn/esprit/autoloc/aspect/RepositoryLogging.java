
package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private static final Logger logger =
            Logger.getLogger(RepositoryLogging.class.getName());

    @Around("execution(public * tn.esprit.autoloc.repository..*(..))")
    public Object logRepositoryMethods(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String className =
                joinPoint.getSignature().getDeclaringType().getSimpleName();

        String methodName =
                joinPoint.getSignature().getName();

        logger.info("Début d'exécution : " + className + "." + methodName);

        try {
            return joinPoint.proceed();
        } finally {
            logger.info("Fin d'exécution : " + className + "." + methodName);
        }
    }
}
