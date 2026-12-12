package com.playnova.modules.sports.repository;

import com.playnova.modules.sports.model.Sport;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SportRepository extends MongoRepository<Sport, String> {
	Optional<Sport> findByCodeIgnoreCase(String code);
	List<Sport> findByEnabledTrue();
	boolean existsByCodeIgnoreCase(String code);
}
