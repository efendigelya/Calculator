// DisplayFormatter.java
public class DisplayFormatter {

    public static String formatDisplayValue(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Ошибка";
        }

        String result;
        if (value == (long) value) {
            result = String.format("%d", (long) value);
        } else {
            result = String.format("%.10f", value)
                    .replaceAll("0*$", "")
                    .replaceAll("\\.$", "")
                    .replace(".", ",");
        }
        return result;
    }

    public static double parseDisplayValue(String displayText) {
        try {
            String normalizedText = displayText.replace(",", ".");
            return Double.parseDouble(normalizedText);
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}