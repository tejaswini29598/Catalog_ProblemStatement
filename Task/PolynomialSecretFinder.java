import java.io.FileReader;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class PolynomialSecretFinder {

    public static void main(String[] args) {
        String filePath = "testcase.json"; 
        try {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(new FileReader(filePath));

            JSONObject keys = (JSONObject) jsonObject.get("keys");
            long n = (Long) keys.get("n");
            long k = (Long) keys.get("k");

            List<Point> points = new ArrayList<>();
            for (int i = 1; i <= n; i++) {
                String key = String.valueOf(i);
                if (jsonObject.containsKey(key)) {
                    JSONObject pointData = (JSONObject) jsonObject.get(key);
                    String baseStr = (String) pointData.get("base");
                    int base = Integer.parseInt(baseStr);
                    String valueStr = (String) pointData.get("value");
                    BigInteger y = new BigInteger(valueStr, base);
                    points.add(new Point(BigInteger.valueOf(i), y));
                }
            }

            if (points.size() < k) {
                System.err.println("Not enough points to solve for secret (need k points).");
                return;
            }

            BigInteger secretC = calculateSecretC(points, (int) k);
            System.out.println("The C is: " + secretC);

        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
    }

    public static BigInteger calculateSecretC(List<Point> points, int k) {
        BigInteger secretC = BigInteger.ZERO;
        List<Point> kPoints = points.subList(0, k);

        for (int j = 0; j < k; j++) {
            BigInteger xj = kPoints.get(j).x;
            BigInteger yj = kPoints.get(j).y;
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int i = 0; i < k; i++) {
                if (i != j) {
                    BigInteger xi = kPoints.get(i).x;
                    numerator = numerator.multiply(xi.negate());
                    denominator = denominator.multiply(xj.subtract(xi));
                }
            }
           
            BigInteger term = yj.multiply(numerator).divide(denominator);
            secretC = secretC.add(term);
        }
        return secretC;
    }

    static class Point {
        BigInteger x;
        BigInteger y;
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }
}