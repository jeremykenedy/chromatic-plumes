package com.jeremykenedy.chromaticplumes;

import java.util.Arrays;
import java.util.Random;

public final class PlumeTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[PlumeOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = PlumeOptions.SCHEMA[row][2];
    PlumeOptions defaults = new PlumeOptions(values, new Random(1), false);
    check(
        defaults.palette == 0
            && defaults.density == 1
            && defaults.speed == 1
            && defaults.brightness == 1);
    check(!PlumeOptions.supported(null, "random"));
    check(!PlumeOptions.supported("palette", null));
    check(!PlumeOptions.supported("palette", "invalid"));
    check(!PlumeOptions.supported("randomize_all", "random"));
    check(PlumeOptions.supported("randomize_all", "true"));
    check(PlumeOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = PlumeOptions.SCHEMA[row];
      check(PlumeOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(PlumeOptions.supported(spec[0], values[row]));
        PlumeOptions resolved = new PlumeOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      PlumeOptions fallback = new PlumeOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(PlumeOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      PlumeOptions opts = new PlumeOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.palette >= 0 && opts.palette <= 2 && opts.density >= 0 && opts.density <= 2);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    values[0] = "invalid";
    check(new PlumeOptions(values, new Random(5), false).palette == 0);
  }
}
