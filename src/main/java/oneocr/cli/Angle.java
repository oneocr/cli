package oneocr.cli;

/** The angle of a page as it is written out, with one decimal. A page turned by -0.04 degrees comes as 359.96 and is level, not turned by 360. */
final class Angle {
    private Angle() {}

    static double shown(double degrees) {
        return Double.isFinite(degrees) ? Math.round(degrees * 10) / 10.0 % 360 : degrees;
    }
}
