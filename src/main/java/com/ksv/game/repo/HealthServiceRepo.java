package com.ksv.game.repo;

import com.ksv.game.entity.Entry;
import com.ksv.game.service.HealthService;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HealthServiceRepo extends MongoRepository<Entry, String> {
}
