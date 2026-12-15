package org.example.missionservice.feign;

import org.example.missionservice.model.Pilote;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "pilote-service")
public interface PiloteFeignClient {

    @GetMapping("/pilotes/{id}")
    Pilote getPilote(@PathVariable("id") Long id);

    @PutMapping("/pilotes/{id}/disponibilite")
    Pilote changerDisponibilite(@PathVariable("id") Long id, @RequestParam("disponible") boolean disponible);

    @PutMapping("/pilotes/{id}/heures")
    Pilote ajouterHeures(@PathVariable("id") Long id, @RequestParam("duree") double duree);
}