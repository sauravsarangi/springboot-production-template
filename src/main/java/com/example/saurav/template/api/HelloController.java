package com.example.saurav.template.api;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class HelloController {

    /**
     * Example:
     *  GET /api/v1/hello?name=Saurav
     * If name is missing -> defaults to "world"
     */
    @GetMapping("/hello")
    public Map<String, Object> hello(
            @RequestParam(name = "name", defaultValue = "world") String name
    ) {
        return Map.of(
                "message", "hello " + name
        );
    }

    /**
     * Example:
     *  POST /api/v1/echo
     *  Body: {"any":"json","is":"ok"}
     */
    @PostMapping(value = "/echo", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> echo(@RequestBody Map<String, Object> body) {
        return Map.of(
                "echo", body
        );
    }

    /**
     * Example:
     *  GET /api/v1/validate?value=abc
     * If value is blank -> 400 (validation error)
     */
    @GetMapping("/validate")
    public Map<String, Object> validate(
            @RequestParam(name = "value") @NotBlank String value
    ) {
        return Map.of(
                "value", value
        );
    }
}
