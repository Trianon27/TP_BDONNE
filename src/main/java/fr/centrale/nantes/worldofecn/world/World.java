/* --------------------------------------------------------------------------------
 * WoE
 * * Ecole Centrale Nantes - Septembre 2022
 * Equipe pédagogique Informatique et Mathématiques
 * JY Martin
 * -------------------------------------------------------------------------------- */
package fr.centrale.nantes.worldofecn.world;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author ECN
 */
public class World {

    private static final int MAXPEOPLE = 20;
    private static final int MAXMONSTERS = 10;
    private static final int MAXOBJECTS = 20;

    private Integer width;
    private Integer height;

    private int roundNo;
    private List<ElementDeJeu> listElements;
    private Joueur player;
    private List<Point2D> positions;
    private List<ElementDeJeu> roundElements;

    /**
     * Constructeur par défaut
     */
    public World() {
        this(20, 20);
    }

    /**
     * Constructeur pour une taille de monde spécifique
     *
     * @param width : largeur du monde
     * @param height : hauteur du monde
     */
    public World(int width, int height) {
        this.setHeightWidth(height, width);
        init();
        generate();

        this.roundNo = 0;
        this.roundElements = null;
    }

    /**
     * Initialiser les éléments
     */
    private void init() {
        this.listElements = new LinkedList<ElementDeJeu>();
        this.player = new Joueur("Player");
        this.positions = new ArrayList<Point2D>();
    }

    /**
     *
     * @return
     */
    public Integer getWidth() {
        return width;
    }

    /**
     *
     * @param width
     */
    public void setWidth(Integer width) {
        this.width = width;
    }

    /**
     *
     * @return
     */
    public Integer getHeight() {
        return height;
    }

    /**
     *
     * @param height
     */
    public void setHeight(Integer height) {
        this.height = height;
    }

    public Joueur getPlayer() {
        return player;
    }

    public void setPlayer(Joueur player) {
        this.player = player;
    }

    /**
     *
     * @param height
     * @param width
     */
    public final void setHeightWidth(Integer height, Integer width) {
        this.setHeight(height);
        this.setWidth(width);
    }

    /**
     * Vérifier si l'élément peut être créé
     *
     * @param element
     * @return
     */
    private ElementDeJeu check(ElementDeJeu element) {
        return element;
    }

    /**
     * Générer des personnages
     */
    private void generatePersonnages(int nbElements) {
        Random rand = new Random();
        for (int i = 0; i < nbElements; i++) {
            int race = rand.nextInt(Personnage.getNbRaces());
            String raceStr = Personnage.intToRace(race);

            int metier = rand.nextInt(Personnage.getNbMetiers());
            String metierStr = Personnage.intToMetier(metier);

            Personnage item = new Personnage(this);
            item.setRace(raceStr);
            item.setMetier(metierStr);

            // Ajouter à la liste
            this.listElements.add(item);
            this.positions.add(item.getPosition());
        }
    }

    /**
     * Générer des monstres
     */
    private void generateMonsters(int nbElements) {
        Random rand = new Random();

        // Générer des monstres
        for (int i = 0; i < nbElements; i++) {
            int race = rand.nextInt(Monstre.getNbRaces());
            String raceStr = Monstre.intToRace(race);
            Monstre item = new Monstre(this);
            item.setRace(raceStr);
            item.setRaceCaracteristiques();
            this.listElements.add(item);
            this.positions.add(item.getPosition());
        }
    }

    /**
     * Générer des objets
     */
    private void generateObjects(int nbElements) {
        Random rand = new Random();

        // Générer des objets
        for (int i = 0; i < nbElements; i++) {
            int type = rand.nextInt(Objet.getNbTypes());
            String typeStr = Objet.intToType(type);

            Objet item = new Objet(this);
            item.setType(typeStr);

            // Ajouter à la liste
            this.listElements.add(item);
            this.positions.add(item.getPosition());
        }
    }

    /**
     * Générer le joueur
     */
    private void generatePlayer(int itemType) {
        Random rand = new Random();

        int race = rand.nextInt(Personnage.getNbRaces());
        String raceStr = Personnage.intToRace(race);

        int metier = rand.nextInt(Personnage.getNbMetiers());
        String metierStr = Personnage.intToMetier(metier);

        Personnage item = new Personnage(this);
        item.setRace(raceStr);
        item.setMetier(metierStr);

        // Ajouter à la liste
        this.listElements.add(item);

        player.setPersonnage(item);
    }

    /**
     * Générer des éléments aléatoirement
     */
    private void generate() {
        Random rand = new Random();

        generatePlayer(1);

        generatePersonnages(rand.nextInt(MAXPEOPLE));
        generateMonsters(rand.nextInt(MAXMONSTERS));
        generateObjects(rand.nextInt(MAXOBJECTS));
    }

    /**
     * Définir le nom du joueur
     *
     * @param name
     */
    public void setPlayer(String name) {
        this.player.setNom(name);
    }

    public List<ElementDeJeu> getListElements() {
        return listElements;
    }

    /**
     * Retourner les positions utilisées
     *
     * @return
     */
    public List<Point2D> getPositions() {
        return positions;
    }

    /**
     * Retirer un élément du monde
     *
     * @param elementdejeu
     */
    public void removeFromWorld(ElementDeJeu elementdejeu) {
        if (elementdejeu != null) {
            this.positions.remove(elementdejeu.getPosition());
            this.listElements.remove(elementdejeu);
            if (this.roundElements != null) {
                this.roundElements.remove(elementdejeu);
            }
        }
    }

    /**
     * Passer au tour suivant
     */
    public void nextRound() {
        this.roundNo++;
        this.roundElements = new LinkedList<ElementDeJeu>();
        this.roundElements.addAll(this.listElements);
    }

    /**
     * Retourne le prochain élément qui doit jouer
     *
     * @return
     */
    public ElementDeJeu nextElementInRound() {
        if ((this.roundElements == null) || (this.roundElements.isEmpty())) {
            return null;
        }
        ElementDeJeu nextElement = this.roundElements.getFirst();
        if (nextElement != null) {
            this.roundElements.removeFirst();
        }
        return nextElement;
    }

    /**
     * Sauvegarder le monde dans la base de données (Ceci est la fonction stub
     * originale, nous la laissons telle quelle. La logique réelle se trouve
     * dans saveElementsToDatabase)
     *
     * @param connection
     * @param gameName
     * @param saveName
     */
    public void saveToDatabase(Connection connection, String gameName, String saveName) {
        if (connection != null) {
            // Obtenir l'ID du joueur
            // Sauvegarder le monde pour l'ID du joueur
            // Cette implémentation est trop simple. La logique réelle
            // a été déplacée vers saveElementsToDatabase, qui est appelée
            // par DatabaseTools.saveWorld
        }
    }

    /**
     * Sauvegarde les métadonnées de ce monde (taille) et tous ses éléments.
     * Cette fonction contient la logique qui se trouvait dans
     * DatabaseTools.worldElementsCreation
     *
     * @param connection
     * @param idSauvegarde
     * @param idPartie
     * @throws SQLException
     */
    public void saveElementsToDatabase(Connection connection, Integer idSauvegarde, Integer idPartie) throws SQLException {
        // S'assurer que la table 'monde' existe ou est à jour
        String sql = """
            INSERT INTO monde (largeur, hauteur, id_partie) 
            VALUES (?, ?, ?)
            ON CONFLICT (id_partie) DO UPDATE 
            SET largeur = EXCLUDED.largeur, hauteur = EXCLUDED.hauteur
        """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, this.getWidth());
            pstmt.setInt(2, this.getHeight());
            pstmt.setInt(3, idPartie);
            pstmt.executeUpdate();
        }

        // Sauvegarder chaque élément
        for (ElementDeJeu element : this.listElements) {
            switch (element) {
                case Personnage personnage ->
                    personnage.saveToDatabase(connection, idSauvegarde);
                case Monstre monstre ->
                    monstre.saveToDatabase(connection, idSauvegarde);
                case Objet objet ->
                    objet.saveToDatabase(connection, idSauvegarde);
                default -> {
                }
            }
        }
    }

    /**
     * Obtenir le monde depuis la base de données Cette fonction contient
     * maintenant la logique de DatabaseTools.readWorld
     *
     * @param connection
     * @param idJoueur L'ID du joueur (compte)
     * @param gameName
     * @param saveName
     */
    public void getFromDatabase(Connection connection, Integer idJoueur, String gameName, String saveName) {
        // Logique déplacée depuis DatabaseTools.readWorld
        // Remplit 'this' (cet objet World) avec les données de la BDD

        Joueur joueurDuMonde = null; // Référence vers l'objet Joueur interne du Monde

        try {
            // --- 1. Trouver idPartie et idSauvegarde ---
            Integer idPartie = null;
            Integer idSauvegarde = null;

            // Récupérer l'ID de la partie
            String sqlPartie = "SELECT id_partie FROM partie WHERE nom_partie = ? AND id_joueur = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlPartie)) {
                pstmt.setString(1, gameName); // Utiliser le paramètre
                pstmt.setInt(2, idJoueur);  // Utiliser le paramètre
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idPartie = rs.getInt("id_partie");
                    } else {
                        System.err.println("Erreur: Partie non trouvée pour le joueur " + idJoueur + " et le nom '" + gameName + "'");
                        // Réinitialiser ce monde à un état vide
                        this.setHeightWidth(0, 0);
                        init();
                        return;
                    }
                }
            }

            // Récupérer l'ID de la sauvegarde
            String sqlSauvegarde = "SELECT id_sauvegarde FROM sauvegarde WHERE nom_sauvegarde = ? AND id_partie = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlSauvegarde)) {
                pstmt.setString(1, saveName); // Utiliser le paramètre
                pstmt.setInt(2, idPartie);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idSauvegarde = rs.getInt("id_sauvegarde");
                    } else {
                        System.err.println("Erreur: Sauvegarde non trouvée pour la partie " + idPartie + " et le nom '" + saveName + "'");
                        // Réinitialiser ce monde à un état vide
                        this.setHeightWidth(0, 0);
                        init();
                        return;
                    }
                }
            }

            // --- 2. Récupérer les infos du Monde et configurer 'this' ---
            Integer idMonde = null;
            int largeur = 0;
            int hauteur = 0;
            String sqlMonde = "SELECT id_monde, largeur, hauteur FROM monde WHERE id_partie = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlMonde)) {
                pstmt.setInt(1, idPartie);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        idMonde = rs.getInt("id_monde");
                        largeur = rs.getInt("largeur");
                        hauteur = rs.getInt("hauteur");
                    } else {
                        System.err.println("Erreur: Informations du monde non trouvées pour la partie " + idPartie);
                        // Réinitialiser ce monde à un état vide
                        this.setHeightWidth(0, 0);
                        init();
                        return;
                    }
                }
            }

            // Réinitialiser le monde actuel au lieu d'en créer un nouveau
            this.setHeightWidth(hauteur, largeur); // setHeightWidth(height, width)
            this.init(); // Crée les listes et le joueur par défaut
            this.listElements.clear(); // Vider les listes générées par init()
            this.positions.clear();

            joueurDuMonde = this.player; // Obtenir la référence au Joueur interne

            // --- 3. Définir le nom du Joueur interne du Monde ---
            String joueurPseudo = "";
            String sqlJoueur = "SELECT pseudo FROM joueur WHERE id_joueur = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlJoueur)) {
                pstmt.setInt(1, idJoueur);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        joueurPseudo = rs.getString("pseudo");
                        joueurDuMonde.setNom(joueurPseudo); // Définir le nom
                    } else {
                        System.err.println("Alerte: Joueur non trouvé pour l'ID " + idJoueur + ". Utilisation du pseudo par défaut.");
                    }
                }
            }

            // --- 4. Charger tous les points ---
            Map<Integer, Point2D> pointsMap = new HashMap<>();
            String sqlPoints = "SELECT id_point, x, y FROM point2d WHERE id_monde = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(sqlPoints)) {
                pstmt.setInt(1, idMonde);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        int idPoint = rs.getInt("id_point");
                        int x = rs.getInt("x");
                        int y = rs.getInt("y");
                        pointsMap.put(idPoint, new Point2D(x, y)); // Point temporaire non lié
                    }
                }
            }

            // --- 5. Charger Humanoïdes (Personnages) ---
            String sqlHumanoideIds = "SELECT id_hum FROM sauvegarde_humanoide WHERE id_sauvegarde = ?";
            try (PreparedStatement pstmtIds = connection.prepareStatement(sqlHumanoideIds)) {
                pstmtIds.setInt(1, idSauvegarde);
                try (ResultSet rsIds = pstmtIds.executeQuery()) {
                    while (rsIds.next()) {
                        int idHum = rsIds.getInt("id_hum");

                        // DÉLÉGUER la création et le chargement à la classe Personnage
                        Personnage p = Personnage.loadFromDatabase(connection, idHum, this, pointsMap);

                        if (p != null) {
                            this.listElements.add(p);
                            this.positions.add(p.getPosition()); // p.getPosition() est déjà le 'realPos' lié

                            if (joueurDuMonde != null && joueurDuMonde.getPersonnage() == null) {
                                joueurDuMonde.setPersonnage(p);
                                System.out.println("Personnage " + p.getRace() + "/" + p.getMetier() + " associé au joueur " + joueurDuMonde.getNom());
                            }
                        }
                    }
                }
            }
            if (joueurDuMonde != null && joueurDuMonde.getPersonnage() == null) {
                System.err.println("Alerte: Aucun personnage trouvé dans la sauvegarde pour associer au joueur.");
            }

            // --- 6. Charger Monstres --- 
            String sqlMonstreIds = "SELECT id_monstre FROM sauvegarde_monstre WHERE id_sauvegarde = ?";
            try (PreparedStatement pstmtIds = connection.prepareStatement(sqlMonstreIds)) {
                pstmtIds.setInt(1, idSauvegarde);
                try (ResultSet rsIds = pstmtIds.executeQuery()) {
                    while (rsIds.next()) {
                        int idMonstre = rsIds.getInt("id_monstre");

                        // DÉLÉGUER la création et le chargement à la classe Monstre
                        Monstre m = Monstre.loadFromDatabase(connection, idMonstre, this, pointsMap);

                        if (m != null) {
                            this.listElements.add(m);
                            this.positions.add(m.getPosition());
                        }
                    }
                }
            }

            // --- 7. Charger Objets --- (MAINTENANT REFACTORISÉ)
            String sqlObjetIds = "SELECT id_objet FROM sauvegarde_objet WHERE id_sauvegarde = ?";
            try (PreparedStatement pstmtIds = connection.prepareStatement(sqlObjetIds)) {
                pstmtIds.setInt(1, idSauvegarde);
                try (ResultSet rsIds = pstmtIds.executeQuery()) {
                    while (rsIds.next()) {
                        int idObjet = rsIds.getInt("id_objet");

                        // DÉLÉGUER la création et le chargement à la classe Objet
                        Objet o = Objet.loadFromDatabase(connection, idObjet, this, pointsMap);

                        if (o != null) {
                            this.listElements.add(o);
                            this.positions.add(o.getPosition());
                        }
                    }
                }
            }

        } catch (SQLException ex) {
            Logger.getLogger(World.class.getName()).log(Level.SEVERE, "Erreur SQL lors de la lecture du monde", ex);
            // Si une erreur survient, réinitialiser à un monde vide
            this.setHeightWidth(0, 0);
            init();
        }
    }
}
