package org.ghizlane.security;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class ControleAccesAspect {
    @Pointcut(
            "execution(* org.ghizlane.model.Expedition.expedier(..))"
                    + " || execution(* org.ghizlane.model.Expedition.confirmerLivraison(..))"
    )
    public void operationsSensibles() {
    }
    @Around("operationsSensibles()")
    public Object verifierAcces(ProceedingJoinPoint joinPoint)
            throws Throwable {

        Utilisateur utilisateur =
                ContexteSecurite.getUtilisateurCourant();

        if (utilisateur == null) {
            throw new AccesRefuseException(
                    "Accès refusé : aucun utilisateur connecté"
            );
        }

        if (utilisateur.getRole() != Role.AGENT) {
            throw new AccesRefuseException(
                    "Accès refusé : seul un AGENT peut effectuer "
                            + joinPoint.getSignature().getName()
            );
        }

        return joinPoint.proceed();
    }
}