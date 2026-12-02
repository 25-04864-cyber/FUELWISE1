package fuelwise;

/** The four fuel types found in the existing app, with their display labels. */
public final class FuelTypes {
    public static final String DIESEL = "diesel";
    public static final String GASOLINE_REGULAR = "gasoline_regular";
    public static final String GASOLINE_PREMIUM = "gasoline_premium";
    public static final String KEROSENE = "kerosene";

    public static final String[] ALL = {DIESEL, GASOLINE_REGULAR, GASOLINE_PREMIUM, KEROSENE};

    private FuelTypes() {
    }

    public static boolean isValid(String typeKey) {
        if (typeKey == null) {
            return false;
        }
        for (String key : ALL) {
            if (key.equals(typeKey)) {
                return true;
            }
        }
        return false;
    }

    public static String label(String typeKey) {
        if (DIESEL.equals(typeKey)) {
            return "Diesel";
        }
        if (GASOLINE_REGULAR.equals(typeKey)) {
            return "Gasoline Regular";
        }
        if (GASOLINE_PREMIUM.equals(typeKey)) {
            return "Gasoline Premium";
        }
        if (KEROSENE.equals(typeKey)) {
            return "Kerosene";
        }
        return typeKey == null ? "Unknown" : typeKey;
    }
}
