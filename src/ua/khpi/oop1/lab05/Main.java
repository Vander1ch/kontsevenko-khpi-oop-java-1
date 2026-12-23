package ua.khpi.oop1.lab05;

import java.util.Locale;
import java.util.Scanner;

public final class Main {

    private static final long MAX_VALUE = 999_999_999L;

    public record ReductionResult(int digit, int passes, boolean valid, String error) {
    }

    private Main() {
    }

    public static ReductionResult reduceToSingleDigit(long value) {
        if (value < 0 || value > MAX_VALUE) {
            return new ReductionResult(0, 0, false, "Value must be in range [0; 999999999]");
        }

        long current = value;
        int passes = 0;

        while (current >= 10) {
            long sum = 0;
            long rest = current;
            while (rest > 0) {
                sum += rest % 10;
                rest /= 10;
            }
            current = sum;
            passes++;
        }

        return new ReductionResult((int) current, passes, true, null);
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        try (Scanner scanner = new Scanner(System.in)) {
            if (!scanner.hasNextLong()) {
                System.out.println("status=invalid reason=non_integer_input");
                return;
            }
            long value = scanner.nextLong();
            ReductionResult result = reduceToSingleDigit(value);
            if (!result.valid()) {
                System.out.printf("status=invalid reason=%s%n", result.error());
                return;
            }
            System.out.printf("digit=%d passes=%d%n", result.digit(), result.passes());
        }
    }
}