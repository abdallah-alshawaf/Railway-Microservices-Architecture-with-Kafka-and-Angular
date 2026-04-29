package com.railway.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "TRAIN-SERVICE")
public interface TrainClient {
    @GetMapping("/api/trains/{id}/availability")
    boolean checkAvailability(@PathVariable("id") Long id, @RequestParam(name = "seats", defaultValue = "1") Integer seats);
}

