package com.jeremykenedy.chromaticplumes;

import java.util.Random;

public final class PlumeOptions {
  public static final String[][] SCHEMA = {
    {"palette", "Palette", "cobalt", "cobalt", "jade", "ember"},
    {"density", "Plume density", "balanced", "wispy", "balanced", "billowing"},
    {"speed", "Motion", "gentle", "slow", "gentle", "flowing"},
    {"brightness", "Lighting", "balanced", "dim", "balanced", "bright"}
  };
  public final int palette, density;
  public final float speed, brightness;

  public PlumeOptions(String[] values, Random random, boolean randomize) {
    int[] choice = new int[SCHEMA.length];
    for (int i = 0; i < choice.length; i++)
      choice[i] = index(i, randomize ? "random" : values[i], random);
    palette = choice[0];
    density = choice[1];
    speed = new float[] {0.55f, 1f, 1.55f}[choice[2]];
    brightness = new float[] {.7f, 1f, 1.3f}[choice[3]];
  }

  private static int index(int row, String value, Random random) {
    String[] spec = SCHEMA[row];
    if ("random".equals(value)) return random.nextInt(spec.length - 3);
    for (int i = 3; i < spec.length; i++) if (spec[i].equals(value)) return i - 3;
    return java.util.Arrays.asList(spec).subList(3, spec.length).indexOf(spec[2]);
  }

  public static int row(String key) {
    for (int i = 0; i < SCHEMA.length; i++) if (SCHEMA[i][0].equals(key)) return i;
    return -1;
  }

  public static boolean supported(String key, String value) {
    if ("randomize_all".equals(key)) return "true".equals(value) || "false".equals(value);
    int row = row(key);
    if (row < 0 || value == null) return false;
    if ("random".equals(value)) return true;
    for (int i = 3; i < SCHEMA[row].length; i++) if (SCHEMA[row][i].equals(value)) return true;
    return false;
  }
}
