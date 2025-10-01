package com.inventario.inventario.controller;

import com.inventario.inventario.model.Producto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;



@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final WebClient.Builder webClientBuilder;

    @Value("${functions.productos.url}")
    private String productosFunctionUrl;

    public ProductoController(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<Producto> getAllProductos() {
        return webClientBuilder.build().get()
                .uri(productosFunctionUrl + "/productos")
                .retrieve()
                .bodyToFlux(Producto.class);
    }
    
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Producto> getProductoById(@PathVariable int id) {
        return webClientBuilder.build().get()
                .uri(productosFunctionUrl + "/productos/" + id)
                .retrieve()
                .bodyToMono(Producto.class);
    }

    @PostMapping
    public Mono<Producto> creaProducto(@RequestBody Producto producto) {
        return webClientBuilder.build().post()
                .uri(productosFunctionUrl + "/productos")
                .bodyValue(producto)
                .retrieve()
                .bodyToMono(Producto.class);
    }

    @PutMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Producto> updateProducto(@PathVariable int id, @RequestBody Producto producto) {
        return webClientBuilder.build().put()
                .uri(productosFunctionUrl + "/productos/" + id)
                .body(Mono.just(producto), Producto.class)
                .retrieve()
                .bodyToMono(Producto.class);
    }
    
    @DeleteMapping(value = "/{id}")
    public Mono<Void> deleteProducto(@PathVariable int id) {
        return webClientBuilder.build().delete()
                .uri(productosFunctionUrl + "/productos/" + id)
                .retrieve()
                .bodyToMono(Void.class);
    }
}