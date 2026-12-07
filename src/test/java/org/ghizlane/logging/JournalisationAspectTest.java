package org.ghizlane.logging;

import org.ghizlane.model.Colis;
import org.ghizlane.model.Expedition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JournalisationAspectTest {

    @BeforeEach
    void nettoyerJournaux() {
        Journalisation.vider();
    }

    @Test
    void journaliserUnAppelReussi() {

        Colis colis = new Colis("COL001", 10);

        double poids = colis.getPoidsKg();

        assertEquals(10, poids);

        List<String> journaux = Journalisation.getJournaux();

        assertEquals(1, journaux.size());

        assertTrue(
                journaux.get(0).contains("SUCCES")
        );

        assertTrue(
                journaux.get(0).contains("getPoidsKg")
        );
    }

    @Test
    void journaliserUneException() {

        Colis colis = new Colis("COL002", 10);
        Expedition expedition = new Expedition(colis);

        assertThrows(
                IllegalStateException.class,
                expedition::estimerCout
        );

        List<String> journaux = Journalisation.getJournaux();

        assertFalse(journaux.isEmpty());

        assertTrue(
                journaux.stream().anyMatch(
                        message ->
                                message.contains("ECHEC")
                                        && message.contains("estimerCout")
                                        && message.contains("IllegalStateException")
                )
        );
    }

    @Test
    void journaliserPlusieursAppels() {

        Colis colis = new Colis("COL003", 15);

        colis.getReference();
        colis.getPoidsKg();

        List<String> journaux = Journalisation.getJournaux();

        assertEquals(2, journaux.size());

        assertTrue(
                journaux.stream().anyMatch(
                        message -> message.contains("getReference")
                )
        );

        assertTrue(
                journaux.stream().anyMatch(
                        message -> message.contains("getPoidsKg")
                )
        );
    }

    @Test
    void journaliserUnConstructeurEtSesMethodes() {

        Colis colis = new Colis("COL004", 5);

        assertNotNull(colis);

        colis.getReference();

        List<String> journaux = Journalisation.getJournaux();

        /*
         * Le constructeur n'est pas intercepté par notre pointcut.
         * La méthode getReference doit l'être.
         */
        assertEquals(1, journaux.size());

        assertTrue(
                journaux.get(0).contains("getReference")
        );
    }

    @Test
    void uneExceptionEstRelanceeApresJournalisation() {

        Colis colis = new Colis("COL005", 10);
        Expedition expedition = new Expedition(colis);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                expedition::estimerCout
        );

        assertNotNull(exception);

        assertTrue(
                Journalisation.getJournaux().stream().anyMatch(
                        message -> message.contains("ECHEC")
                )
        );
    }
}