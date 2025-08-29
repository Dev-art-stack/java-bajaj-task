package com.bfhl.qualifier;

public class QuestionLinkResolver {

    // Links taken from the question paper (hyphenation in PDF may add weird characters).
    private static final String Q1_DRIVE = "https://drive.google.com/file/d/1IeSI6l6KoSQAFfRihIT9tEDICtoz-G/view?usp=sharing";
    private static final String Q2_DRIVE = "https://drive.google.com/file/d/143MR5cLFrlNEuHzzWJ5RHnEW_uijuM9X/view?usp=sharing";

    private static final String Q1_ALT = "https://drive.google.com/file/d/1q8F8g0EpyNzd5BWk-voe5CKbsxoskJWY/view?usp=sharing";
    private static final String Q2_ALT = "https://drive.google.com/file/d/1PO1ZvmDqAZJv77XRYsVben11Wp2HVb/view?usp=sharing";

    public static String resolve(String regNo) {
        int lastTwo = extractLastTwoDigits(regNo);
        boolean isOdd = (lastTwo % 2) != 0;
        // Prefer original links; fall back to alternates
        String primary = isOdd ? Q1_DRIVE : Q2_DRIVE;
        String alt = isOdd ? Q1_ALT : Q2_ALT;
        return primary + " (alt: " + alt + ")";
    }

    private static int extractLastTwoDigits(String regNo) {
        String digits = regNo.replaceAll("\D+", "");
        if (digits.length() >= 2) {
            return Integer.parseInt(digits.substring(digits.length() - 2));
        } else if (digits.length() == 1) {
            return Integer.parseInt(digits);
        } else {
            // default to odd so candidate sees Q1 if no digits—adjust as needed
            return 1;
        }
    }
}
