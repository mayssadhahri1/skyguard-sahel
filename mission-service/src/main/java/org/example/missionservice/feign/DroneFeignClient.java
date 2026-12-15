package org.example.missionservice.feign;

import org.example.missionservice.model.Drone;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "drone-service")
public interface DroneFeignClient {

    @GetMapping("/drones/{id}")
    Drone getDrone(@PathVariable("id") Long id);

    @PutMapping("/drones/{id}/etat")
    Drone changerEtat(@PathVariable("id") Long id, @RequestParam("etat") String etat);

    @PutMapping("/drones/{id}/heures")
    Drone ajouterHeures(@PathVariable("id") Long id, @RequestParam("duree") double duree);
}