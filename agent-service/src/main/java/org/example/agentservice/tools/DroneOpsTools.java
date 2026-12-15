package org.example.agentservice.tools;

import lombok.RequiredArgsConstructor;
import org.example.agentservice.feign.DroneFeignClient;
import org.example.agentservice.feign.MissionFeignClient;
import org.example.agentservice.feign.PiloteFeignClient;
import org.example.agentservice.model.Anomalie;
import org.example.agentservice.model.Drone;
import org.example.agentservice.model.Pilote;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

// Les outils que Gemini peut appeler (boucle ReAct)
// 3 outils Feign (données réelles) + 2 outils de calcul déterministe
@Component
@RequiredArgsConstructor
public class DroneOpsTools {

    private static final double MARGE_SECURITE = 1.2;   // +20 % de batterie (règle R5)

    private final DroneFeignClient droneClient;
    private final PiloteFeignClient piloteClient;
    private final MissionFeignClient missionClient;

    // ===================== OUTILS FEIGN (données réelles) =====================

    @Tool(description = "Liste les drones de la flotte SkyGuard actuellement DISPONIBLES, "
            + "avec leur id, référence, modèle, autonomie (km), charge utile max (kg) et vent max (km/h). "
            + "Utiliser cet outil quand l'utilisateur demande quels drones sont libres ou disponibles.")
    public List<Drone> dronesDisponibles() {
        return droneClient.dronesDisponibles();
    }

    @Tool(description = "Liste les pilotes DISPONIBLES qui possèdent un type de licence donné, "
            + "avec leur id, nom, prénom et heures de vol. "
            + "Utiliser pour savoir quel pilote peut réaliser une mission.")
    public List<Pilote> pilotesCertifies(
            @ToolParam(description = "Type de licence : INSPECTION (lignes électriques, parcs solaires), "
                    + "AGRICOLE (oliveraies, cultures) ou CARTOGRAPHIE") String typeLicence) {
        return piloteClient.pilotesCertifies(typeLicence.toUpperCase());
    }

    @Tool(description = "Liste les anomalies de gravité CRITIQUE détectées lors des inspections "
            + "et pas encore traitées (description, localisation, id de la mission).")
    public List<Anomalie> anomaliesCritiques() {
        return missionClient.anomaliesCritiques();
    }

    // ===================== OUTILS DE CALCUL DÉTERMINISTE =====================

    @Tool(description = "Vérifie si un drone a assez d'autonomie pour une mission (aller-retour + 20 % de marge). "
            + "Renvoie la distance nécessaire, l'autonomie du drone et la marge restante en km. "
            + "Toujours utiliser cet outil pour toute question d'autonomie, ne jamais calculer soi-même.")
    public String verifierAutonomie(
            @ToolParam(description = "Identifiant (id) du drone") Long droneId,
            @ToolParam(description = "Distance aller simple de la mission, en km") double distanceKm) {

        Drone d = droneClient.getDrone(droneId);
        double necessaire = 2 * distanceKm * MARGE_SECURITE;
        double marge = d.getAutonomieKm() - necessaire;

        return String.format(
                "Drone %s : distance nécessaire %.1f km (aller-retour + 20 %%), autonomie %.1f km. %s",
                d.getReference(), necessaire, d.getAutonomieKm(),
                marge >= 0
                        ? String.format("FAISABLE, marge restante %.1f km.", marge)
                        : String.format("NON FAISABLE, il manque %.1f km.", -marge));
    }

    @Tool(description = "Calcule le score de risque (0 à 100) d'une mission selon la formule SkyGuard : "
            + "autonomie, charge, vent et expérience du pilote. Renvoie le score, le niveau "
            + "(FAIBLE < 30, MOYEN 30-60, ELEVE > 60) et le détail du calcul. "
            + "Toujours utiliser cet outil pour évaluer un risque, ne jamais l'estimer soi-même.")
    public String calculerScoreRisque(
            @ToolParam(description = "Identifiant (id) du drone") Long droneId,
            @ToolParam(description = "Identifiant (id) du pilote") Long piloteId,
            @ToolParam(description = "Distance aller simple de la mission, en km") double distanceKm,
            @ToolParam(description = "Poids de l'équipement embarqué, en kg") double poidsKg,
            @ToolParam(description = "Vitesse du vent prévue, en km/h") double ventKmh) {

        Drone d = droneClient.getDrone(droneId);
        Pilote p = piloteClient.getPilote(piloteId);

        // Même formule que RisqueCalculator de mission-service (section 3.1 du cahier des charges)
        double rAutonomie = 30 * (2 * distanceKm * MARGE_SECURITE / d.getAutonomieKm());
        double rCharge    = 20 * (poidsKg / d.getChargeUtileMaxKg());
        double rVent      = 30 * (ventKmh / d.getVentMaxKmh());
        double h = p.getHeuresVol() == null ? 0 : p.getHeuresVol();
        double rPilote    = h < 100 ? 20 : (h <= 300 ? 10 : 0);

        int score = (int) Math.min(100, Math.round(rAutonomie + rCharge + rVent + rPilote));
        String niveau = score < 30 ? "FAIBLE" : (score <= 60 ? "MOYEN" : "ELEVE");

        return String.format(
                "Score de risque : %d/100 (%s). Détail : autonomie %.1f + charge %.1f + vent %.1f + pilote %.0f. "
                        + "Drone %s, pilote %s %s (%.0f h de vol).%s",
                score, niveau, rAutonomie, rCharge, rVent, rPilote,
                d.getReference(), p.getPrenom(), p.getNom(), h,
                niveau.equals("ELEVE") ? " Validation ADMIN obligatoire." : "");
    }
}

