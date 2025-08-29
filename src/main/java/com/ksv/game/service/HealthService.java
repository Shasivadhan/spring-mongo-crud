package com.ksv.game.service;

import com.ksv.game.entity.Entry;
import com.ksv.game.repo.HealthServiceRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HealthService {

    private final HealthServiceRepo repo;

    // Constructor injection (Spring will autowire this)
    public HealthService(HealthServiceRepo repo) {
        this.repo = repo;
    }

    /** Create or update; returns the saved entity with id populated */
    public Entry saveEntry(Entry entry) {
        return repo.save(entry);
    }

    public List<Entry> getEntries() {
        return repo.findAll();
    }

    public Optional<Entry> getEntryById(String id) {
        return repo.findById(id);
    }

    /** Full replace for PUT /api/entries/{id}; returns empty if not found */
    public Optional<Entry> replace(String id, Entry incoming) {
        return repo.findById(id).map(existing -> {
            // keep path id authoritative
            incoming.setId(id);
            return repo.save(incoming);
        });
    }

    /** Deletes by id. Returns false if the id does not exist. */
    public boolean deleteById(String id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }

    /** Deletes all documents (idempotent). */
    public void deleteAll() {
        repo.deleteAll();
    }
}
