/* --------------------------------------------------------------------------------
 * WoE Tools
 * * Ecole Centrale Nantes - Septembre 2022
 * Equipe pédagogique Informatique et Mathématiques
 * JY Martin
 * -------------------------------------------------------------------------------- */
package fr.centrale.nantes.worldofecn;

import fr.centrale.nantes.worldofecn.world.ElementDeJeu;
import fr.centrale.nantes.worldofecn.world.Joueur;
import fr.centrale.nantes.worldofecn.world.Monstre;
import fr.centrale.nantes.worldofecn.world.Objet;
import fr.centrale.nantes.worldofecn.world.Personnage;
import fr.centrale.nantes.worldofecn.world.Point2D;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

import fr.centrale.nantes.worldofecn.world.World;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Gère la connexion à la base de données, sauvegarde et récupère les
 * informations
 *
 * @author ECN
 */
public class DatabaseTools {

    private String login;
    private String password;
    private String url;
    private Connection connection;

    /**
     * Charger les informations
     */
    public DatabaseTools() {
        try {
            // Récupérer le fichier de propriétés
            ResourceBundle properties = ResourceBundle.getBundle(DatabaseTools.class.getPackage().getName() + ".database");

            // Utiliser les paramètres de configuration
            login = properties.getString("login");
            password = properties.getString("password");
            String server = properties.getString("server");
            String database = properties.getString("database");
            url = "jdbc:postgresql://" + server + "/" + database;

            // Charger le driver
            Driver driver = DriverManager.getDriver(url);
            if (driver == null) {
                Class.forName("org.postgresql.Driver");
            }
        } catch (ClassNotFoundException | SQLException ex) {
            Logger.getLogger(DatabaseTools.class.getName()).log(Level.SEVERE, null, ex);
            // Si le driver n'est pas trouvé, annuler l'url
            url = null;
        }
        this.connection = null;
    }

    /**
     * Obtenir la connexion à la base de données
     */
    public void connect() {
        if ((this.connection == null) && (url != null) && (!url.isEmpty())) {
            try {
                this.connection = DriverManager.getConnection(url, login, password);
            } catch (SQLException ex) {
                Logger.getLogger(DatabaseTools.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Se déconnecter de la base de données
     */
    public void disconnect() {
        if (this.connection != null) {
            try {
                this.connection.close();
                this.connection = null;
            } catch (SQLException ex) {
                Logger.getLogger(DatabaseTools.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    /**
     * Crée un nouveau joueur dans la base de données.
     *
     * @param nomJoueur Le pseudo pour le nouveau joueur.
     * @param password Le mot de passe (non crypté pour l'instant).
     * @return L'ID du joueur nouvellement créé, ou null en cas d'échec.
     * @throws java.sql.SQLException
     */
    public Integer createPlayer(String nomJoueur, String password) throws SQLException {
        // La requête INSERT renvoie le nouvel id_joueur
        String sql = "INSERT INTO joueur (pseudo, mot_de_passe) VALUES (?, ?) RETURNING id_joueur;";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {
            pstmt.setString(1, nomJoueur);
            pstmt.setString(2, password); // Rappel : Ceci devrait être haché dans un vrai projet

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_joueur");
                }
            }
        } catch (SQLException e) {
            // Gérer le cas où le 'pseudo' existe déjà (violation de contrainte unique)
            System.err.println("Erreur lors de la création du joueur (le pseudo existe peut-être déjà): " + e.getMessage());
            return null;
        }
        return null;
    }

    /**
     * Récupérer l'ID du Joueur
     *
     * @param nomJoueur : le login du joueur
     * @param password : le mot de passe du joueur
     * @return
     * @throws java.sql.SQLException
     */
    public Integer getPlayerID(String nomJoueur, String password) throws SQLException {
        // récupérer l'ID du joueur en fonction de son nom (unique) et de son mot de passe depuis la base de données
        // peut retourner null si le joueur n'est pas trouvé, ou l'ID de la base de données s'il est trouvé.
        //connect();
        String sql = "SELECT id_joueur FROM joueur WHERE pseudo = ? AND mot_de_passe = ?";

        PreparedStatement pstmt = this.connection.prepareStatement(sql);

        pstmt.setString(1, nomJoueur);
        pstmt.setString(2, password);

        ResultSet rs = pstmt.executeQuery();

        if (rs.next()) {
            int playerId = rs.getInt("id_joueur");
            return playerId;
        } else {
            return null;
        }
    }

    /**
     * Sauvegarder le monde en tant que "sauvegarde" dans la base de données
     *
     * @param idJoueur : l'ID du joueur dans la BD
     * @param nomPartie : le nom de la partie
     * @param nomSauvegarde : le nom de la sauvegarde
     * @param monde: le monde à enregistrer
     * @param rapide
     */
    public void saveWorld(Integer idJoueur, String nomPartie, String nomSauvegarde, World monde, boolean rapide) throws SQLException {
        Timestamp ts = Timestamp.from(Instant.now());

        // --- 1. Trouver ou créer la PARTIE (jeu) ---
        Integer idPartie = null;
        String sqlPartie = "SELECT id_partie FROM partie WHERE nom_partie = ? AND id_joueur = ?";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sqlPartie)) {
            pstmt.setString(1, nomPartie);
            pstmt.setInt(2, idJoueur);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    idPartie = rs.getInt("id_partie");
                }
            }
        }

        // Si la partie n'existe pas, la créer
        if (idPartie == null) {
            creationPartie(nomPartie, idJoueur, ts);
            // Et rechercher à nouveau son ID
            try (PreparedStatement pstmt = this.connection.prepareStatement(sqlPartie)) {
                pstmt.setString(1, nomPartie);
                pstmt.setInt(2, idJoueur);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idPartie = rs.getInt("id_partie");
                    } else {
                        throw new SQLException("Erreur : Impossible de créer ou de trouver la 'partie' après l'insertion.");
                    }
                }
            }
        }

        // --- 2. Trouver ou créer la SAUVEGARDE (fichier de sauvegarde) ---
        Integer idSauvegarde = null;
        String sqlSauvegarde = "SELECT id_sauvegarde FROM sauvegarde WHERE nom_sauvegarde = ? AND id_partie = ?";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sqlSauvegarde)) {
            pstmt.setString(1, nomSauvegarde);
            pstmt.setInt(2, idPartie);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    idSauvegarde = rs.getInt("id_sauvegarde");
                }
            }
        }

        // Décider s'il faut créer ou mettre à jour
        if (idSauvegarde == null) {
            // N'existe pas : CRÉER NOUVEAU
            creationSauvegarde(nomSauvegarde, idPartie, monde, ts, rapide);
        } else {
            // Existe déjà : METTRE À JOUR
            updateSauvegarde(idSauvegarde, idPartie, monde, ts);
        }
    }

    private void creationPartie(String nomPartie, Integer idJoueur, Timestamp ts) throws SQLException {
        String sql = "INSERT INTO partie (nom_partie, date_creation, statut, id_joueur) VALUES (?,?,?,?);";

        //On prépare les données
        String statut = "Active";
        PreparedStatement pstmt = this.connection.prepareStatement(sql);
        pstmt.setString(1, nomPartie);
        pstmt.setTimestamp(2, ts);
        pstmt.setString(3, statut);
        pstmt.setInt(4, idJoueur);
        pstmt.executeUpdate();
    }

    private void creationSauvegarde(String nomSauvegarde, Integer idPartie, World monde, Timestamp ts, boolean rapide) throws SQLException {
        String sql = "INSERT INTO sauvegarde (nom_sauvegarde, est_rapide, date_sauvegarde, id_partie) VALUES (?,?,?,?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, nomSauvegarde);
            pstmt.setBoolean(2, rapide);
            pstmt.setTimestamp(3, ts);
            pstmt.setInt(4, idPartie);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int idSauvegarde = rs.getInt(1);
                    // DÉLÉGUER la sauvegarde des éléments au monde lui-même
                    monde.saveElementsToDatabase(connection, idSauvegarde, idPartie);
                }
            }
        }
    }

    /**
     * Met à jour une sauvegarde existante. Supprime tous les anciens éléments
     * du monde et sauvegarde les nouveaux.
     */
    private void updateSauvegarde(Integer idSauvegarde, Integer idPartie, World monde, Timestamp ts) throws SQLException {
        // 1. Supprimer tous les anciens éléments liés à cette sauvegarde
        deleteWorldElements(idSauvegarde);

        // 2. Mettre à jour la date de la sauvegarde
        String sql = "UPDATE sauvegarde SET date_sauvegarde = ? WHERE id_sauvegarde = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setTimestamp(1, ts);
            pstmt.setInt(2, idSauvegarde);
            pstmt.executeUpdate();
        }

        // 3. Créer les nouveaux éléments du monde (en déléguant au monde)
        monde.saveElementsToDatabase(connection, idSauvegarde, idPartie);
    }

/**
     * Supprime tous les éléments de jeu (monstres, humanoïdes, objets) associés
     * à un id_sauvegarde spécifique.
     * Cette méthode délègue maintenant la logique aux classes d'entités respectives.
     */
    private void deleteWorldElements(Integer idSauvegarde) throws SQLException {
        
        // La logique est maintenant déléguée à chaque classe
        // DatabaseTools n'a plus besoin de connaître les noms des tables de liaison
        
        Personnage.removeAllFromSave(connection, idSauvegarde);
        Monstre.removeAllFromSave(connection, idSauvegarde);
        Objet.removeAllFromSave(connection, idSauvegarde);
    }


    /**
     * Récupérer la sauvegarde du monde depuis la base de données.
     * Cette fonction crée un objet World vide et demande à cet objet
     * de se remplir (se "populer") depuis la base de données.
     *
     * @param idJoueur L'ID du joueur (compte) qui charge la partie.
     * @param nomPartie Le nom de la partie.
     * @param nomSauvegarde Le nom de la sauvegarde.
     * @return Le monde chargé, ou un monde vide en cas d'erreur.
     */
    public World readWorld(Integer idJoueur, String nomPartie, String nomSauvegarde) {
        // 1. Créer un objet World vide (il utilisera son constructeur par défaut)
        World monde = new World();

        try {
            // 2. Demander au monde de se charger/remplir depuis la BDD
            // Toute la logique complexe est maintenant dans la classe World.
            monde.getFromDatabase(this.connection, idJoueur, nomPartie, nomSauvegarde);
            
        } catch (Exception ex) {
            // Attraper toute exception potentielle (bien que getFromDatabase la gère déjà)
            Logger.getLogger(DatabaseTools.class.getName()).log(Level.SEVERE, "Erreur lors de la délégation de la lecture du monde", ex);
             // Renvoyer un monde vide en cas d'échec
            return new World();
        }
        
        // 3. Renvoyer le monde rempli (ou vide si getFromDatabase a échoué)
        return monde;
    }

    /**
     * Supprimer la sauvegarde du monde de la base de données
    .
     * Gère également la suppression de la partie si elle devient vide.
    *
     * @param
    idJoueur L

    'ID du joueur propriétaire de la partie.
     * @param
    nomPartie Le nom de la partie
    .
     * @param
    nomSauvegarde Le nom de la sauvegarde à supprimer
    .
     */
    public void removeWorld(Integer idJoueur, String nomPartie, String nomSauvegarde) {
        Integer idPartie = null;
        Integer idSauvegarde = null;

        try {
            // --- 1. Trouver idPartie ---
            String sqlPartie = "SELECT id_partie FROM partie WHERE nom_partie = ? AND id_joueur = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlPartie)) {
                pstmt.setString(1, nomPartie);
                pstmt.setInt(2, idJoueur);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idPartie = rs.getInt("id_partie");
                    } else {
                        System.err.println("Alerte: Partie '" + nomPartie + "' non trouvée pour le joueur " + idJoueur + ". Suppression annulée.");
                        return; // Sortir si la partie n'existe pas
                    }
                }
            }

            // --- 2. Trouver idSauvegarde ---
            String sqlSauvegarde = "SELECT id_sauvegarde FROM sauvegarde WHERE nom_sauvegarde = ? AND id_partie = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlSauvegarde)) {
                pstmt.setString(1, nomSauvegarde);
                pstmt.setInt(2, idPartie);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idSauvegarde = rs.getInt("id_sauvegarde");
                    } else {
                        System.err.println("Alerte: Sauvegarde '" + nomSauvegarde + "' non trouvée pour la partie '" + nomPartie + "'. Suppression annulée.");
                        return; // Sortir si la sauvegarde n'existe pas
                    }
                }
            }

            // --- 3. Supprimer la sauvegarde (la cascade devrait tout nettoyer) ---
            System.out.println("Tentative de suppression de la sauvegarde ID: " + idSauvegarde + " (et de ses éléments en cascade)...");
            String sqlDeleteSauvegarde = "DELETE FROM sauvegarde WHERE id_sauvegarde = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlDeleteSauvegarde)) {
                pstmt.setInt(1, idSauvegarde);
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    System.out.println("Sauvegarde ID: " + idSauvegarde + " supprimée avec succès (cascade initiée).");
                } else {
                    System.err.println("Erreur: Échec de la suppression de la sauvegarde ID: " + idSauvegarde + ".");
                    return; // Arrêter si la suppression échoue
                }
            }

            // --- 4. Vérifier s'il reste d'autres sauvegardes pour cette partie ---
            int remainingSaves = 0;
            String sqlCheckSaves = "SELECT COUNT(*) FROM sauvegarde WHERE id_partie = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlCheckSaves)) {
                pstmt.setInt(1, idPartie);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        remainingSaves = rs.getInt(1);
                    }
                }
            }

            // --- 5. Si aucune sauvegarde ne reste, supprimer la partie ---
            if (remainingSaves == 0) {
                System.out.println("Aucune sauvegarde restante pour la partie ID: " + idPartie + ". Tentative de suppression de la partie...");
                String sqlDeletePartie = "DELETE FROM partie WHERE id_partie = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(sqlDeletePartie)) {
                    pstmt.setInt(1, idPartie);
                    int affectedRows = pstmt.executeUpdate();
                    if (affectedRows > 0) {
                        System.out.println("Partie ID: " + idPartie + " supprimée avec succès (cascade initiée pour le monde).");
                    } else {
                        System.err.println("Erreur: Échec de la suppression de la partie ID: " + idPartie + ".");
                    }
                }
            } else {
                System.out.println(remainingSaves + " sauvegarde(s) restante(s) pour la partie ID: " + idPartie + ". La partie n'est pas supprimée.");
            }

        } catch (SQLException ex) {
            Logger.getLogger(DatabaseTools.class.getName()).log(Level.SEVERE, "Erreur SQL lors de la suppression du monde/sauvegarde", ex);
        }
    }
}
