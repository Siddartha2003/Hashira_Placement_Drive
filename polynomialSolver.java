import org.json.JSONObject;
import java.util.*;
import java.util.stream.Collectors;

public class polynomialSolver {

    public static void main(String[] args) throws Exception {
        // Hardcoded JSON string
        String jsonStr = "{\n" +
                "    \"keys\": {\n" +
                "        \"n\": 4,\n" +
                "        \"k\": 3\n" +
                "    },\n" +
                "    \"1\": {\n" +
                "        \"base\": \"10\",\n" +
                "        \"value\": \"4\"\n" +
                "    },\n" +
                "    \"2\": {\n" +
                "        \"base\": \"2\",\n" +
                "        \"value\": \"111\"\n" +
                "    },\n" +
                "    \"3\": {\n" +
                "        \"base\": \"10\",\n" +
                "        \"value\": \"12\"\n" +
                "    },\n" +
                "    \"6\": {\n" +
                "        \"base\": \"4\",\n" +
                "        \"value\": \"213\"\n" +
                "    }\n" +
                "}";

        JSONObject json = new JSONObject(jsonStr);

        int n = json.getJSONObject("keys").getInt("n");
        int k = json.getJSONObject("keys").getInt("k");
        int m = k - 1;

        List<Point> points = parseJsonPoints(json);
        System.out.println("Parsed points: " + points);

        double[] coeffs = solvePolynomial(points, m);
        System.out.println("\nPolynomial coefficients (a_m...a_0): " + Arrays.toString(coeffs));
        System.out.println("Constant term a_0: " + coeffs[coeffs.length - 1]);
        System.out.println("Polynomial: " + formatPolynomial(coeffs));
    }

    static class Point {
        double x, y;
        Point(double x, double y){this.x = x; this.y = y;}
        public String toString(){return "(" + x + "," + y + ")";}
    }

    static List<Point> parseJsonPoints(JSONObject json){
        List<Point> points = new ArrayList<>();
        for(String key : json.keySet()){
            if(key.equals("keys")) continue;
            JSONObject obj = json.getJSONObject(key);
            int base = Integer.parseInt(obj.getString("base"));
            String value = obj.getString("value");

            double x = Double.parseDouble(key);
            long y = Long.parseLong(value, base); // Use long in case of large numbers
            points.add(new Point(x, (double)y));
        }
        return points.stream()
                .sorted(Comparator.comparingDouble(p -> p.x))
                .collect(Collectors.toList());
    }

    static double[] solvePolynomial(List<Point> points, int m){
        int k = m + 1;
        if(points.size() < k)
            throw new IllegalArgumentException("Need at least " + k + " points for degree " + m);

        List<Point> chosen = points.subList(0, k);
        double[][] A = new double[k][k];
        double[] Y = new double[k];

        for(int i=0;i<k;i++){
            double x = chosen.get(i).x;
            double y = chosen.get(i).y;
            Y[i] = y;
            for(int j=0;j<k;j++){
                A[i][j] = Math.pow(x, m - j);
            }
        }
        return solveLinear(A, Y);
    }

    static double[] solveLinear(double[][] A, double[] b){
        int n = b.length;
        for (int i = 0; i < n; i++) {
            int max = i;
            for (int j = i+1; j < n; j++)
                if (Math.abs(A[j][i]) > Math.abs(A[max][i])) max = j;

            double[] temp = A[i]; A[i] = A[max]; A[max] = temp;
            double t = b[i]; b[i] = b[max]; b[max] = t;

            for (int j = i+1; j < n; j++) {
                double factor = A[j][i] / A[i][i];
                b[j] -= factor * b[i];
                for (int k = i; k < n; k++)
                    A[j][k] -= factor * A[i][k];
            }
        }

        double[] x = new double[n];
        for (int i = n-1; i >= 0; i--) {
            double sum = b[i];
            for (int j = i+1; j < n; j++)
                sum -= A[i][j]*x[j];
            x[i] = sum / A[i][i];
        }
        return x;
    }

    static String formatPolynomial(double[] coeffs){
        StringBuilder sb = new StringBuilder();
        int m = coeffs.length - 1;
        for (int i = 0; i < coeffs.length; i++) {
            double a = coeffs[i];
            int power = m - i;
            if (Math.abs(a) < 1e-12) continue;
            if (sb.length() > 0) sb.append(a >= 0 ? " + " : " - ");
            else if (a < 0) sb.append("-");
            double abs = Math.abs(a);
            if (abs != 1 || power == 0) sb.append(String.format("%.4f", abs));
            if (power > 0) sb.append("x");
            if (power > 1) sb.append("^").append(power);
        }
        return sb.toString();
    }
}
