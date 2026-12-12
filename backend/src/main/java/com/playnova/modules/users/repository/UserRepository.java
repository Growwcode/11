package com.playnova.modules.users.repository;

import com.playnova.modules.users.model.User;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {
	Optional<User> findByMobileAndSoftDeletedFalse(String mobile);
	Optional<User> findByIdAndSoftDeletedFalse(String id);
	boolean existsByMobileAndSoftDeletedFalse(String mobile);
}
