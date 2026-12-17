package org.pileka.notification_service.store;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackageClasses = Subscriptions.class)
public class StorageConfig {}
