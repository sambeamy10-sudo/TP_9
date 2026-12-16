package bowling;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Partie de bowling pour plusieurs joueurs.
 * Chaque joueur possède sa propre PartieMonoJoueur, qui gère les tours et le score.
 * Cette classe s'occupe seulement de savoir à qui est le tour.
 */
public class PartieMultiJoueurs implements IPartieMultiJoueurs {

	/** La partie de chaque joueur, retrouvée par son nom */
	private final Map<String, PartieMonoJoueur> parties = new LinkedHashMap<>();
	/** Les noms des joueurs, dans l'ordre de jeu */
	private final List<String> joueurs = new ArrayList<>();
	/** La position du joueur courant dans la liste */
	private int indexCourant;

	@Override
	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur");
		}
		// On vérifie les noms avant de modifier la partie en cours
		if (Arrays.stream(nomsDesJoueurs).distinct().count() != nomsDesJoueurs.length) {
			throw new IllegalArgumentException("Deux joueurs ont le même nom");
		}
		parties.clear();
		joueurs.clear();
		for (String nom : nomsDesJoueurs) {
			joueurs.add(nom);
			parties.put(nom, new PartieMonoJoueur());
		}
		indexCourant = 0;
		return prochainTir();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (joueurs.isEmpty()) {
			throw new IllegalStateException("La partie n'est pas démarrée");
		}
		PartieMonoJoueur partie = partieCourante();
		if (partie.estTerminee()) {
			throw new IllegalStateException("La partie est terminée");
		}
		int tourAvant = partie.numeroTourCourant();
		partie.enregistreLancer(nombreDeQuillesAbattues);
		// Si le numéro de tour a changé, le joueur a fini son tour
		if (partie.numeroTourCourant() != tourAvant) {
			indexCourant = (indexCourant + 1) % joueurs.size();
		}
		return prochainTir();
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		PartieMonoJoueur partie = parties.get(nomDuJoueur);
		if (partie == null) {
			throw new IllegalArgumentException("Joueur inconnu");
		}
		return partie.score();
	}

	private PartieMonoJoueur partieCourante() {
		return parties.get(joueurs.get(indexCourant));
	}

	private String prochainTir() {
		PartieMonoJoueur partie = partieCourante();
		if (partie.estTerminee()) {
			return "Partie terminée";
		}
		return "Prochain tir : joueur " + joueurs.get(indexCourant)
				+ ", tour n° " + partie.numeroTourCourant()
				+ ", boule n° " + partie.numeroProchainLancer();
	}
}
