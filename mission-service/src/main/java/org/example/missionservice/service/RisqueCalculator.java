package org.example.missionservice.service;

import org.example.missionservice.entities.NiveauRisque;
import org.example.missionservice.model.Drone;
import org.example.missionservice.model.Pilote;
import org.springframework.stereotype.Component;

// Calcul déterministe du score de risque d'une mission (0 à 100)
// Score = 30 x (aller-retour + 20 %) / autonomie
//       + 20 x poids / charge max
//       + 30 x vent / vent max
//       + points selon l'expérience du pilote
@Component
public class RisqueCalculator {

    public static final double MARGE_SECURITE = 1.2;   // +20 % de batterie

    public int calculerScore(Drone drone, Pilote pilote,
                             double distanceKm, double poidsKg, double ventKmh) {

        double distanceNecessaire = 2 * distanceKm * MARGE_SECURITE;

        double risqueAutonomie = 30 * (distanceNecessaire / drone.getAutonomieKm());
        double risqueCharge    = 20 * (poidsKg / drone.getChargeUtileMaxKg());
        double risqueVent      = 30 * (ventKmh / drone.getVentMaxKmh());
        double risquePilote    = pointsPilote(pilote.getHeuresVol());

        long score = Math.round(risqueAutonomie + risqueCharge + risqueVent + risquePilote);
        return (int) Math.min(score, 100);
    }

    // Un pilote peu expérimenté augmente le risque
    private double pointsPilote(Double heuresVol) {
        double h = heuresVol == null ? 0 : heuresVol;
        if (h < 100)  return 20;
        if (h <= 300) return 10;
        return 0;
    }

    public NiveauRisque niveau(int score) {
        if (score < 30)  return NiveauRisque.FAIBLE;
        if (score <= 60) return NiveauRisque.MOYEN;
        return NiveauRisque.ELEVE;
    }
}