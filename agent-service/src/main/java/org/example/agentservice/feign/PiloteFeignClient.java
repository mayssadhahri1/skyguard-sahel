package org.example.agentservice.feign;

import org.example.agentservice.model.Pilote;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "pilote-service")
public interface PiloteFeignClient {

    @GetMapping("/pilotes/certifies")
    List<Pilote> pilotesCertifies(@RequestParam("type") String type);

    @GetMapping("/pilotes/{id}")
    Pilote getPilote(@PathVariable("id") Long id);
}