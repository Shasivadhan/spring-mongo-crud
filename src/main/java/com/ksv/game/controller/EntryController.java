package com.ksv.game.controller;

import com.ksv.game.entity.Entry;
import com.ksv.game.service.HealthService;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entries")
public class EntryController {

    private final HealthService healthService;

    public EntryController(HealthService healthService) {
        this.healthService = healthService;
    }

    // GET /api/entries -> 200 OK (returns [] if none)
    @GetMapping
    public ResponseEntity<List<Entry>> getEntries() {
        return ResponseEntity.ok(healthService.getEntries());
    }

    // POST /api/entries -> 201 Created + Location + body
    @PostMapping
    public ResponseEntity<?> saveEntry(@RequestBody Entry entry) {
        Entry saved = healthService.saveEntry(entry); // returns saved entity with id
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    // GET /api/entries/{id} -> 200 OK or 400/404
    @GetMapping("/{id}")
    public ResponseEntity<?> getEntryById(@PathVariable String id) {
        // If your @Id is NOT a Mongo ObjectId, remove this check.
        if (!ObjectId.isValid(id)) {
            return error(HttpStatus.BAD_REQUEST, "Invalid id format: " + id);
        }
        return healthService.getEntryById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Entry not found with id: " + id));
    }

    // PUT /api/entries/{id} -> 200 OK (replaced) or 400/404
    @PutMapping("/{id}")
    public ResponseEntity<?> replace(@PathVariable String id, @RequestBody Entry incoming) {
        if (!ObjectId.isValid(id)) {
            return error(HttpStatus.BAD_REQUEST, "Invalid id format: " + id);
        }
        return healthService.replace(id, incoming)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Entry not found with id: " + id));
    }

    // DELETE /api/entries/{id} -> 204 No Content or 400/404
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable String id) {
        if (!ObjectId.isValid(id)) {
            return error(HttpStatus.BAD_REQUEST, "Invalid id format: " + id);
        }
        boolean deleted = healthService.deleteById(id);
        if (!deleted) {
            return error(HttpStatus.NOT_FOUND, "Entry not found with id: " + id);
        }
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/entries -> 204 No Content
    @DeleteMapping
    public ResponseEntity<Void> deleteAll() {
        healthService.deleteAll();
        return ResponseEntity.noContent().build();
    }

    // Consistent error body helper (no extra classes needed)
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
