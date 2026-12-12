package com.playnova.modules.fantasy.dto;

import java.util.ArrayList;
import java.util.List;

public class FantasyValidationResult {

	private boolean valid;
	private double totalCredits;
	private double remainingCredits;
	private List<String> errors = new ArrayList<>();

	public static FantasyValidationResult ok(double totalCredits, double budget) {
		FantasyValidationResult result = new FantasyValidationResult();
		result.valid = true;
		result.totalCredits = totalCredits;
		result.remainingCredits = budget - totalCredits;
		return result;
	}

	public static FantasyValidationResult fail(List<String> errors, double totalCredits, double budget) {
		FantasyValidationResult result = new FantasyValidationResult();
		result.valid = false;
		result.errors = errors;
		result.totalCredits = totalCredits;
		result.remainingCredits = budget - totalCredits;
		return result;
	}

	public boolean isValid() {
		return valid;
	}

	public double getTotalCredits() {
		return totalCredits;
	}

	public double getRemainingCredits() {
		return remainingCredits;
	}

	public List<String> getErrors() {
		return errors;
	}
}
