package org.ghizlane.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class JournalisationAspect {

    @Pointcut("execution(* org.ghizlane.model..*.*(..))")
    public void toutesLesMethodesDuModele() {
    }

    @Around("toutesLesMethodesDuModele()")
    public Object journaliser(ProceedingJoinPoint joinPoint)
            throws Throwable {

        String nomMethode =
                joinPoint.getSignature().toShortString();

        try {
            Object resultat = joinPoint.proceed();

            Journalisation.enregistrer(
                    "SUCCES - " + nomMethode
            );

            return resultat;

        } catch (Throwable exception) {

            Journalisation.enregistrer(
                    "ECHEC - " + nomMethode
                            + " - Exception : "
                            + exception.getClass().getSimpleName()
            );

            throw exception;
        }
    }
}