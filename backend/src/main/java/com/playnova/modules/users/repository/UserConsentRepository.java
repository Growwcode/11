package com.playnova.modules.users.repository;

import com.playnova.modules.users.model.UserConsent;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserConsentRepository extends MongoRepository<UserConsent, String> {
}
