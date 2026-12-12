package com.playnova.integrations.sports.dev;

import com.playnova.integrations.sports.LiveScoreProvider;
import com.playnova.integrations.sports.MatchProvider;
import com.playnova.integrations.sports.MatchResultProvider;
import com.playnova.integrations.sports.PlayerPerformanceProvider;
import com.playnova.integrations.sports.PlayerProvider;
import com.playnova.integrations.sports.TeamProvider;
import com.playnova.integrations.sports.model.ProviderMatch;
import com.playnova.integrations.sports.model.ProviderPlayer;
import com.playnova.integrations.sports.model.ProviderTeam;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Clearly marked development sports-data adapter.
 * Not a licensed provider. Replace with a contracted provider before production.
 */
@Component
@Profile({"dev", "default", "test"})
public class DevSportsDataAdapter implements
		MatchProvider,
		TeamProvider,
		PlayerProvider,
		LiveScoreProvider,
		PlayerPerformanceProvider,
		MatchResultProvider {

	public static final String CODE = "DEV";

	@Override
	public String providerCode() {
		return CODE;
	}

	@Override
	public List<ProviderTeam> fetchTeams(String sportCode) {
		if ("CRICKET".equalsIgnoreCase(sportCode)) {
			return List.of(
					new ProviderTeam("dev-mi", "CRICKET", "Mumbai Indians", "MI", "Mumbai"),
					new ProviderTeam("dev-csk", "CRICKET", "Chennai Super Kings", "CSK", "Chennai"),
					new ProviderTeam("dev-rcb", "CRICKET", "Royal Challengers Bengaluru", "RCB", "Bengaluru"),
					new ProviderTeam("dev-kkr", "CRICKET", "Kolkata Knight Riders", "KKR", "Kolkata")
			);
		}
		return List.of(
				new ProviderTeam("dev-mcfc", "FOOTBALL", "Mumbai City FC", "MCFC", "Mumbai"),
				new ProviderTeam("dev-kbfc", "FOOTBALL", "Kerala Blasters", "KBFC", "Kochi"),
				new ProviderTeam("dev-beng", "FOOTBALL", "Bengaluru FC", "BFC", "Bengaluru"),
				new ProviderTeam("dev-atk", "FOOTBALL", "Mohun Bagan SG", "MBSG", "Kolkata")
		);
	}

	@Override
	public List<ProviderPlayer> fetchPlayers(String sportCode, String teamShortName) {
		if ("CRICKET".equalsIgnoreCase(sportCode)) {
			return switch (teamShortName.toUpperCase()) {
				case "MI" -> List.of(
						p("CRICKET", "MI", "Rohit Sharma", "BAT", 9.5),
						p("CRICKET", "MI", "Suryakumar Yadav", "BAT", 9.0),
						p("CRICKET", "MI", "Hardik Pandya", "AR", 9.0),
						p("CRICKET", "MI", "Jasprit Bumrah", "BOWL", 9.5),
						p("CRICKET", "MI", "Ishan Kishan", "WK", 8.5),
						p("CRICKET", "MI", "Tilak Varma", "BAT", 8.0),
						p("CRICKET", "MI", "Tim David", "BAT", 8.0),
						p("CRICKET", "MI", "Piyush Chawla", "BOWL", 7.5),
						p("CRICKET", "MI", "Gerald Coetzee", "BOWL", 8.0),
						p("CRICKET", "MI", "Nehal Wadhera", "AR", 7.5),
						p("CRICKET", "MI", "Dewald Brevis", "BAT", 8.0)
				);
				case "CSK" -> List.of(
						p("CRICKET", "CSK", "Ruturaj Gaikwad", "BAT", 9.0),
						p("CRICKET", "CSK", "MS Dhoni", "WK", 8.5),
						p("CRICKET", "CSK", "Ravindra Jadeja", "AR", 9.0),
						p("CRICKET", "CSK", "Shivam Dube", "AR", 8.5),
						p("CRICKET", "CSK", "Matheesha Pathirana", "BOWL", 8.5),
						p("CRICKET", "CSK", "Deepak Chahar", "BOWL", 8.0),
						p("CRICKET", "CSK", "Ajinkya Rahane", "BAT", 8.0),
						p("CRICKET", "CSK", "Daryl Mitchell", "AR", 8.0),
						p("CRICKET", "CSK", "Maheesh Theekshana", "BOWL", 8.0),
						p("CRICKET", "CSK", "Sameer Rizvi", "BAT", 7.5),
						p("CRICKET", "CSK", "Mustafizur Rahman", "BOWL", 8.0)
				);
				default -> List.of(
						p("CRICKET", teamShortName, teamShortName + " Batter 1", "BAT", 8.0),
						p("CRICKET", teamShortName, teamShortName + " Keeper", "WK", 8.0),
						p("CRICKET", teamShortName, teamShortName + " Allrounder", "AR", 8.0),
						p("CRICKET", teamShortName, teamShortName + " Bowler 1", "BOWL", 8.0)
				);
			};
		}
		return List.of(
				p("FOOTBALL", teamShortName, teamShortName + " Goalkeeper", "GK", 7.5),
				p("FOOTBALL", teamShortName, teamShortName + " Defender 1", "DEF", 7.5),
				p("FOOTBALL", teamShortName, teamShortName + " Midfielder 1", "MID", 8.0),
				p("FOOTBALL", teamShortName, teamShortName + " Forward 1", "FWD", 8.5)
		);
	}

	@Override
	public List<ProviderMatch> fetchUpcomingMatches(String sportCode) {
		Instant t1 = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
		Instant t2 = Instant.now().plus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
		if ("CRICKET".equalsIgnoreCase(sportCode)) {
			return List.of(
					new ProviderMatch("dev-mi-csk-1", "CRICKET", "IPL", "MI", "CSK", t1, "Wankhede Stadium", "UPCOMING"),
					new ProviderMatch("dev-rcb-kkr-1", "CRICKET", "IPL", "RCB", "KKR", t2, "M. Chinnaswamy Stadium", "UPCOMING")
			);
		}
		return List.of(
				new ProviderMatch("dev-mcfc-kbfc-1", "FOOTBALL", "ISL", "MCFC", "KBFC", t1, "Mumbai Football Arena", "UPCOMING"),
				new ProviderMatch("dev-bfc-mbsg-1", "FOOTBALL", "ISL", "BFC", "MBSG", t2, "Sree Kanteerava Stadium", "UPCOMING")
		);
	}

	@Override
	public Optional<Map<String, Object>> fetchLiveScore(String externalMatchId) {
		return Optional.of(Map.of(
				"externalMatchId", externalMatchId,
				"status", "LIVE",
				"provider", CODE,
				"note", "Development adapter placeholder score"
		));
	}

	@Override
	public List<Map<String, Object>> fetchPerformances(String externalMatchId) {
		return List.of(Map.of(
				"externalMatchId", externalMatchId,
				"provider", CODE,
				"note", "Performance sync available after licensed provider integration"
		));
	}

	@Override
	public Optional<Map<String, Object>> fetchResult(String externalMatchId) {
		return Optional.of(Map.of(
				"externalMatchId", externalMatchId,
				"status", "COMPLETED",
				"provider", CODE,
				"resultVersion", 1
		));
	}

	private ProviderPlayer p(String sport, String team, String name, String role, double credits) {
		String id = ("dev-" + team + "-" + name).toLowerCase().replaceAll("[^a-z0-9]+", "-");
		return new ProviderPlayer(id, sport, team, name, role, credits);
	}
}
