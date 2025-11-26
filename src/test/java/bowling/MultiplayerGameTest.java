package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MultiPlayerGameTest { 

	private PartieMultiJoueurs partieMulti;
	private final String J1 = "Alice";
	private final String J2 = "Bob";
	private final String J3 = "Charlie";
	private final String[] JOUEURS = {J1, J2, J3};

	@BeforeEach
	public void setup() {
		partieMulti = new PartieMultiJoueurs();
		// Pas sûr que je doive lancer la partie ici, mais on va le faire dans les tests
	}

	@Test
	void demarragePartieOK() {
		String resultat = partieMulti.demarreNouvellePartie(JOUEURS);
		// Juste pour vérifier que ça ne plante pas
		assertTrue(resultat.contains("3 joueurs"));
		assertEquals(J1, partieMulti.getJouerCourant(), "Alice doit commencer");
		assertEquals(0, partieMulti.getNumJoueurCourant(), "Alice est l'index 0");
		assertFalse(partieMulti.estTermine(), "La partie ne doit pas être finie");
		
		// Teste l'exception quand même
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.demarreNouvellePartie(new String[]{});
		}, "Doit planter si pas de joueurs");
	}

	@Test
	void unTourSimple() {
		partieMulti.demarreNouvellePartie(JOUEURS);

		// Alice : 1 / 4 (Total: 5)
		partieMulti.enregistreLancer(1);
		assertEquals(J1, partieMulti.getJouerCourant(), "Alice relance");
		partieMulti.enregistreLancer(4);
		assertEquals(J2, partieMulti.getJouerCourant(), "C'est à Bob");

		// Bob : 5 / 5 (Spare)
		partieMulti.enregistreLancer(5);
		assertEquals(J2, partieMulti.getJouerCourant(), "Bob relance");
		partieMulti.enregistreLancer(5);
		assertEquals(J3, partieMulti.getJouerCourant(), "C'est à Charlie");

		// Charlie : 10 (Strike)
		partieMulti.enregistreLancer(10);
		assertEquals(J1, partieMulti.getJouerCourant(), "C'est à Alice pour son Tour 2");

		// Vérification des scores
		assertEquals(5, partieMulti.scorePour(J1), "Score d'Alice après Tour 1");
		// Bob : 10 + son prochain lancer
		assertEquals(10, partieMulti.scorePour(J2), "Score de Bob après Tour 1, en attente de la prime");
		// Charlie : 10 + 2 prochains lancers
		assertEquals(10, partieMulti.scorePour(J3), "Score de Charlie après Tour 1, en attente de la prime");

		// Vérification du toString
		assertTrue(partieMulti.toString().contains("Alice"), "Doit indiquer que c'est le joueur Alice");
		assertTrue(partieMulti.toString().contains("tour n°2"), "Doit indiquer le tour n°2 pour Alice");
	}
	
	@Test
	void finDePartieEtScoreFinal() {
		partieMulti.demarreNouvellePartie(JOUEURS);

		// J1 (Alice) : 10 tours normaux (1/1) -> 20 points
		// J2 (Bob) : 10 strikes (12 lancers) -> 300 points
		// J3 (Charlie) : 10 spares (5/5) + 1 (5) -> 150 points

		// On simule jusqu'à la fin
		for (int tour = 1; tour <= 10; tour++) {
			// Alice : 1 / 1
			partieMulti.enregistreLancer(1);
			partieMulti.enregistreLancer(1);
			
			// Bob : Strike (10)
			partieMulti.enregistreLancer(10);
			
			// Charlie : Spare (5 / 5)
			partieMulti.enregistreLancer(5);
			partieMulti.enregistreLancer(5);
		}
		
		// Lancer bonus pour Bob (10ème tour était un Strike)
		partieMulti.enregistreLancer(10); 
		partieMulti.enregistreLancer(10); 
		
		// Lancer bonus pour Charlie (10ème tour était un Spare)
		partieMulti.enregistreLancer(5);
		
		// La partie devrait être terminée
		assertTrue(partieMulti.estTermine(), "Toutes les parties sont finies, le jeu doit être terminé");
		
		// Vérification des scores
		assertEquals(20, partieMulti.scorePour(J1), "Score d'Alice (10 x 2)");
		assertEquals(300, partieMulti.scorePour(J2), "Score de Bob (Perfect Game)");
		assertEquals(150, partieMulti.scorePour(J3), "Score de Charlie (10x(5+5+5))");
		
		// Test du lancer de trop
		assertThrows(IllegalStateException.class, () -> {
			partieMulti.enregistreLancer(0);
		}, "On doit avoir une exception si on lance après la fin");
		
	}
	
	@Test
	void scoreJoueurInconnu() {
		partieMulti.demarreNouvellePartie(JOUEURS);
		assertThrows(IllegalArgumentException.class, () -> {
			partieMulti.scorePour("Inconnu");
		}, "Doit planter pour un joueur qui n'existe pas");
	}
}