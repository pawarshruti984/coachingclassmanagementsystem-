package coaching.service;

import coaching.model.CourseType;
import java.util.EnumSet;
import java.util.Set;

public class FeeCatalog {

    public static final int JEE_FOUNDATION = 1;
    public static final int NEET_FOUNDATION = 2;
    public static final int FOUNDATION_PACKAGE = 3;

    public static final int REGULAR_SCIENCE = 4;
    public static final int JEE = 5;
    public static final int NEET = 6;
    public static final int MHT_CET = 7;
    public static final int SCIENCE_JEE_PACKAGE = 8;
    public static final int SCIENCE_JEE_CET_PACKAGE = 9;

    public static String getPackageName(int choice) {

        switch (choice) {

            case JEE_FOUNDATION:
                return "JEE Foundation";

            case NEET_FOUNDATION:
                return "NEET Foundation";

            case FOUNDATION_PACKAGE:
                return "Class 8-10 JEE Foundation Package";

            case REGULAR_SCIENCE:
                return "Regular Science Coaching";

            case JEE:
                return "JEE Preparation";

            case NEET:
                return "NEET Preparation";

            case MHT_CET:
                return "MHT-CET Preparation";

            case SCIENCE_JEE_PACKAGE:
                return "Regular Science + JEE Package";

            case SCIENCE_JEE_CET_PACKAGE:
                return "Regular Science + JEE + MHT-CET Package";

            default:
                throw new IllegalArgumentException(
                    "Invalid package selection"
                );
        }
    }

    public static double getFee(int choice, int standard) {

        switch (choice) {

            case JEE_FOUNDATION:
                return standard == 8 ? 20000 :
                       standard == 9 ? 25000 : 30000;

            case NEET_FOUNDATION:
                return standard == 8 ? 22000 :
                       standard == 9 ? 27000 : 32000;

            case FOUNDATION_PACKAGE:
                return 60000;

            case REGULAR_SCIENCE:
                return 40000;

            case JEE:
                return 50000;

            case NEET:
                return 55000;

            case MHT_CET:
                return 30000;

            case SCIENCE_JEE_PACKAGE:
                return 80000;

            case SCIENCE_JEE_CET_PACKAGE:
                return 100000;

            default:
                throw new IllegalArgumentException(
                    "Invalid package selection"
                );
        }
    }

    public static Set<CourseType> getCourses(int choice) {

        switch (choice) {

            case JEE_FOUNDATION:
                return EnumSet.of(CourseType.JEE_FOUNDATION);

            case NEET_FOUNDATION:
                return EnumSet.of(CourseType.NEET_FOUNDATION);

            case FOUNDATION_PACKAGE:
                return EnumSet.of(CourseType.JEE_FOUNDATION);

            case REGULAR_SCIENCE:
                return EnumSet.of(CourseType.REGULAR_SCIENCE);

            case JEE:
                return EnumSet.of(CourseType.JEE);

            case NEET:
                return EnumSet.of(CourseType.NEET);

            case MHT_CET:
                return EnumSet.of(CourseType.MHT_CET);

            case SCIENCE_JEE_PACKAGE:
                return EnumSet.of(
                    CourseType.REGULAR_SCIENCE,
                    CourseType.JEE
                );

            case SCIENCE_JEE_CET_PACKAGE:
                return EnumSet.of(
                    CourseType.REGULAR_SCIENCE,
                    CourseType.JEE,
                    CourseType.MHT_CET
                );

            default:
                throw new IllegalArgumentException(
                    "Invalid package selection"
                );
        }
    }
}