package coaching.model;

public enum CourseType {

    JEE_FOUNDATION("JEE Foundation"),
    NEET_FOUNDATION("NEET Foundation"),

    REGULAR_SCIENCE("Regular Science Coaching"),
    JEE("JEE Preparation"),
    NEET("NEET Preparation"),
    MHT_CET("MHT-CET Preparation");

    private final String displayName;

    CourseType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}