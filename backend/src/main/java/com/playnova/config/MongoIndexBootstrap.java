package com.playnova.config;

import com.playnova.modules.users.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

/**
 * Ensures PLAYNOVA indexes without failing boot on dirty shared Atlas DBs
 * (e.g. multiple documents with mobile: null).
 */
@Component
@Order(1)
public class MongoIndexBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(MongoIndexBootstrap.class);

	private final MongoTemplate mongoTemplate;

	public MongoIndexBootstrap(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public void run(ApplicationArguments args) {
		ensureMobileUniquePartial();
	}

	private void ensureMobileUniquePartial() {
		var ops = mongoTemplate.indexOps(User.class);
		for (IndexInfo info : ops.getIndexInfo()) {
			String name = info.getName();
			if ("mobile".equals(name) || "mobile_1".equals(name) || "users_mobile_unique".equals(name)) {
				Object partial = info.getPartialFilterExpression();
				boolean isPartial = partial != null && !partial.toString().isBlank();
				boolean isUnique = info.isUnique();
				if (isUnique && !isPartial) {
					log.warn("Dropping incompatible unique mobile index '{}' (not partial) to allow boot", name);
					try {
						ops.dropIndex(name);
					} catch (Exception ex) {
						log.warn("Could not drop index {}: {}", name, ex.getMessage());
					}
				}
			}
		}

		try {
			ops.ensureIndex(
					new Index()
							.on("mobile", Sort.Direction.ASC)
							.unique()
							.named("users_mobile_unique")
							.partial(PartialIndexFilter.of(Criteria.where("mobile").type(2)))
			);
			log.info("Ensured partial unique index users_mobile_unique on users.mobile");
		} catch (Exception ex) {
			log.error(
					"Failed to ensure users_mobile_unique index. "
							+ "Prefer a dedicated DB (…/playnova) or drop conflicting indexes in Atlas. Cause: {}",
					ex.getMessage()
			);
		}
	}
}
