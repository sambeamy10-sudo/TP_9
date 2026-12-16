package bowling;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PartieMultiJoueursTest {

	private IPartieMultiJoueurs partie;
	private final String[] joueurs = { "Pierre", "Paul" };

	@BeforeEach
	public void setUp() {
		partie = new PartieMultiJoueurs();
	}

	@Test
	public void testExempleDeLEnonce() {
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 1", partie.demarreNouvellePartie(joueurs));
		assertEquals("Prochain tir : joueur Pierre, tour n° 1, boule n° 2", partie.enregistreLancer(5));
		assertEquals("Prochain tir : joueur Paul, tour n° 1, boule n° 1", partie.enregistreLancer(3));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 1", partie.enregistreLancer(10));
		assertEquals("Prochain tir : joueur Pierre, tour n° 2, boule n° 2", partie.enregistreLancer(7));
		assertEquals("Prochain tir : joueur Paul, tour n° 2, boule n° 1", partie.enregistreLancer(3));
		assertEquals(18, partie.scorePour("Pierre"));
		assertEquals(10, partie.scorePour("Paul"));
	}

	@Test
	public void testTableauNull() {
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(null));
	}

	@Test
	public void testTableauVide() {
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(new String[0]));
	}

	@Test
	public void testNomsEnDouble() {
		String[] doublons = { "Paul", "Paul" };
		assertThrows(IllegalArgumentException.class, () -> partie.demarreNouvellePartie(doublons));
	}

	@Test
	public void testLancerAvantDemarrage() {
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(5));
	}

	@Test
	public void testJoueurInconnu() {
		partie.demarreNouvellePartie(joueurs);
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> partie.scorePour("Jacques"));
		assertEquals("Joueur inconnu", e.getMessage());
	}

	@Test
	public void testPartieComplete() {
		partie.demarreNouvellePartie(joueurs);
		String message = "";
		// 2 joueurs x 10 tours x 2 boules, 1 quille à chaque fois
		for (int i = 0; i < 40; i++) {
			message = partie.enregistreLancer(1);
		}
		assertEquals("Partie terminée", message);
		assertEquals(20, partie.scorePour("Pierre"));
		assertEquals(20, partie.scorePour("Paul"));
		assertThrows(IllegalStateException.class, () -> partie.enregistreLancer(1));
	}

	@Test
	public void testQueDesStrikes() {
		partie.demarreNouvellePartie(new String[] { "Pierre" });
		String message = "";
		for (int i = 0; i < 12; i++) {
			message = partie.enregistreLancer(10);
		}
		assertEquals("Partie terminée", message);
		assertEquals(300, partie.scorePour("Pierre"));
	}

	@Test
	public void testNouvellePartieRemetAZero() {
		partie.demarreNouvellePartie(joueurs);
		partie.enregistreLancer(5);
		assertEquals("Prochain tir : joueur Jacques, tour n° 1, boule n° 1",
				partie.demarreNouvellePartie(new String[] { "Jacques" }));
		assertEquals(0, partie.scorePour("Jacques"));
		assertThrows(IllegalArgumentException.class, () -> partie.scorePour("Pierre"));
	}
}
