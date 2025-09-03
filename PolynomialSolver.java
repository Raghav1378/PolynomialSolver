import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.*;

public class PolynomialSolver {
    public static void main(String[] args) throws Exception {
        // ✅ Pick file name from command line or default to input.json
        String fileName = args.length > 0 ? args[0] : "input.json";

        String jsonData = new String(
                java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(fileName)));
        JSONObject json = new JSONObject(jsonData);

        JSONObject keys = json.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        System.out.println("n = " + n);
        System.out.println("k = " + k);

        // Store roots
        Map<Integer, BigInteger> roots = new TreeMap<>();
        for (String rootKey : json.keySet()) {
            if (!rootKey.equals("keys")) {
                JSONObject rootObj = json.getJSONObject(rootKey);
                int base = Integer.parseInt(rootObj.getString("base"));
                String valueStr = rootObj.getString("value");

                BigInteger value = new BigInteger(valueStr, base);
                roots.put(Integer.parseInt(rootKey), value);

                System.out.println("Root " + rootKey + " = " + value + " (base " + base + ")");
            }
        }

        int m = k - 1; // degree of polynomial
        int count = 0;
        double[] x = new double[k];
        double[] y = new double[k];

        // take first k roots
        for (Map.Entry<Integer, BigInteger> entry : roots.entrySet()) {
            if (count < k) {
                x[count] = entry.getKey();
                y[count] = entry.getValue().doubleValue(); // BigInteger → double
                count++;
            }
        }

        // Compute coefficients using Lagrange Interpolation
        double[] coeffs = lagrangeInterpolation(x, y, k);

        System.out.println("\nPolynomial of degree " + m + ":");
        printPolynomial(coeffs);
    }

    // Lagrange interpolation
    public static double[] lagrangeInterpolation(double[] x, double[] y, int k) {
        double[] coeffs = new double[k];
        Arrays.fill(coeffs, 0.0);

        for (int i = 0; i < k; i++) {
            double[] term = { 1.0 };
            double denom = 1.0;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    term = multiplyPoly(term, new double[] { -x[j], 1 });
                    denom *= (x[i] - x[j]);
                }
            }

            for (int t = 0; t < term.length; t++) {
                coeffs[t] += term[t] * y[i] / denom;
            }
        }
        return coeffs;
    }

    // Multiply polynomials
    public static double[] multiplyPoly(double[] a, double[] b) {
        double[] result = new double[a.length + b.length - 1];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < b.length; j++) {
                result[i + j] += a[i] * b[j];
            }
        }
        return result;
    }

    // Print polynomial
    public static void printPolynomial(double[] coeffs) {
        StringBuilder sb = new StringBuilder();
        for (int i = coeffs.length - 1; i >= 0; i--) {
            if (Math.abs(coeffs[i]) > 1e-9) {
                if (sb.length() > 0)
                    sb.append(" + ");
                sb.append(String.format("%.2f", coeffs[i]));
                if (i > 0)
                    sb.append("x");
                if (i > 1)
                    sb.append("^" + i);
            }
        }
        System.out.println(sb.toString());
    }
}
