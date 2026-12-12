package com.playnova.modules.auth.repository;

import com.playnova.modules.auth.model.RoleDefinition;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RoleDefinitionRepository extends MongoRepository<RoleDefinition, String> {
	Optional<RoleDefinition> findByCode(String code);
}
