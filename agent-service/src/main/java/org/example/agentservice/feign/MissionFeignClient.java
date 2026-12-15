package org.example.agentservice.feign;

import org.example.agentservice.model.Anomalie;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "mission-service")
public interface MissionFeignClient {

    @GetMapping("/anomalies/critiques")
    List<Anomalie> anomaliesCritiques();
}