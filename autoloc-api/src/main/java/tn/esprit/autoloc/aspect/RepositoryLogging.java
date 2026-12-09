
package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private static final Logger logger =
            Logger.getLogger(RepositoryLogging.class.getName());

    @Before("execution(public * tn.esprit.autoloc.repository..*(..))")
    public void logBeforeRepositoryMethod(JoinPoint joinPoint) {

        String className =
                joinPoint.getSignature().getDeclaringType().getSimpleName();

        String methodName =
                joinPoint.getSignature().getName();

        logger.info(() ->
                "Début d'exécution : " + className + "." + methodName
        );
    }

    @After("execution(public * tn.esprit.autoloc.repository..*(..))")
    public void logAfterRepositoryMethod(JoinPoint joinPoint) {

        String className =
                joinPoint.getSignature().getDeclaringType().getSimpleName();

        String methodName =
                joinPoint.getSignature().getName();

        logger.info(() ->
                "Fin d'exécution : " + className + "." + methodName
        );
    }
}
