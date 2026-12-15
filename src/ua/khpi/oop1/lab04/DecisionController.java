package ua.khpi.oop1.lab04;

import java.util.Locale;

public class DecisionController {

    private record DecisionResult(String category, String action) {
    }

    private record TestCase(
            String name,
            String role,
            String mode,
            boolean emergency,
            boolean fault,
            String expectedCategory,
            String expectedAction
    ) {
    }

    public static void main(String[] args) {
        TestCase[] cases = {
                new TestCase("unknown role + emergency", "superuser", "normal", true, false, "invalid", "reject-input"),
                new TestCase("unknown mode", "operator", "standby", false, false, "invalid", "reject-input"),
                new TestCase("emergency + fault", "operator", "normal", true, true, "emergency-block", "block-equipment"),
                new TestCase("fault only", "technician", "normal", false, true, "unavailable", "wait-repair"),
                new TestCase("technician in maintenance", "technician", "maintenance", false, false, "maintenance-allowed", "allow-access"),
                new TestCase("operator in maintenance", "operator", "maintenance", false, false, "maintenance-denied", "deny-access"),
                new TestCase("guest in maintenance", "guest", "maintenance", false, false, "maintenance-denied", "deny-access"),
                new TestCase("guest in normal", "guest", "normal", false, false, "normal-denied", "deny-access"),
                new TestCase("operator in normal", "operator", "normal", false, false, "normal-allowed", "allow-access"),
                new TestCase("technician in normal", "technician", "normal", false, false, "normal-allowed", "allow-access")
        };

        for (TestCase tc : cases) {
            runCase(tc);
        }
    }

    private static void runCase(TestCase tc) {
        String normalizedRole = tc.role == null ? "" : tc.role.trim().toLowerCase(Locale.ROOT);
        String normalizedMode = tc.mode == null ? "" : tc.mode.trim().toLowerCase(Locale.ROOT);

        boolean validRole = switch (normalizedRole) {
            case "operator", "technician", "guest" -> true;
            default -> false;
        };

        boolean validMode = switch (normalizedMode) {
            case "normal", "maintenance" -> true;
            default -> false;
        };

        boolean validInputs = validRole && validMode;
        boolean hasEmergency = validInputs && tc.emergency;
        boolean hasFault = validInputs && !tc.emergency && tc.fault;
        boolean accessAllowed = false;

        DecisionResult result;

        if (!validInputs) {
            result = new DecisionResult("invalid", "reject-input");
        } else if (hasEmergency) {
            result = new DecisionResult("emergency-block", "block-equipment");
        } else if (hasFault) {
            result = new DecisionResult("unavailable", "wait-repair");
        } else if ("maintenance".equals(normalizedMode)) {
            accessAllowed = "technician".equals(normalizedRole);
            if (accessAllowed) {
                result = new DecisionResult("maintenance-allowed", "allow-access");
            } else {
                result = new DecisionResult("maintenance-denied", "deny-access");
            }
        } else {
            accessAllowed = switch (normalizedRole) {
                case "operator", "technician" -> true;
                default -> false;
            };
            if (accessAllowed) {
                result = new DecisionResult("normal-allowed", "allow-access");
            } else {
                result = new DecisionResult("normal-denied", "deny-access");
            }
        }

        boolean passed = result.category().equals(tc.expectedCategory)
                && result.action().equals(tc.expectedAction);

        System.out.printf(
                "[%s] %s | role=%s, mode=%s, emergency=%s, fault=%s | validRole=%s, validMode=%s, accessAllowed=%s -> category=%s, action=%s (expected: %s / %s)%n",
                passed ? "PASS" : "FAIL",
                tc.name,
                tc.role,
                tc.mode,
                tc.emergency,
                tc.fault,
                validRole,
                validMode,
                accessAllowed,
                result.category(),
                result.action(),
                tc.expectedCategory,
                tc.expectedAction
        );
    }
}