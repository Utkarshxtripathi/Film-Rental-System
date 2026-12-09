package com.filmrental.controller;

import java.util.List;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.filmrental.dto.Dtos;
import com.filmrental.service.ActorService;

@Validated
@RestController
@RequestMapping("/api/actors")
public class ActorController {
    private final ActorService service;
    public ActorController(ActorService service) { this.service = service; }

    @GetMapping public Dtos.Page<Dtos.Actor> list(@RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int page, @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) { return service.list(search, page, size); }

    @GetMapping("/{recordKey}") public Dtos.Actor get(@PathVariable String recordKey) { return service.find(recordKey); }

    @GetMapping("/{recordKey}/films") public List<Dtos.FilmCredit> films(@PathVariable String recordKey) { return service.films(recordKey); }
}
