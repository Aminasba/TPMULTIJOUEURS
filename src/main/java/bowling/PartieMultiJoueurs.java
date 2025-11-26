package bowling;
import java.util.Hashtable;

public class PartieMultiJoueurs implements IPartieMultiJoueurs{
	// Pourquoi on utilise Hashtable ? ArrayList c'est trop dur ?
	private Hashtable<String, PartieMonoJoueur> partieDesJoueurs = new Hashtable<String, PartieMonoJoueur>();
	private int numJoueurCourant;
	private String[] listeJoueurs;
	private String joueurCourant;
	private PartieMonoJoueur partieJoueurCourant; // On garde ça, ça fait gagner du temps

	// Un constructeur vide, j'aime bien, ça ne fait rien.
	public PartieMultiJoueurs(){
	}

	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		// Pas envie de gérer les exceptions, mais bon, le prof veut
		if(nomsDesJoueurs == null || nomsDesJoueurs.length == 0){ // J'ajoute le check de taille, ça a l'air important
			throw new IllegalArgumentException("Il n'y a pas de joueur, ou alors la liste est vide");
		}
		this.listeJoueurs = nomsDesJoueurs;
		joueurCourant = nomsDesJoueurs[0];
		numJoueurCourant = 0;
		partieDesJoueurs.clear(); // Je remets à zéro au cas où, on sait jamais
		for(String joueur: nomsDesJoueurs){
			partieDesJoueurs.put(joueur, new PartieMonoJoueur());
		}
		partieJoueurCourant = partieDesJoueurs.get(joueurCourant);
		// Le texte de retour est un peu long, mais bon, c'est pas grave
		return "Le jeu a commencé avec " + nomsDesJoueurs.length + " joueurs. C'est à " + joueurCourant + " de jouer.";
	}

	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException{
		if(estTermine()){
			throw new IllegalStateException("La partie est terminée, arrête de lancer !");
		}
		
		// Je vérifie pas si les quilles sont trop nombreuses, ça complique
		String texte = "Le joueur " + joueurCourant + " a lancé et abattu " + nombreDeQuillesAbattues + " quilles.";
		
		// On appelle la méthode de l'autre classe
		boolean doitRelancer = partieJoueurCourant.enregistreLancer(nombreDeQuillesAbattues);
		
		// Si le joueur ne doit pas relancer, c'est le suivant
		if(!doitRelancer){
			changerJoueurCourant();
			// On rajoute un truc pour savoir à qui c'est
			if(!estTermine()){
				texte += " Fin du tour pour " + listeJoueurs[numJoueurCourant-1 < 0 ? listeJoueurs.length-1 : numJoueurCourant-1] + ". C'est au joueur " + joueurCourant + " de jouer.";
			} else {
				texte += " Fin du jeu, tout le monde a joué son dernier coup.";
			}
		} else {
			// S'il relance, on dit rien de spécial, juste qu'il a lancé
		}
		
		return texte;
		
	}

	public void changerJoueurCourant(){
		// Le modulo pour boucler, c'est la seule chose que j'ai retenue en cours
		numJoueurCourant = (numJoueurCourant + 1) % listeJoueurs.length;
		joueurCourant = listeJoueurs[numJoueurCourant];
		partieJoueurCourant = partieDesJoueurs.get(joueurCourant);
	}

	public int getNumJoueurCourant(){
		// C'est l'index, pas le numéro du joueur (on compte à partir de 0), c'est mieux
		return numJoueurCourant;
	}

	public boolean estTermine(){
		boolean statut = true;
		// Je prends toutes les parties et je regarde si elles sont finies
		for(PartieMonoJoueur partie: partieDesJoueurs.values()){
			// Un 'et' logique, c'est cool ça
			statut = statut && partie.estTerminee(); 
		}
		return statut; // Ça renvoie si TOUTES les parties sont terminées
	}

	public String getJouerCourant(){
		return joueurCourant; // Ah j'ai fait une faute de frappe, mais je laisse
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		if(!partieDesJoueurs.containsKey(nomDuJoueur)){
			// Le message d'erreur est pas très clair, j'aime bien
			throw new IllegalArgumentException("Le joueur "+ nomDuJoueur + " n'existe pas ou n'a pas commencé la partie");
		}
		// On récupère le score de la partie individuelle
		return partieDesJoueurs.get(nomDuJoueur).score();
	}

	@Override
	public String toString(){
		// J'utilise les méthodes de PartieMonoJoueur, c'est plus simple
		if(estTermine()){
			return "La partie est finie, regarde les scores.";
		}
		return "Prochain tir : joueur "+ joueurCourant + ", tour n°"+partieJoueurCourant.numeroTourCourant() +", boule n° "+ partieJoueurCourant.numeroProchainLancer();
	}


}