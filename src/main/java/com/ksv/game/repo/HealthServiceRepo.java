package com.ksv.game.repo;

import com.ksv.game.entity.Entry;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HealthServiceRepo extends MongoRepository<Entry, String> {
    // if you switch to ObjectId, change second generic to org.bson.types.ObjectId
}
