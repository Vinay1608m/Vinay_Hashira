import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PolynomialSolver {

    // Represents and performs operations on polynomials using BigInteger arrays for coefficients.
    // Index i stores the coefficient for x^i.
    static class Polynomial {

        // Adds two polynomials p1 and p2.
        public static BigInteger[] add(BigInteger[] p1, BigInteger[] p2) {
            int maxDegree = Math.max(p1.length, p2.length);
            BigInteger[] result = new BigInteger[maxDegree];
            Arrays.fill(result, BigInteger.ZERO);

            for (int i = 0; i < p1.length; i++) {
                result[i] = result[i].add(p1[i]);
            }
            for (int i = 0; i < p2.length; i++) {
                result[i] = result[i].add(p2[i]);
            }
            return result;
        }

        // Multiplies two polynomials p1 and p2.
        public static BigInteger[] multiply(BigInteger[] p1, BigInteger[] p2) {
            int newDegree = p1.length + p2.length - 2;
            BigInteger[] result = new BigInteger[newDegree + 1];
            Arrays.fill(result, BigInteger.ZERO);

            for (int i = 0; i < p1.length; i++) {
                for (int j = 0; j < p2.length; j++) {
                    result[i + j] = result[i + j].add(p1[i].multiply(p2[j]));
                }
            }
            return result;
        }
    }

    public static void main(String[] args) {
        try {
            // --- Test Case 1 from file ---
            System.out.println("--- Solving Test Case  ---");
            String json1 = Files.readString(Path.of("input1.json"));
            solve(json1);

            // System.out.println("\n" + "=".repeat(40) + "\n");

            // // --- Test Case 2 from file ---
            // System.out.println("--- Solving Test Case 2 ---");
            // String json2 = Files.readString(Path.of("input2.json"));
            // solve(json2);

        } catch (IOException e) {
            System.err.println("Error: Could not read a test case file. Make sure 'testcase1.json' and 'testcase2.json' are in the same directory.");
            e.printStackTrace();
        }
    }

    public static void solve(String json) {
        // Simple regex-based parsing to avoid external library dependency for this assignment.
        int k = Integer.parseInt(extractValue(json, "\"k\":\\s*(\\d+)"));

        BigInteger[] x_coords = new BigInteger[k];
        BigInteger[] y_coords = new BigInteger[k];

        for (int i = 0; i < k; i++) {
            int pointIndex = i + 1;
            x_coords[i] = BigInteger.valueOf(pointIndex);

            String pointKey = "\"" + pointIndex + "\"";
            String baseStr = extractValue(json, pointKey + ":\\s*\\{\\s*\"base\":\\s*\"(\\d+)\"");
            String valueStr = extractValue(json, pointKey + ":\\s*\\{\\s*\"base\":\\s*\"\\d+\",\\s*\"value\":\\s*\"([a-z0-9]+)\"");
            
            int base = Integer.parseInt(baseStr);
            y_coords[i] = new BigInteger(valueStr, base);
        }

        // --- Lagrange Interpolation ---
        BigInteger[] finalPolynomial = new BigInteger[k];
        Arrays.fill(finalPolynomial, BigInteger.ZERO);

        for (int j = 0; j < k; j++) {
            BigInteger[] numeratorPoly = { BigInteger.ONE };
            BigInteger denominator = BigInteger.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) continue;
                BigInteger[] term = { x_coords[i].negate(), BigInteger.ONE };
                numeratorPoly = Polynomial.multiply(numeratorPoly, term);
                denominator = denominator.multiply(x_coords[j].subtract(x_coords[i]));
            }

            BigInteger yj = y_coords[j];
            BigInteger[] termPolynomial = new BigInteger[numeratorPoly.length];
            for(int i = 0; i < numeratorPoly.length; i++) {
                termPolynomial[i] = yj.multiply(numeratorPoly[i]).divide(denominator);
            }
            
            finalPolynomial = Polynomial.add(finalPolynomial, termPolynomial);
        }
        
        // **MODIFIED: Print only the final coefficient (highest degree term).**
        int highestDegree = finalPolynomial.length - 1;
        BigInteger finalCoefficient = finalPolynomial[highestDegree];
        System.out.println(finalCoefficient);
    }

    // Helper to extract values from JSON string using regex.
    private static String extractValue(String json, String regex) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Pattern not found: " + regex);
    }
}