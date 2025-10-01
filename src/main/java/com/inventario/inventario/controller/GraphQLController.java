package com.inventario.inventario.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class GraphQLController {

        private final WebClient.Builder webClientBuilder;
        // private final ObjectMapper objectMapper;
        private final String productosFunctionUrl;
        private final String bodegasFunctionUrl;

        public GraphQLController(WebClient.Builder webClientBuilder,
                        ObjectMapper objectMapper,
                        @Value("${functions.ProductosGraphQL.url}") String productosFunctionUrl,
                        @Value("${functions.BodegasGraphQL.url}") String bodegasFunctionUrl) {
                this.webClientBuilder = webClientBuilder;
                // this.objectMapper = objectMapper;
                this.productosFunctionUrl = productosFunctionUrl;
                this.bodegasFunctionUrl = bodegasFunctionUrl;
        }

        // --- Queries (Leer) ---
        @QueryMapping
        public Mono<Object> productos() {
                String queryPayload = "{\"query\":\"query{productos{id nombre precio stock idBodega}}\"}";
                return webClientBuilder.build().post()
                                .uri(productosFunctionUrl)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(queryPayload)
                                .retrieve()
                                .bodyToMono(Object.class);
        }

        @QueryMapping
        public Mono<Object> productoById(@Argument int id) {
                Map<String, Object> variables = Collections.singletonMap("id", id);
                Map<String, Object> queryPayload = new LinkedHashMap<>();
                queryPayload.put("query",
                                "query($id: Int!) { productoById(id: $id) { id nombre descripcion precio stock idBodega } }");
                queryPayload.put("variables", variables);

                return webClientBuilder.build().post()
                                .uri(productosFunctionUrl)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(queryPayload)
                                .retrieve()
                                .bodyToMono(Object.class);
        }

        @QueryMapping
        public Mono<Object> bodegaById(@Argument int id) {
                Map<String, Object> variables = Collections.singletonMap("id", id);
                Map<String, Object> queryPayload = new LinkedHashMap<>();
                queryPayload.put("query", "query($id: ID!) { bodegaById(id: $id) { id nombre direccion capacidad } }");
                queryPayload.put("variables", variables);

                return webClientBuilder.build().post()
                                .uri(bodegasFunctionUrl + "/graphql")
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(queryPayload)
                                .retrieve()
                                .bodyToMono(Object.class);
        }

        @QueryMapping
        public Mono<Object> bodegas() {
                String queryPayload = "{\"query\":\"query{bodegas{id nombre direccion capacidad}}\"}";
                return webClientBuilder.build().post()
                                .uri(bodegasFunctionUrl)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(queryPayload)
                                .retrieve()
                                .bodyToMono(Object.class);
        }

        // --- Mutaciones (Escribir) ---
        @MutationMapping
public Mono<Object> createProducto(@Argument Map<String, Object> producto) {
    Map<String, Object> variables = Collections.singletonMap("producto", producto);
    Map<String, Object> mutationPayload = new LinkedHashMap<>();
    mutationPayload.put("query",
            "mutation($producto: ProductoInput!) { createProducto(producto: $producto) { id nombre descripcion precio stock idBodega } }");
    mutationPayload.put("variables", variables);

    return webClientBuilder.build().post()
            .uri(productosFunctionUrl)
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .bodyValue(mutationPayload)
            .retrieve()
            .bodyToMono(Object.class)
            .onErrorResume(throwable -> {
                // Si la excepción es de tipo WebClientResponseException, extrae el cuerpo del error
                if (throwable instanceof org.springframework.web.reactive.function.client.WebClientResponseException) {
                    org.springframework.web.reactive.function.client.WebClientResponseException ex = 
                        (org.springframework.web.reactive.function.client.WebClientResponseException) throwable;
                    
                    // Aquí puedes registrar el mensaje de error exacto
                    System.err.println("Error de la función de Azure: " + ex.getResponseBodyAsString());
                    
                    // Retorna un nuevo error con el mensaje detallado del backend
                    return Mono.error(new RuntimeException("Error en la función de Azure (" + ex.getStatusCode() + "): " + ex.getResponseBodyAsString()));
                }
                
                // Si es otro tipo de error, lo maneja de forma genérica
                return Mono.error(new RuntimeException("Error inesperado en el BFF: " + throwable.getMessage()));
            });
}

        @MutationMapping
        public Mono<Object> createBodega(@Argument Map<String, Object> bodega) {
                Map<String, Object> variables = Collections.singletonMap("bodega", bodega);
                Map<String, Object> mutationPayload = new LinkedHashMap<>();
                mutationPayload.put("query",
                                "mutation($bodega: BodegaInput!) { createBodega(bodega: $bodega) { id nombre direccion capacidad } }");
                mutationPayload.put("variables", variables);

                return webClientBuilder.build().post()
                                .uri(bodegasFunctionUrl)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON)
                                .bodyValue(mutationPayload)
                                .retrieve()
                                .bodyToMono(Object.class);
        }

        // Agrega aquí el resto de las mutaciones (updateProducto, deleteProducto, etc.)
}