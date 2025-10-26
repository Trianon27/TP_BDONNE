/* --------------------------------------------------------------------------------
 * ECN Tools
 *
 * Ecole Centrale Nantes - Septembre 2022
 * Equipe pédagogique Informatique et Mathématiques
 * JY Martin
 * -------------------------------------------------------------------------------- */

package fr.centrale.nantes.worldofecn;

import fr.centrale.nantes.worldofecn.world.*;
import java.sql.SQLException;

/**
 *
 * @author ECN
 */
public class WorldOfECN {

    /**
     * main program
     * @param args
     * @throws java.sql.SQLException
     */
    public static void main(String[] args) throws SQLException {
        // Initialiser les données statiques
        Personnage.init();
        Monstre.init();
        Objet.init();

        // Générer un monde aléatoire initial (sera sauvegardé)
        World worldToSave = new World();
        worldToSave.setPlayer("Joueur Initial"); // Nom temporaire avant chargement

        // --- Phase de Test ---
        DatabaseTools database = new DatabaseTools();
        database.connect();
        System.out.println("Connecté à la base de données.");

        String testLogin = "joueur_test_1";
        String testPass = "motdepasse123";
        String testNomPartie = "Ma Première Partie";
        String testNomSauvegarde = "Sauvegarde Initiale";

        // 1. Essayer de récupérer le joueur
        Integer playerId = database.getPlayerID(testLogin, testPass);

        // 2. S'il n'existe pas, le créer
        if (playerId == null) {
            System.out.println("Joueur '" + testLogin + "' non trouvé, création en cours...");
            database.createPlayer(testLogin, testPass);
            playerId = database.getPlayerID(testLogin, testPass); // Récupérer l'ID après création
        }

        // 3. Vérifier si nous avons un ID valide avant de continuer
        if (playerId != null) {
            System.out.println("Utilisation de l'ID joueur : " + playerId + " pour le pseudo '" + testLogin + "'");

            // --- TEST DE SAUVEGARDE ---
            System.out.println("\n--- Test de Sauvegarde ---");
            System.out.println("Tentative de sauvegarde du monde (Partie: '" + testNomPartie + "', Sauvegarde: '" + testNomSauvegarde + "')...");
            try {
                database.saveWorld(playerId, testNomPartie, testNomSauvegarde, worldToSave, false);
                System.out.println("Monde sauvegardé avec succès !");
            } catch (SQLException e) {
                System.err.println("ERREUR lors de la sauvegarde du monde: " + e.getMessage());
                database.disconnect();
                return; // Arrêter si la sauvegarde échoue
            }

            // --- TEST DE CHARGEMENT ---
            System.out.println("\n--- Test de Chargement ---");
            System.out.println("Tentative de chargement du monde (Partie: '" + testNomPartie + "', Sauvegarde: '" + testNomSauvegarde + "')...");
            World worldLoaded = database.readWorld(playerId, testNomPartie, testNomSauvegarde);

            // --- Vérifications après chargement ---
            if (worldLoaded != null && worldLoaded.getWidth() > 0) { // Vérifie si le monde n'est pas vide/par défaut
                System.out.println("Monde chargé avec succès !");
                System.out.println("  Dimensions: " + worldLoaded.getWidth() + "x" + worldLoaded.getHeight());
                System.out.println("  Nombre d'éléments chargés: " + worldLoaded.getListElements().size());

                Joueur joueurCharge = worldLoaded.getPlayer(); // Utilise le getter ajouté
                if (joueurCharge != null) {
                    System.out.println("  Joueur chargé: " + joueurCharge.getNom() + " (devrait être '" + testLogin + "')");
                    if (joueurCharge.getPersonnage() != null) {
                        Personnage perso = joueurCharge.getPersonnage();
                        System.out.println("  Personnage du joueur: "
                            + perso.getRace() + " "
                            + perso.getMetier()
                            + " (PV: " + perso.getPVie() + "/" + perso.getPVieMax() + ")"
                            + " à (" + perso.getPosition().getX() + "," + perso.getPosition().getY() + ")"
                        );
                    } else {
                        System.err.println("  Alerte: Aucun personnage n'est associé au joueur chargé !");
                    }
                } else {
                     System.err.println("  Erreur: L'objet Joueur dans le monde chargé est null !");
                }

                // Optionnel : Afficher quelques éléments pour vérifier
                int count = 0;
                System.out.println("  Quelques éléments du monde chargé:");
                for (ElementDeJeu elem : worldLoaded.getListElements()) {
                    if (count < 5) { // Afficher les 5 premiers par exemple
                         if (elem instanceof Personnage p) {
                             System.out.println("   - Personnage: " + p.getRace() + " " + p.getMetier() + " à (" + p.getPosition().getX() + "," + p.getPosition().getY() + ")");
                         } else if (elem instanceof Monstre m) {
                             System.out.println("   - Monstre: " + m.getRace() + " à (" + m.getPosition().getX() + "," + m.getPosition().getY() + ")");
                         } else if (elem instanceof Objet o) {
                             System.out.println("   - Objet: " + o.getType() + " à (" + o.getPosition().getX() + "," + o.getPosition().getY() + ")");
                         }
                         count++;
                    } else {
                        break;
                    }
                }
                if (worldLoaded.getListElements().isEmpty()) {
                     System.out.println("  (Aucun élément à afficher)");
                }


            } else {
                System.err.println("ERREUR: Le chargement du monde a échoué ou a retourné un monde invalide/vide !");
            }

            // --- TEST DE SUPPRESSION (Optionnel) ---
            // Décommentez pour tester la suppression après vérification
            /*
            System.out.println("\n--- Test de Suppression ---");
            System.out.println("Tentative de suppression de la sauvegarde (Partie: '" + testNomPartie + "', Sauvegarde: '" + testNomSauvegarde + "')...");
            database.removeWorld(playerId, testNomPartie, testNomSauvegarde);
            System.out.println("Opération de suppression terminée (vérifiez les messages précédents pour les détails).");
            */


        } else {
            System.err.println("ERREUR CRITIQUE : Impossible de créer ou de récupérer le joueur '" + testLogin + "'. Tests annulés.");
        }

        database.disconnect();
        System.out.println("\nDéconnecté de la base de données.");
    } // Fin de main
}