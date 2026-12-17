package com.clinic.turn.controller;

import com.clinic.turn.dto.RequestTurnDTO;
import com.clinic.turn.dto.ResponseTurnDTO;
import com.clinic.turn.service.ITurnService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/turns")
public class TurnController {
    private final ITurnService service;

    public TurnController(ITurnService service) {
        this.service = service;
    }

    @GetMapping("")
    public ResponseEntity<List<ResponseTurnDTO>> getAll(){
        return ResponseEntity.ok(service.getAllTurns());
    }

    @PostMapping("")
    public ResponseEntity<ResponseTurnDTO> save(@Valid @RequestBody RequestTurnDTO t){
        ResponseTurnDTO newTurn = service.save(t);
        return ResponseEntity.created(URI.create("/api/turns/" + newTurn.getId())).body(newTurn);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseTurnDTO> findById(@PathVariable Long id){
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/patient/{dni}")
    public ResponseEntity<List<ResponseTurnDTO>> findTurnsByPatientDni(@PathVariable String dni){
        List<ResponseTurnDTO> turns = service.findTurnsByDni(dni);
        return ResponseEntity.ok(turns);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseTurnDTO> update(@PathVariable Long id, @Valid @RequestBody RequestTurnDTO t){
        return ResponseEntity.ok(service.update(id, t));
    }
}
