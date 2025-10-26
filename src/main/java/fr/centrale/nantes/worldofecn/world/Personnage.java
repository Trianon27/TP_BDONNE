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
public class Personnage extends Creature {

    private static final String RACEHUMAIN = "Humain";
    private static final String RACENAIN = "Nain";
    private static final String RACEELFE = "Elfe";
    private static final String RACEGOBELIN = "Gobelin";
    private static final String RACETROLL = "Troll";

    private static final String METIERGUERRIER = "Guerrier";
    private static final String METIERARCHER = "Archer";
    private static final String METIERARBALETRIER = "Arbaletrier";
    private static final String METIERMAGE = "Mage";
    private static final String METIERPRETRE = "Pretre";
    private static final String METIERPALADIN = "Paladin";
    private static final String METIERVOLEUR = "Voleur";
    private static final String METIERPAYSAN = "Paysan";

    private String race;
    private String metier;

    private float pourcentParade;
    private float valeurParade;
    private float pMagieMax;
    private float pMagie;
    private float portee;

    private int nbFleches;

    private static List<String> racesList;
    private static List<String> metiersList;

    /**
     *
     */
    public static void init() {
        racesList = new ArrayList<String>();
        racesList.add(RACEHUMAIN);
        racesList.add(RACENAIN);
        racesList.add(RACEELFE);
        racesList.add(RACEGOBELIN);
        racesList.add(RACETROLL);

        metiersList = new ArrayList<String>();
        metiersList.add(METIERGUERRIER);
        metiersList.add(METIERARCHER);
        metiersList.add(METIERARBALETRIER);
        metiersList.add(METIERMAGE);
        metiersList.add(METIERPRETRE);
        metiersList.add(METIERPALADIN);
        metiersList.add(METIERVOLEUR);
        metiersList.add(METIERPAYSAN);
    }

    /**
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
     * @return
     */
    public static int getNbMetiers() {
        if (metiersList != null) {
            return metiersList.size();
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
     * @param metier
     * @return
     */
    public static String intToMetier(int metier) {
        if (metier < metiersList.size()) {
            return metiersList.get(metier);
        }
        return "";
    }

    /**
     *
     * @param world
     */
    public Personnage(World world) {
        super(world);
        this.race = UNDEFINED;
        this.metier = UNDEFINED;
        this.nbFleches = 0;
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
        if ((this.race == null) || (this.race.equals(ElementDeJeu.UNDEFINED))) {
            this.race = race;
            setRaceCaracteristiques();
        }
    }

    /**
     *
     * @return
     */
    public String getMetier() {
        return metier;
    }

    /**
     *
     * @param metier
     */
    public void setMetier(String metier) {
        if ((this.metier == null) || (this.metier.equals(ElementDeJeu.UNDEFINED))) {
            this.metier = metier;
            ensureCompatibility();
            addMetierCaracteristiques();
        }
    }

    /**
     *
     * @return
     */
    public float getPourcentParade() {
        return pourcentParade;
    }

    /**
     *
     * @param pourcentParade
     */
    public void setPourcentParade(float pourcentParade) {
        this.pourcentParade = pourcentParade;
    }

    /**
     *
     * @return
     */
    public float getValeurParade() {
        return valeurParade;
    }

    /**
     *
     * @param valeurParade
     */
    public void setValeurParade(float valeurParade) {
        this.valeurParade = valeurParade;
    }

    /**
     *
     * @return
     */
    public float getPMagieMax() {
        return pMagieMax;
    }

    /**
     *
     * @param pMagieMax
     */
    public void setPMagieMax(float pMagieMax) {
        this.pMagieMax = pMagieMax;
    }

    /**
     *
     * @return
     */
    public float getPMagie() {
        return pMagie;
    }

    /**
     *
     * @param pMagie
     */
    public void setPMagie(float pMagie) {
        this.pMagie = pMagie;
    }

    /**
     *
     * @return
     */
    public float getPortee() {
        return portee;
    }

    /**
     *
     * @param portee
     */
    public void setPortee(float portee) {
        this.portee = portee;
    }

    /**
     *
     * @return
     */
    public int getNbFleches() {
        return nbFleches;
    }

    /**
     *
     * @param nbFleches
     */
    public void setNbFleches(int nbFleches) {
        this.nbFleches = nbFleches;
    }

    /**
     * Ensure compatibility between race and metier
     */
    private void ensureCompatibility() {
        switch (this.getMetier()) {
            case METIERGUERRIER:
                // Pas de restruction
                break;
            case METIERARCHER:
                switch (this.getRace()) {
                    case RACENAIN:
                        this.metier = METIERARBALETRIER;
                        break;
                    case RACETROLL:
                        this.metier = METIERGUERRIER;
                        break;
                }
                break;
            case METIERARBALETRIER:
                switch (this.getRace()) {
                    case RACEELFE:
                    case RACEGOBELIN:
                        this.metier = METIERARCHER;
                        break;
                }
                break;
            case METIERMAGE:
                switch (this.getRace()) {
                    case RACENAIN:
                    case RACEGOBELIN:
                    case RACETROLL:
                        this.metier = METIERPRETRE;
                        break;
                }
                break;
            case METIERPRETRE:
                // Aucune restriction
                break;
            case METIERPALADIN:
                switch (this.getRace()) {
                    case RACEHUMAIN:
                        break;
                    default:
                        this.metier = METIERGUERRIER;
                        break;
                }
                break;
            case METIERVOLEUR:
                switch (this.getRace()) {
                    case RACETROLL:
                        this.metier = METIERGUERRIER;
                        break;
                }
                break;
            case METIERPAYSAN:
                // Aucune restriction
                break;
        }
    }

    private void setRaceCaracteristiques() {
        switch (this.getRace()) {
            case RACEHUMAIN:
                this.setPourcentAttaque(30.0f);
                this.setDegatsAttaque(2.0f);
                this.setPourcentParade(10.0f);
                this.setValeurParade(0.0f);
                this.setPourcentEsquive(10.0f);
                this.setAbsorbe(0.0f);
                this.setPVieMax(20.0f);
                this.setPMagieMax(20.0f);
                this.setPortee(1.0f);
                break;
            case RACENAIN:
                this.setPourcentAttaque(40.0f);
                this.setDegatsAttaque(3.0f);
                this.setPourcentParade(10.0f);
                this.setValeurParade(1.0f);
                this.setPourcentEsquive(0.0f);
                this.setAbsorbe(1.0f);
                this.setPVieMax(25.0f);
                this.setPMagieMax(10.0f);
                this.setPortee(1.0f);
                break;
            case RACEELFE:
                this.setPourcentAttaque(25.0f);
                this.setDegatsAttaque(2.0f);
                this.setPourcentParade(15.0f);
                this.setValeurParade(0.0f);
                this.setPourcentEsquive(20.0f);
                this.setAbsorbe(0.0f);
                this.setPVieMax(30.0f);
                this.setPMagieMax(30.0f);
                this.setPortee(1.0f);
                break;
            case RACEGOBELIN:
                this.setPourcentAttaque(30.0f);
                this.setDegatsAttaque(2.0f);
                this.setPourcentParade(10.0f);
                this.setValeurParade(0.0f);
                this.setPourcentEsquive(10.0f);
                this.setAbsorbe(0.0f);
                this.setPVieMax(30.0f);
                this.setPMagieMax(10.0f);
                this.setPortee(1.0f);
                break;
            case RACETROLL:
                this.setPourcentAttaque(40.0f);
                this.setDegatsAttaque(4.0f);
                this.setPourcentParade(0.0f);
                this.setValeurParade(0.0f);
                this.setPourcentEsquive(0.0f);
                this.setAbsorbe(2.0f);
                this.setPVieMax(30.0f);
                this.setPMagieMax(0.0f);
                this.setPortee(1.0f);
                break;
            default: // UNDEFINED
                this.setPourcentAttaque(0.0f);
                this.setDegatsAttaque(0.0f);
                this.setPourcentParade(0.0f);
                this.setValeurParade(0.0f);
                this.setPourcentEsquive(0.0f);
                this.setAbsorbe(0.0f);
                this.setPVieMax(0.0f);
                this.setPMagieMax(0.0f);
                this.setPortee(1.0f);
                break;
        }
        this.setPVie(this.getPVieMax());
        this.setPMagie(this.getPMagieMax());
    }

    private void addMetierCaracteristiques() {
        switch (this.getMetier()) {
            case METIERGUERRIER:
                this.setPourcentAttaque(this.getPourcentAttaque() + 10.0f);
                this.setDegatsAttaque(this.getDegatsAttaque() + 2.0f);
                this.setPourcentParade(this.getPourcentParade() + 20.0f);
                this.setValeurParade(this.getValeurParade() + 5.0f);
                this.setPVieMax(this.getPVieMax() + 5.0f);
                break;
            case METIERARCHER:
                this.setPourcentAttaque(this.getPourcentAttaque() + 10.0f);
                this.setDegatsAttaque(this.getDegatsAttaque() + 1.0f);
                this.setPortee(3.0f);
                break;
            case METIERARBALETRIER:
                this.setPourcentAttaque(this.getPourcentAttaque() + 10.0f);
                this.setDegatsAttaque(this.getDegatsAttaque() + 3.0f);
                this.setPortee(3.0f);
                break;
            case METIERMAGE:
                this.setPortee(4.0f);
                break;
            case METIERPRETRE:
                this.setPortee(3.0f);
                break;
            case METIERPALADIN:
                this.setPourcentAttaque(this.getPourcentAttaque() + 5.0f);
                this.setDegatsAttaque(this.getDegatsAttaque() + 2.0f);
                this.setPourcentParade(this.getPourcentParade() + 20.0f);
                this.setValeurParade(this.getValeurParade() + 5.0f);
                this.setPVieMax(this.getPVieMax() + 5.0f);
                this.setPortee(2.5f);
                break;
            case METIERVOLEUR:
                this.setPourcentAttaque(this.getPourcentAttaque() + 15.0f);
                this.setDegatsAttaque(this.getDegatsAttaque() + 1.0f);
                this.setPVieMax(this.getPVieMax() + 5.0f);
                break;
            case METIERPAYSAN:
                this.setAbsorbe(this.getAbsorbe() + 5.0f);
                this.setPVieMax(this.getPVieMax() + 5.0f);
                break;
            default: // UNDEFINED
                break;
        }
        this.setPVie(this.getPVieMax());
        this.setPMagie(this.getPMagieMax());
    }

    /**
     *
     * @param connection
     * @param idSauvegarde
     * @return
     * @throws SQLException
     */
    @Override
    public Integer saveToDatabase(Connection connection, Integer idSauvegarde) throws SQLException {
        Integer id = -1;
        Integer idRaceHumanoide = raceHumanoideSauvegarde(this, connection);
        Integer idMetierHumanoide = metierHumanoideSauvegarde(this, connection);
        Integer idPositionHumanoide = this.getPosition().creationPositionElementsSauvegarde((ElementDeJeu) this, idSauvegarde, connection);
        String sql = """
                        INSERT INTO humanoide (
                        pct_attaque, degats_max, pct_parade, pts_parade,
                        pct_esquive, pts_resistance, pv_max, pv_actuels, pm_max,
                        pm_actuels, portee, nb_fleches, id_point, id_race_h, id_metier
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        RETURNING id_humanoide;
                    """;

        Integer idHumanoide = null;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setFloat(1, this.getPourcentAttaque());
            pstmt.setFloat(2, this.getDegatsAttaque());
            pstmt.setFloat(3, this.getPourcentParade());
            pstmt.setFloat(4, this.getValeurParade());
            pstmt.setFloat(5, this.getPourcentEsquive());
            pstmt.setFloat(6, this.getAbsorbe());
            pstmt.setFloat(7, this.getPVieMax());
            pstmt.setFloat(8, this.getPVie());
            pstmt.setFloat(9, this.getPMagieMax());
            pstmt.setFloat(10, this.getPMagie());
            pstmt.setFloat(11, this.getPortee());
            pstmt.setInt(12, this.getNbFleches());
            pstmt.setInt(13, idPositionHumanoide);
            pstmt.setInt(14, idRaceHumanoide);
            pstmt.setInt(15, idMetierHumanoide);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    idHumanoide = rs.getInt("id_humanoide");
                }
            }
        }

        // CORRECTION : Il manquait l'exécution de cet INSERT
        if (idHumanoide != null) {
            sql = """
                  INSERT INTO sauvegarde_humanoide (id_sauvegarde, id_hum)
                  VALUES (?,?);
                  """;

            try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
                pstmt.setInt(1, idSauvegarde);
                pstmt.setInt(2, idHumanoide);
                pstmt.executeUpdate(); // <-- CETTE LIGNE EST ESSENTIELLE
            }
        }

        return id;
    }

    private Integer raceHumanoideSauvegarde(Personnage p, Connection connection) throws SQLException {
        Integer raceId = null;

        String sql = """
        INSERT INTO race_h (libelle_race)
        VALUES (?)
        ON CONFLICT (libelle_race) DO UPDATE 
        SET libelle_race = EXCLUDED.libelle_race
        RETURNING id_race_h;
    """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, p.getRace());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    raceId = rs.getInt("id_race_h");
                }
            }
        }

        return raceId;
    }

    private Integer metierHumanoideSauvegarde(Personnage p, Connection connection) throws SQLException {
        Integer metierId = null;

        String sql = """
        INSERT INTO metier (libelle_metier)
        VALUES (?)
        ON CONFLICT (libelle_metier) DO UPDATE 
        SET libelle_metier = EXCLUDED.libelle_metier
        RETURNING id_metier;
    """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, p.getMetier());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    metierId = rs.getInt("id_metier");
                }
            }
        }

        return metierId;
    }

    @Override
    public void getFromDatabase(Connection connection, Integer idSauvegarde) {

    }

    public static Personnage loadFromDatabase(Connection connection, int idHum, World world, Map<Integer, Point2D> pointsMap) {
        String sqlHumDetails = """
            SELECT h.*, rh.libelle_race, m.libelle_metier
            FROM humanoide h
            JOIN race_h rh ON h.id_race_h = rh.id_race_h
            JOIN metier m ON h.id_metier = m.id_metier
            WHERE h.id_humanoide = ?
        """;

        try (PreparedStatement pstmtDetails = connection.prepareStatement(sqlHumDetails)) {
            pstmtDetails.setInt(1, idHum);
            try (ResultSet rsDetails = pstmtDetails.executeQuery()) {
                if (rsDetails.next()) {
                    Personnage p = new Personnage(world); // Lier au monde fourni

                    // Récupérer et lier la position
                    int idPoint = rsDetails.getInt("id_point");
                    Point2D posData = pointsMap.get(idPoint);
                    Point2D realPos = (posData != null) ? new Point2D(posData.getX(), posData.getY(), p) : new Point2D(0, 0, p);
                    p.setPosition(realPos);
                    if (posData == null) {
                        System.err.println("Alerte: Point non trouvé pour l'humanoïde " + idHum);
                    }

                    // Définir race et métier (initialise stats de base)
                    p.setRace(rsDetails.getString("libelle_race"));
                    p.setMetier(rsDetails.getString("libelle_metier"));

                    // Écraser stats avec celles sauvegardées
                    p.setPourcentAttaque(rsDetails.getFloat("pct_attaque"));
                    p.setDegatsAttaque(rsDetails.getFloat("degats_max"));
                    p.setPourcentParade(rsDetails.getFloat("pct_parade"));
                    p.setValeurParade(rsDetails.getFloat("pts_parade"));
                    p.setPourcentEsquive(rsDetails.getFloat("pct_esquive"));
                    p.setAbsorbe(rsDetails.getFloat("pts_resistance"));
                    p.setPVieMax(rsDetails.getFloat("pv_max"));
                    p.setPVie(rsDetails.getFloat("pv_actuels"));
                    p.setPMagieMax(rsDetails.getFloat("pm_max"));
                    p.setPMagie(rsDetails.getFloat("pm_actuels"));
                    p.setPortee(rsDetails.getFloat("portee"));
                    p.setNbFleches(rsDetails.getInt("nb_fleches"));

                    return p; // Renvoyer le personnage peuplé
                }
            }
        } catch (SQLException ex) {
            System.err.println("Erreur lors du chargement du personnage " + idHum + ": " + ex.getMessage());
        }
        return null; // Renvoyer null si non trouvé ou erreur
    }

    /**
     * MÉTHODE STATIQUE (POUR DATABASETOOLS) Supprime TOUS les personnages
     * (humanoïdes) liés à un ID de sauvegarde spécifique. C'est la méthode que
     * DatabaseTools DOIT appeler.
     * @param connection
     * @param idSauvegarde
     * @throws java.sql.SQLException
     */
    public static void removeAllFromSave(Connection connection, Integer idSauvegarde) throws SQLException {
        String sqlHum = "DELETE FROM sauvegarde_humanoide WHERE id_sauvegarde = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sqlHum)) {
            pstmt.setInt(1, idSauvegarde);
            pstmt.executeUpdate();
        }
        // L'exception (SQLException) est levée pour que DatabaseTools la gère
    }

    /**
     * MÉTHODE D'INSTANCE (DE LA CLASSE ABSTRAITE) Implémentation obligatoire à
     * cause de la classe abstraite.
     *
     * @param connection
     * @param id L'ID (interprété comme id_sauvegarde, selon notre logique)
     */
    @Override
    public void removeFromDatabase(Connection connection, Integer id) {
        // "Pont" : Cette méthode d'instance appelle la méthode statique.
        try {
            Personnage.removeAllFromSave(connection, id);
        } catch (SQLException ex) {
            // Puisque la méthode abstraite ne lève pas (throws) SQLException,
            // nous devons la capturer (catch) ici.
            System.err.println("Erreur lors de la suppression (via instance) des humanoïdes: " + ex.getMessage());
        }
    }

}
