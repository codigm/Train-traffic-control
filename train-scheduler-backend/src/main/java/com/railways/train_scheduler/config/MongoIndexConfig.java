package com.railways.train_scheduler.config;

import org.springframework.stereotype.Component;

/**
 * Indexes are now managed via @Indexed and @CompoundIndex annotations on model classes
 * and auto-created by setting spring.data.mongodb.auto-index-creation=true.
 */
@Component
public class MongoIndexConfig {
}

