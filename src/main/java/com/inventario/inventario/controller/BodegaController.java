package com.inventario.inventario.controller;

import com.inventario.inventario.model.Bodega;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;



@RestController
@RequestMapping("/api/bodegas")
public class BodegaController {

    private final WebClient.Builder webClientBuilder;

    @Value("${functions.Bodegas.url}")
    private String bodegasFunctionUrl;

    public BodegaController(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Bodega> getAllBodegas() {
        return webClientBuilder.build().get()
                .uri(bodegasFunctionUrl + "/bodegas")
                .retrieve()
                .bodyToFlux(Bodega.class);
    }
    
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Bodega> getBodegaById(@PathVariable int id) {
        return webClientBuilder.build().get()
                .uri(bodegasFunctionUrl + "/bodegas/" + id)
                .retrieve()
                .bodyToMono(Bodega.class);
    }

    @PostMapping
    public Mono<Bodega> creaBodega(@RequestBody Bodega bodega) {
        return webClientBuilder.build().post()
                .uri(bodegasFunctionUrl + "/bodegas")
                .bodyValue(bodega)
                .retrieve()
                .bodyToMono(Bodega.class);
    }

    @PutMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Bodega> updateBodega(@PathVariable int id, @RequestBody Bodega bodega) {
        return webClientBuilder.build().put()
                .uri(bodegasFunctionUrl + "/bodegas/" + id)
                .body(Mono.just(bodega), Bodega.class)
                .retrieve()
                .bodyToMono(Bodega.class);
    }
    
    @DeleteMapping(value = "/{id}")
    public Mono<Void> deleteBodega(@PathVariable int id) {
        return webClientBuilder.build().delete()
                .uri(bodegasFunctionUrl + "/bodegas/" + id)
                .retrieve()
                .bodyToMono(Void.class);
    }
}
