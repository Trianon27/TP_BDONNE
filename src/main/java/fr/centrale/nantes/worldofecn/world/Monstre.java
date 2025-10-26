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
 * @author ECN
 */
public class Monstre extends Creature {

    private static final String RACELOUP = "Loup";
    private static final String RACEOURS = "Ours";
    private static final String RACEBUFFLE = "Buffle";
    private static final String RACEJAGUAR = "Jaguar";
    private static final String RACEVACHE = "Vache";
    private static final String RACELAPIN = "Lapin";

    private String race;

    private static List<String> racesList;

    /**
     *
     */
    public static void init() {
        racesList = new ArrayList<String>();
        racesList.add(RACELOUP);
        racesList.add(RACEOURS);
        racesList.add(RACEBUFFLE);
        racesList.add(RACEJAGUAR);
        racesList.add(RACEVACHE);
        racesList.add(RACELAPIN);
    }

    /**
     * Get nb races
     *
     * @return
     */
    public static int getNbRaces() {
        if (racesList != null) {
            return racesList.size();
        }
        return 0;
    }

    /**
     *
     * @param race
     * @return
     */
    public static String intToRace(int race) {
        if (race < racesList.size()) {
            return racesList.get(race);
        }
        return "";
    }

    /**
     *
     * @param world
     */
    public Monstre(World world) {
        super(world);
    }

    /**
     *
     * @return
     */
    public String getRace() {
        return race;
    }

    /**
     *
     * @param race
     */
    public void setRace(String race) {
        this.race = race;
    }

    /**
     *
     */
    public void setRaceCaracteristiques() {
        switch (this.getRace()) {
            case RACELOUP:
                this.setPourcentAttaque(30.0f);
                this.setDegatsAttaque(3.0f);
                this.setPourcentEsquive(20.0f);
                this.setAbsorbe(2.0f);
                this.setPVieMax(20.0f);
                break;
            case RACEOURS:
                this.setPourcentAttaque(30.0f);
                this.setDegatsAttaque(5.0f);
                this.setPourcentEsquive(5.0f);
                this.setAbsorbe(3.0f);
                this.setPVieMax(40.0f);
                break;
            case RACEBUFFLE:
                this.setPourcentAttaque(20.0f);
                this.setDegatsAttaque(5.0f);
                this.setPourcentEsquive(0.0f);
                this.setAbsorbe(2.0f);
                this.setPVieMax(30.0f);
                break;
            case RACEJAGUAR:
                this.setPourcentAttaque(20.0f);
                this.setDegatsAttaque(2.0f);
                this.setPourcentEsquive(20.0f);
                this.setAbsorbe(1.0f);
                this.setPVieMax(20.0f);
                break;
            case RACEVACHE:
                this.setPourcentAttaque(20.0f);
                this.setDegatsAttaque(4.0f);
                this.setPourcentEsquive(0.0f);
                this.setAbsorbe(2.0f);
                this.setPVieMax(20.0f);
                break;
            case RACELAPIN:
                this.setPourcentAttaque(1.0f);
                this.setDegatsAttaque(0.1f);
                this.setPourcentEsquive(40.0f);
                this.setAbsorbe(0.5f);
                this.setPVieMax(5.0f);
                break;
            default: // UNDEFINED
                this.setPourcentAttaque(0.0f);
                this.setDegatsAttaque(0.0f);
                this.setPourcentEsquive(0.0f);
                this.setAbsorbe(0.0f);
                this.setPVieMax(0.0f);
                break;
        }
        this.setPVie(this.getPVieMax());
    }

    @Override
    public Integer saveToDatabase(Connection connection, Integer idSauvegarde) throws SQLException {
        Integer id = -1;
        Integer idRaceMonstre = raceMonstreSauvegarde(this, connection);
        Integer idPositionMonstre = this.getPosition().creationPositionElementsSauvegarde(this, idSauvegarde, connection);

        // CORRECTION : Il manquait "RETURNING id_monstre"
        String sql = """
        INSERT INTO monstre (
            pct_attaque, degats_max, pct_esquive,
            pts_resistance, pv_max, pv_actuels,id_point, 
            id_race_m
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        RETURNING id_monstre;
    """;

        Integer idMonstre = null;

        // CORRECTION : executeQuery est utilisé pour obtenir le RETURNING
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setFloat(1, this.getPourcentAttaque());
            pstmt.setFloat(2, this.getDegatsAttaque());
            pstmt.setFloat(3, this.getPourcentEsquive());
            pstmt.setFloat(4, this.getAbsorbe());
            pstmt.setFloat(5, this.getPVieMax());
            pstmt.setFloat(6, this.getPVie());
            pstmt.setInt(7, idPositionMonstre);
            pstmt.setInt(8, idRaceMonstre);
            // Ne pas appeler executeUpdate() si executeQuery() est utilisé
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    idMonstre = rs.getInt("id_monstre");
                }
            }
        }

        // CORRECTION : Il manquait l'exécution de cet INSERT
        if (idMonstre != null) {
            sql = """
                  INSERT INTO sauvegarde_monstre (id_sauvegarde, id_monstre)
                  VALUES (?,?);
                  """;

            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, idSauvegarde);
                pstmt.setInt(2, idMonstre);
                pstmt.executeUpdate(); // <-- CETTE LIGNE EST ESSENTIELLE
            }
        }
        return id;
    }

    private Integer raceMonstreSauvegarde(Monstre monstre, Connection connection) throws SQLException {
        Integer raceId = null;

        String sql = """
        INSERT INTO race_m (libelle_race)
        VALUES (?)
        ON CONFLICT (libelle_race) DO UPDATE 
        SET libelle_race = EXCLUDED.libelle_race
        RETURNING id_race_m;
    """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, monstre.getRace());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    raceId = rs.getInt("id_race_m");
                }
            }
        }

        return raceId;
    }

    @Override
    public void getFromDatabase(Connection connection, Integer id) {
    }

    /**
     * Crée et charge un Monstre depuis la base de données en utilisant son ID.
     * C'est une méthode "factory" statique.
     *
     * @param connection La connexion à la BDD.
     * @param idMonstre L'ID du monstre à charger.
     * @param world Le monde auquel ce monstre appartiendra.
     * @param pointsMap La map des points pré-chargés par le Monde.
     * @return Le Monstre chargé, ou null en cas d'échec.
     */
    public static Monstre loadFromDatabase(Connection connection, int idMonstre, World world, Map<Integer, Point2D> pointsMap) {
        String sqlMonDetails = """
            SELECT m.*, rm.libelle_race
            FROM monstre m
            JOIN race_m rm ON m.id_race_m = rm.id_race_m
            WHERE m.id_monstre = ?
        """;

        try (PreparedStatement pstmtDetails = connection.prepareStatement(sqlMonDetails)) {
            pstmtDetails.setInt(1, idMonstre);
            try (ResultSet rsDetails = pstmtDetails.executeQuery()) {
                if (rsDetails.next()) {
                    Monstre m = new Monstre(world); // Lier au monde fourni

                    // Récupérer et lier la position
                    int idPoint = rsDetails.getInt("id_point");
                    Point2D posData = pointsMap.get(idPoint);
                    Point2D realPos = (posData != null) ? new Point2D(posData.getX(), posData.getY(), m) : new Point2D(0, 0, m);
                    m.setPosition(realPos);
                    if (posData == null) {
                        System.err.println("Alerte: Point non trouvé pour le monstre " + idMonstre);
                    }

                    // Définir la race (initialise stats de base)
                    m.setRace(rsDetails.getString("libelle_race"));
                    m.setRaceCaracteristiques(); // Charge les stats de base

                    // Écraser stats avec celles sauvegardées
                    m.setPourcentAttaque(rsDetails.getFloat("pct_attaque"));
                    m.setDegatsAttaque(rsDetails.getFloat("degats_max"));
                    m.setPourcentEsquive(rsDetails.getFloat("pct_esquive"));
                    m.setAbsorbe(rsDetails.getFloat("pts_resistance"));
                    m.setPVieMax(rsDetails.getFloat("pv_max"));
                    m.setPVie(rsDetails.getFloat("pv_actuels"));

                    return m; // Renvoyer le monstre peuplé
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors du chargement du personnage " + idMonstre + ": " + ex.getMessage());
        }
        return null; // Renvoyer null si non trouvé ou erreur
    }

    /**
     * MÉTHODE STATIQUE (POUR DATABASETOOLS)
     */
    public static void removeAllFromSave(Connection connection, Integer idSauvegarde) throws SQLException {
        String sqlMon = "DELETE FROM sauvegarde_monstre WHERE id_sauvegarde = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sqlMon)) {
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
            Monstre.removeAllFromSave(connection, id);
        } catch (SQLException ex) {
            System.err.println("Erreur lors de la suppression (via instance) des monstres: " + ex.getMessage());
        }
    }

}
