package org.firstinspires.ftc.teamcode.reworkedarchitecture.utils;

public class AdvMath {
    /**
     * Returns the result of a polynomial of form y=coeff[0]x^n + coeff[1]x^n-1... + coeff[n]
     * @param x the value plugged into the polynomial
     * @param coefficients the coefficients of the polynomial, from highest to lowest degree
     * @return y, the result from plugging x into the function
     */
    public static double polyDeg(double x, double...coefficients) {
        double result = 0;
        for (double c : coefficients) {
            result = result * x + c;
        }
        return result;
    }
}
