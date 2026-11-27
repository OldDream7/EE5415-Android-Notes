package com.example.bmiassignment02;

public final class BmiCalculator {
    public static final class Calculation {
        public final double height, weight, bmi;
        public final int age, error;
        public final String gender;

        Calculation(double h, double w, int a, String g, int e) {
            height = h;
            weight = w;
            age = a;
            gender = g;
            error = e;

            double heightInMeters = height / 100.0;
            bmi = error == 0 ? weight / (heightInMeters * heightInMeters) : 0;
        }
    }

    public static Calculation calculate(
            String heightStr, String weightStr, String ageStr, String gender) {
        if (heightStr.isEmpty() || weightStr.isEmpty() || ageStr.isEmpty())
            return error(R.string.error_empty);
        if (gender == null) return error(R.string.error_gender);
        double height, weight;
        int age;

        try {
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            return error(R.string.error_number);
        }

        if (height <= 0
                || weight <= 0
                || age <= 0
                || Double.isNaN(height)
                || Double.isInfinite(height)
                || Double.isNaN(weight)
                || Double.isInfinite(weight)) return error(R.string.error_positive);
        if (age < 6) return error(R.string.error_age);
        Calculation result = new Calculation(height, weight, age, gender, 0);
        if (Double.isNaN(result.bmi) || Double.isInfinite(result.bmi) || result.bmi <= 0)
            return error(R.string.error_positive);
        return result;
    }

    private static Calculation error(int resource) {
        return new Calculation(0, 0, 0, null, resource);
    }

    public static String getAdultCategory(double bmi) {

        if (bmi < 18.5) {
            return "Underweight";

        } else if (bmi < 23.0) {
            return "Normal Range";

        } else if (bmi < 25.0) {
            return "Overweight";

        } else {
            return "Obese";
        }
    }

    public static String getChildCategory(int age, String gender, double bmi) {

        double severeUnder;
        double under;
        double acceptable;
        double overweight;

        if (gender.equals("Male")) {

            switch (age) {
                case 6:
                    severeUnder = 12.8;
                    under = 13.1;
                    acceptable = 18.8;
                    overweight = 21.4;
                    break;

                case 7:
                    severeUnder = 13.0;
                    under = 13.3;
                    acceptable = 19.8;
                    overweight = 23.0;
                    break;

                case 8:
                    severeUnder = 13.2;
                    under = 13.6;
                    acceptable = 20.9;
                    overweight = 24.6;
                    break;

                case 9:
                    severeUnder = 13.5;
                    under = 13.8;
                    acceptable = 21.8;
                    overweight = 26.0;
                    break;

                case 10:
                    severeUnder = 13.8;
                    under = 14.1;
                    acceptable = 22.7;
                    overweight = 27.3;
                    break;

                case 11:
                    severeUnder = 14.1;
                    under = 14.5;
                    acceptable = 23.6;
                    overweight = 28.3;
                    break;

                case 12:
                    severeUnder = 14.4;
                    under = 14.8;
                    acceptable = 24.3;
                    overweight = 29.2;
                    break;

                case 13:
                    severeUnder = 14.7;
                    under = 15.1;
                    acceptable = 25.0;
                    overweight = 30.0;
                    break;

                case 14:
                    severeUnder = 15.0;
                    under = 15.4;
                    acceptable = 25.5;
                    overweight = 30.6;
                    break;

                case 15:
                    severeUnder = 15.3;
                    under = 15.8;
                    acceptable = 26.1;
                    overweight = 31.2;
                    break;

                case 16:
                    severeUnder = 15.6;
                    under = 16.1;
                    acceptable = 26.5;
                    overweight = 31.7;
                    break;

                case 17:
                    severeUnder = 15.9;
                    under = 16.3;
                    acceptable = 27.0;
                    overweight = 32.1;
                    break;

                case 18:
                    severeUnder = 16.1;
                    under = 16.6;
                    acceptable = 27.4;
                    overweight = 32.4;
                    break;

                default:
                    return "Unsupported Age";
            }

        } else {

            switch (age) {
                case 6:
                    severeUnder = 12.6;
                    under = 12.8;
                    acceptable = 18.3;
                    overweight = 20.5;
                    break;

                case 7:
                    severeUnder = 12.8;
                    under = 13.1;
                    acceptable = 19.1;
                    overweight = 21.8;
                    break;

                case 8:
                    severeUnder = 13.1;
                    under = 13.4;
                    acceptable = 20.1;
                    overweight = 23.1;
                    break;

                case 9:
                    severeUnder = 13.4;
                    under = 13.7;
                    acceptable = 21.0;
                    overweight = 24.4;
                    break;

                case 10:
                    severeUnder = 13.7;
                    under = 14.1;
                    acceptable = 21.9;
                    overweight = 25.6;
                    break;

                case 11:
                    severeUnder = 14.1;
                    under = 14.4;
                    acceptable = 22.7;
                    overweight = 26.6;
                    break;

                case 12:
                    severeUnder = 14.4;
                    under = 14.8;
                    acceptable = 23.4;
                    overweight = 27.5;
                    break;

                case 13:
                    severeUnder = 14.8;
                    under = 15.2;
                    acceptable = 24.0;
                    overweight = 28.3;
                    break;

                case 14:
                    severeUnder = 15.1;
                    under = 15.5;
                    acceptable = 24.6;
                    overweight = 28.9;
                    break;

                case 15:
                    severeUnder = 15.4;
                    under = 15.8;
                    acceptable = 25.0;
                    overweight = 29.4;
                    break;

                case 16:
                    severeUnder = 15.7;
                    under = 16.1;
                    acceptable = 25.4;
                    overweight = 29.7;
                    break;

                case 17:
                    severeUnder = 15.9;
                    under = 16.3;
                    acceptable = 25.7;
                    overweight = 30.0;
                    break;

                case 18:
                    severeUnder = 16.1;
                    under = 16.5;
                    acceptable = 25.9;
                    overweight = 30.3;
                    break;

                default:
                    return "Unsupported Age";
            }
        }

        if (bmi <= severeUnder) {

            return "Severely Underweight";

        } else if (bmi <= under) {

            return "Underweight";

        } else if (bmi <= acceptable) {

            return "Acceptable Weight";

        } else if (bmi <= overweight) {

            return "Overweight";

        } else {

            return "Severely Overweight";
        }
    }
}
