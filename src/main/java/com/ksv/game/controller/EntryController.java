package com.ksv.game.controller;

import com.ksv.game.entity.Entry;
import com.ksv.game.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Entries", description = "CRUD for Entry (custom paths)")
@RestController
@RequestMapping("/new") // base path unchanged
public class EntryController {

    private final HealthService healthService;

    public EntryController(HealthService healthService) {
        this.healthService = healthService;
    }

    // GET /new/list  -> 200 OK (returns [] if none)
    @Operation(summary = "List all entries")
    @GetMapping("/list")
    public ResponseEntity<List<Entry>> list() {
        return ResponseEntity.ok(healthService.getEntries());
    }

    // POST /new/create -> 201 Created + Location + body
    @Operation(summary = "Create a new entry")
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody Entry entry) {
        Entry saved = healthService.saveEntry(entry);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/by-id/{id}")
                .buildAndExpand(saved.getId())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    // GET /new/by-id/{id} -> 200 OK or 400/404
    @Operation(summary = "Get entry by ID")
    @GetMapping("/by-id/{id}")
    public ResponseEntity<?> getById(@PathVariable String id) {
        if (!ObjectId.isValid(id)) return error(HttpStatus.BAD_REQUEST, "Invalid id format: " + id);
        return healthService.getEntryById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Entry not found with id: " + id));
    }

    // PUT /new/replace/{id} -> 200 OK or 400/404
    @Operation(summary = "Replace an entry by ID")
    @PutMapping("/replace/{id}")
    public ResponseEntity<?> replace(@PathVariable String id, @RequestBody Entry incoming) {
        if (!ObjectId.isValid(id)) return error(HttpStatus.BAD_REQUEST, "Invalid id format: " + id);
        return healthService.replace(id, incoming)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Entry not found with id: " + id));
    }

    // DELETE /new/remove/{id} -> 204 No Content or 400/404
    @Operation(summary = "Delete an entry by ID")
    @DeleteMapping("/remove/{id}")
    public ResponseEntity<?> remove(@PathVariable String id) {
        if (!ObjectId.isValid(id)) return error(HttpStatus.BAD_REQUEST, "Invalid id format: " + id);
        boolean deleted = healthService.deleteById(id);
        if (!deleted) return error(HttpStatus.NOT_FOUND, "Entry not found with id: " + id);
        return ResponseEntity.noContent().build();
    }

    // DELETE /new/remove-all -> 204 No Content
    @Operation(summary = "Delete all entries")
    @DeleteMapping("/remove-all")
    public ResponseEntity<Void> removeAll() {
        healthService.deleteAll();
        return ResponseEntity.noContent().build();
    }

    // Consistent error body
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
