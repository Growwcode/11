package com.playnova.config;

import com.playnova.modules.contests.model.Contest;
import com.playnova.modules.contests.model.ContestStatus;
import com.playnova.modules.contests.model.ContestType;
import com.playnova.modules.contests.repository.ContestRepository;
import com.playnova.modules.fantasy.service.FantasyValidationService;
import com.playnova.modules.matches.model.LegalApprovalStatus;
import com.playnova.modules.matches.model.Match;
import com.playnova.modules.matches.repository.MatchRepository;
import com.playnova.modules.scoring.model.ScoringRule;
import com.playnova.modules.scoring.repository.ScoringRuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class FantasyBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(FantasyBootstrap.class);

	private final ScoringRuleRepository scoringRuleRepository;
	private final FantasyValidationService validationService;
	private final ContestRepository contestRepository;
	private final MatchRepository matchRepository;

	public FantasyBootstrap(
			ScoringRuleRepository scoringRuleRepository,
			FantasyValidationService validationService,
			ContestRepository contestRepository,
			MatchRepository matchRepository
	) {
		this.scoringRuleRepository = scoringRuleRepository;
		this.validationService = validationService;
		this.contestRepository = contestRepository;
		this.matchRepository = matchRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		seedRules("CRICKET");
		seedRules("FOOTBALL");
		seedContests();
	}

	private void seedRules(String sportCode) {
		if (scoringRuleRepository.findBySportCodeAndActiveTrue(sportCode).isPresent()) {
			return;
		}
		ScoringRule rule = validationService.defaultRules(sportCode);
		scoringRuleRepository.save(rule);
		log.info("Seeded scoring rules for {}", sportCode);
	}

	private void seedContests() {
		if (contestRepository.count() > 0) {
			return;
		}
		for (Match match : matchRepository.findAll()) {
			if (!match.isPublished()) {
				continue;
			}
			Contest mega = new Contest();
			mega.setMatchId(match.getId());
			mega.setName(match.getExternalMatchId() + " Free Mega Contest");
			mega.setType(ContestType.MEGA);
			mega.setParticipantLimit(100000);
			mega.setParticipantCount(0);
			mega.setEntryFee(0);
			mega.setDeadline(match.getStartTime());
			mega.setStartTime(match.getStartTime());
			mega.setStatus(ContestStatus.PUBLISHED);
			mega.setLegalApprovalStatus(LegalApprovalStatus.APPROVED);
			mega.setRules("Free entry. Sponsor-funded rewards only. Points are non-redeemable.");
			mega.setRewardDescription("Sponsor merchandise for top ranks (subject to campaign eligibility)");
			contestRepository.save(mega);

			Contest small = new Contest();
			small.setMatchId(match.getId());
			small.setName(match.getExternalMatchId() + " Free Small League");
			small.setType(ContestType.SMALL_LEAGUE);
			small.setParticipantLimit(20);
			small.setParticipantCount(0);
			small.setEntryFee(0);
			small.setDeadline(match.getStartTime());
			small.setStartTime(match.getStartTime());
			small.setStatus(ContestStatus.PUBLISHED);
			small.setLegalApprovalStatus(LegalApprovalStatus.APPROVED);
			small.setRules("Free entry small league. No deposits. No cash prizes.");
			small.setRewardDescription("Badge recognition and sponsor campaign eligibility");
			contestRepository.save(small);
		}
		log.info("Seeded free fantasy contests for published matches");
	}
}
