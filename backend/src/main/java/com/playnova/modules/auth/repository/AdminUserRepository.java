package com.playnova.modules.auth.repository;

import com.playnova.modules.auth.model.AdminUser;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AdminUserRepository extends MongoRepository<AdminUser, String> {
	Optional<AdminUser> findByEmailIgnoreCase(String email);
	boolean existsByEmailIgnoreCase(String email);
}
