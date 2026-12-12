package com.playnova.modules.auth.repository;

import com.playnova.modules.auth.model.UserSession;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserSessionRepository extends MongoRepository<UserSession, String> {
	Optional<UserSession> findByRefreshTokenHashAndRevokedFalse(String refreshTokenHash);
	List<UserSession> findByPrincipalIdAndRevokedFalse(String principalId);
}
