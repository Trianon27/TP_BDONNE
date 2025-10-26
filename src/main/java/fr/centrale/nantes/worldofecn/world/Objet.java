/* --------------------------------------------------------------------------------
 * WoE
 * 
 * Ecole Centrale Nantes - Septembre 2022
 * Equipe pédagogique Informatique et Mathématiques
 * JY Martin
 * -------------------------------------------------------------------------------- */
package fr.centrale.nantes.worldofecn.world;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author kwyhr
 */
public class Objet extends ElementDeJeu {

    private static final String OBJETPOTIONDESOIN = "Potion de Soin";
    private static final String OBJETPOTIONDUGUERRIER = "Potion du Guerrier";
    private static final String OBJETPOTIONDEMAGIE = "Potion de Magie";
    private static final String OBJETPOTIONDEMAGE = "Potion de Mage";
    private static final String OBJETEPEEDEMONIAQUE = "Epée démoniaque";
    private static final String OBJETARCENCHANTE = "Arc enchanté";
    private static final String OBJETARBRE = "Arbre";
    private static final String OBJETROCHER = "Rocher";
    private static final String OBJETNUAGETOXIQUE = "Nuage toxique";

    private String type;

    private static List<String> typesList;

    /**
     *
     */
    public static void init() {
        typesList = new ArrayList<String>();
        typesList.add(OBJETPOTIONDESOIN);
        typesList.add(OBJETPOTIONDUGUERRIER);
        typesList.add(OBJETPOTIONDEMAGIE);
        typesList.add(OBJETPOTIONDEMAGE);
        typesList.add(OBJETEPEEDEMONIAQUE);
        typesList.add(OBJETARCENCHANTE);
        typesList.add(OBJETARBRE);
        typesList.add(OBJETROCHER);
        typesList.add(OBJETNUAGETOXIQUE);
    }

    /**
     *
     * @return
     */
    public static int getNbTypes() {
        if (typesList != null) {
            return typesList.size();
        }
        return 0;
    }

    /**
     *
     * @param type
     * @return
     */
    public static String intToType(int type) {
        if (type < typesList.size()) {
            return typesList.get(type);
        }
        return "";
    }

    /**
     *
     * @param world
     */
    public Objet(World world) {
        super(world);
    }

    /**
     *
     * @return
     */
    public String getType() {
        return type;
    }

    /**
     *
     * @param type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Can any creature walk on this object
     *
     * @return
     */
    public boolean canWalkOn() {
        switch (this.getType()) {
            case OBJETARBRE:
            case OBJETROCHER:
                return false;
            default:
                return true;
        }
    }

    @Override
    public Integer saveToDatabase(Connection connection, Integer idSauvegarde) throws SQLException {
        Integer id = -1;
        Integer idTypeObjet = typeObjetSauvegarde(this, connection);
        Integer idPositionObjet = this.getPosition().creationPositionElementsSauvegarde(this, idSauvegarde, connection);

        // Insertion de l'objet
        String sql = """
        INSERT INTO objet (
            id_type_objet, id_point
        )
        VALUES (?, ?)
        RETURNING id_objet;
    """;

        Integer idObjet = null;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, idTypeObjet);
            pstmt.setInt(2, idPositionObjet);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    idObjet = rs.getInt("id_objet");
                }
            }
        }

        if (idObjet != null) {
            sql = """
                    INSERT INTO sauvegarde_objet (id_sauvegarde, id_objet)
                    VALUES (?, ?);
                  """;

            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, idSauvegarde);
                pstmt.setInt(2, idObjet);
                pstmt.executeUpdate();
            }
        }

        return id;
    }

    private Integer typeObjetSauvegarde(Objet element, Connection connection) throws SQLException {
        Integer typeId = null;

        String sql = """
        INSERT INTO type_objet (libelle_objet)
        VALUES (?)
        ON CONFLICT (libelle_objet) DO UPDATE 
        SET libelle_objet = EXCLUDED.libelle_objet
        RETURNING id_type_objet;
    """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, element.getType());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    typeId = rs.getInt("id_type_objet");
                }
            }
        }

        return typeId;
    }

    @Override
    public void getFromDatabase(Connection connection, Integer id) {
    }

    /**
     * Crée et charge un Objet depuis la base de données en utilisant son ID.
     * C'est une méthode "factory" statique.
     *
     * @param connection La connexion à la BDD.
     * @param idObjet L'ID de l'objet à charger.
     * @param world Le monde auquel cet objet appartiendra.
     * @param pointsMap La map des points pré-chargés par le Monde.
     * @return L'Objet chargé, ou null en cas d'échec.
     */
    public static Objet loadFromDatabase(Connection connection, int idObjet, World world, Map<Integer, Point2D> pointsMap) {
        String sqlObjDetails = """
            SELECT o.*, t.libelle_objet
            FROM objet o
            JOIN type_objet t ON o.id_type_objet = t.id_type_objet
            WHERE o.id_objet = ?
        """;

        try (PreparedStatement pstmtDetails = connection.prepareStatement(sqlObjDetails)) {
            pstmtDetails.setInt(1, idObjet);
            try (ResultSet rsDetails = pstmtDetails.executeQuery()) {
                if (rsDetails.next()) {
                    Objet o = new Objet(world); // Lier au monde fourni

                    // Récupérer et lier la position
                    int idPoint = rsDetails.getInt("id_point");
                    Point2D posData = pointsMap.get(idPoint);
                    Point2D realPos = (posData != null) ? new Point2D(posData.getX(), posData.getY(), o) : new Point2D(0, 0, o);
                    o.setPosition(realPos);
                    if (posData == null) {
                        System.err.println("Alerte: Point non trouvé pour l'objet " + idObjet);
                    }

                    // Définir le type
                    o.setType(rsDetails.getString("libelle_objet"));

                    // Note: Si les objets ont d'autres stats (ex: 'valeur', 'poids'), 
                    // elles devraient être chargées ici.
                    // o.setValeur(rsDetails.getFloat("valeur")); 
                    return o; // Renvoyer l'objet peuplé
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors du chargement du personnage " + idObjet + ": " + ex.getMessage());
        }
        return null; // Renvoyer null si non trouvé ou erreur
    }

    /**
     * MÉTHODE STATIQUE (POUR DATABASETOOLS)
     * @param connection
     */
    public static void removeAllFromSave(Connection connection, Integer idSauvegarde) throws SQLException {
        String sqlObj = "DELETE FROM sauvegarde_objet WHERE id_sauvegarde = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sqlObj)) {
            pstmt.setInt(1, idSauvegarde);
            pstmt.executeUpdate();
        }
    }

    /**
     * MÉTHODE D'INSTANCE (DE LA CLASSE ABSTRAITE)
     */
    @Override
    public void removeFromDatabase(Connection connection, Integer id) {
        // "Pont"
        try {
            Objet.removeAllFromSave(connection, id);
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression (via instance) des objets: " + ex.getMessage());
        }
    }
}
