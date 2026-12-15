package org.example.agentservice.feign;

import org.example.agentservice.model.Drone;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "drone-service")
public interface DroneFeignClient {

    @GetMapping("/drones/disponibles")
    List<Drone> dronesDisponibles();

    @GetMapping("/drones/{id}")
    Drone getDrone(@PathVariable("id") Long id);
}