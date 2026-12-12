package com.playnova.config;

import com.playnova.modules.auth.model.AdminUser;
import com.playnova.modules.auth.model.RoleDefinition;
import com.playnova.modules.auth.repository.AdminUserRepository;
import com.playnova.modules.auth.repository.RoleDefinitionRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

	private final PlaynovaProperties properties;
	private final AdminUserRepository adminUserRepository;
	private final RoleDefinitionRepository roleDefinitionRepository;
	private final PasswordEncoder passwordEncoder;

	public AdminBootstrap(
			PlaynovaProperties properties,
			AdminUserRepository adminUserRepository,
			RoleDefinitionRepository roleDefinitionRepository,
			PasswordEncoder passwordEncoder
	) {
		this.properties = properties;
		this.adminUserRepository = adminUserRepository;
		this.roleDefinitionRepository = roleDefinitionRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		seedRoles();
		seedAdmin();
	}

	private void seedRoles() {
		upsertRole("SUPER_ADMIN", "Super Admin", "Complete platform access", List.of("*"));
		upsertRole("SPORTS_MANAGER", "Sports Manager", "Matches, teams, players", List.of("sports:read", "sports:write", "matches:write", "players:write"));
		upsertRole("CONTEST_MANAGER", "Contest Manager", "Contests and fantasy configs", List.of("contests:write", "fantasy:write"));
		upsertRole("CONTENT_MANAGER", "Content Manager", "Questions and daily challenges", List.of("challenges:write", "predictions:write"));
		upsertRole("SPONSOR_MANAGER", "Sponsor Manager", "Sponsors and campaigns", List.of("sponsors:write", "campaigns:write"));
		upsertRole("REWARD_MANAGER", "Reward Manager", "Rewards and claims", List.of("rewards:write", "claims:write"));
		upsertRole("SUPPORT_EXECUTIVE", "Support Executive", "Support tickets and user assistance", List.of("users:read", "tickets:write"));
		upsertRole("FINANCE_MANAGER", "Finance Manager", "Funding verification and financial reports", List.of("funding:write", "reports:finance"));
	}

	private void upsertRole(String code, String name, String description, List<String> permissions) {
		RoleDefinition role = roleDefinitionRepository.findByCode(code).orElseGet(RoleDefinition::new);
		role.setCode(code);
		role.setName(name);
		role.setDescription(description);
		role.setPermissions(permissions);
		roleDefinitionRepository.save(role);
	}

	private void seedAdmin() {
		var seed = properties.getSecurity().getAdminSeed();
		if (!seed.isEnabled()) {
			return;
		}
		if (adminUserRepository.existsByEmailIgnoreCase(seed.getEmail())) {
			return;
		}
		AdminUser admin = new AdminUser();
		admin.setEmail(seed.getEmail().toLowerCase());
		admin.setFullName(seed.getFullName());
		admin.setPasswordHash(passwordEncoder.encode(seed.getPassword()));
		admin.setRoles(List.of("SUPER_ADMIN"));
		admin.setPermissions(List.of("*"));
		admin.setActive(true);
		adminUserRepository.save(admin);
		log.warn("Seeded default SUPER_ADMIN account for {}. Change the password immediately.", seed.getEmail());
	}
}
