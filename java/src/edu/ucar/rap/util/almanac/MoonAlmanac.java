// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:57:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.almanac;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: National Center for Atmospheric Research</p>
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: MoonAlmanac.java,v 1.7 2013/12/17 18:20:34 tatiana Exp $
 */
public class MoonAlmanac {
  static class Observer {
    int year;
    int month;
    int day;
    int hours;
    int minutes;
    int seconds;
    double tzOffset;
    double latitude;
    double longitude;

    public Observer clone() {
      Observer o = new Observer();
      o.year = year;
      o.month = month;
      o.day = day;
      o.hours = hours;
      o.minutes = minutes;
      o.seconds = seconds;
      o.tzOffset = tzOffset;
      o.latitude = latitude;
      o.longitude = longitude;
      return o;
    }
  }

  private static double[] T45AD = new double[]{
    0, 2, 2, 0, 0, 0, 2, 2, 2, 2,
    0, 1, 0, 2, 0, 0, 4, 0, 4, 2,
    2, 1, 1, 2, 2, 4, 2, 0, 2, 2,
    1, 2, 0, 0, 2, 2, 2, 4, 0, 3,
    2, 4, 0, 2, 2, 2, 4, 0, 4, 1,
    2, 0, 1, 3, 4, 2, 0, 1, 2, 2};

  private static double[] T45AM = new double[]{
    0, 0, 0, 0, 1, 0, 0, -1, 0, -1,
    1, 0, 1, 0, 0, 0, 0, 0, 0, 1,
    1, 0, 1, -1, 0, 0, 0, 1, 0, -1,
    0, -2, 1, 2, -2, 0, 0, -1, 0, 0,
    1, -1, 2, 2, 1, -1, 0, 0, -1, 0,
    1, 0, 1, 0, 0, -1, 2, 1, 0, 0};

  private static double[] T45AMP = new double[]{
    1, -1, 0, 2, 0, 0, -2, -1, 1, 0,
    -1, 0, 1, 0, 1, 1, -1, 3, -2, -1,
    0, -1, 0, 1, 2, 0, -3, -2, -1, -2,
    1, 0, 2, 0, -1, 1, 0, -1, 2, -1,
    1, -2, -1, -1, -2, 0, 1, 4, 0, -2,
    0, 2, 1, -2, -3, 2, 1, -1, 3, -1};

  private static double[] T45AF = new double[]{
    0, 0, 0, 0, 0, 2, 0, 0, 0, 0,
    0, 0, 0, -2, 2, -2, 0, 0, 0, 0,
    0, 0, 0, 0, 0, 0, 0, 0, 2, 0,
    0, 0, 0, 0, 0, -2, 2, 0, 2, 0,
    0, 0, 0, 0, 0, -2, 0, 0, 0, 0,
    -2, -2, 0, 0, 0, 0, 0, 0, 0, -2};

  private static double[] T45AL = new double[]{
    6288774, 1274027, 658314, 213618, -185116,
    -114332, 58793, 57066, 53322, 45758,
    -40923, -34720, -30383, 15327, -12528,
    10980, 10675, 10034, 8548, -7888,
    -6766, -5163, 4987, 4036, 3994,
    3861, 3665, -2689, -2602, 2390,
    -2348, 2236, -2120, -2069, 2048,
    -1773, -1595, 1215, -1110, -892,
    -810, 759, -713, -700, 691,
    596, 549, 537, 520, -487,
    -399, -381, 351, -340, 330,
    327, -323, 299, 294, 0};

  private static double[] T45AR = new double[]{
    -20905355, -3699111, -2955968, -569925, 48888,
    -3149, 246158, -152138, -170733, -204586,
    -129620, 108743, 104755, 10321, 0,
    79661, -34782, -23210, -21636, 24208,
    30824, -8379, -16675, -12831, -10445,
    -11650, 14403, -7003, 0, 10056,
    6322, -9884, 5751, 0, -4950,
    4130, 0, -3958, 0, 3258,
    2616, -1897, -2117, 2354, 0,
    0, -1423, -1117, -1571, -1739,
    0, -4421, 0, 0, 0,
    0, 1165, 0, 0, 8752};


  private static double[] T45BD = new double[]{
    0, 0, 0, 2, 2, 2, 2, 0, 2, 0,
    2, 2, 2, 2, 2, 2, 2, 0, 4, 0,
    0, 0, 1, 0, 0, 0, 1, 0, 4, 4,
    0, 4, 2, 2, 2, 2, 0, 2, 2, 2,
    2, 4, 2, 2, 0, 2, 1, 1, 0, 2,
    1, 2, 0, 4, 4, 1, 4, 1, 4, 2};

  private static double[] T45BM = new double[]{
    0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
    -1, 0, 0, 1, -1, -1, -1, 1, 0, 1,
    0, 1, 0, 1, 1, 1, 0, 0, 0, 0,
    0, 0, 0, 0, -1, 0, 0, 0, 0, 1,
    1, 0, -1, -2, 0, 1, 1, 1, 1, 1,
    0, -1, 1, 0, -1, 0, 0, 0, -1, -2};

  private static double[] T45BMP = new double[]{
    0, 1, 1, 0, -1, -1, 0, 2, 1, 2,
    0, -2, 1, 0, -1, 0, -1, -1, -1, 0,
    0, -1, 0, 1, 1, 0, 0, 3, 0, -1,
    1, -2, 0, 2, 1, -2, 3, 2, -3, -1,
    0, 0, 1, 0, 1, 1, 0, 0, -2, -1,
    1, -2, 2, -2, -1, 1, 1, -1, 0, 0};

  private static double[] T45BF = new double[]{
    1, 1, -1, -1, 1, -1, 1, 1, -1, -1,
    -1, -1, 1, -1, 1, 1, -1, -1, -1, 1,
    3, 1, 1, 1, -1, -1, -1, 1, -1, 1,
    -3, 1, -3, -1, -1, 1, -1, 1, -1, 1,
    1, 1, 1, -1, 3, -1, -1, 1, -1, -1,
    1, -1, 1, -1, -1, -1, -1, -1, -1, 1};

  private static double[] T45BL = new double[]{
    5128122, 280602, 277693, 173237, 55413,
    46271, 32573, 17198, 9266, 8822,
    8216, 4324, 4200, -3359, 2463,
    2211, 2065, -1870, 1828, -1794,
    -1749, -1565, -1491, -1475, -1410,
    -1344, -1335, 1107, 1021, 833,
    777, 671, 607, 596, 491,
    -451, 439, 422, 421, -366,
    -351, 331, 315, 302, -283,
    -229, 223, 223, -220, -220,
    -185, 181, -177, 176, 166,
    -164, 132, -119, 115, 107};


  /**
   * Calls the other getMoonIllumination method
   *
   * @param obsTime Calendar date and time for instant of illumination
   * @return double The illuminated percentage of the moon
   */
  public static double getMoonIllumination(Calendar obsTime) {
    int yearUTC = obsTime.get(Calendar.YEAR);
    int monthUTC = obsTime.get(Calendar.MONTH) + 1;
    int dateUTC = obsTime.get(Calendar.DATE);
    int hourUTC = obsTime.get(Calendar.HOUR_OF_DAY);
    int minuteUTC = obsTime.get(Calendar.MINUTE);
    int secondUTC = obsTime.get(Calendar.SECOND);

    return getMoonIllumination(yearUTC, monthUTC, dateUTC, hourUTC, minuteUTC, secondUTC);
  }


  /**
   * Calculate the illuminated percentage of the moon.  This formula is taken
   * from:  Astromonical Algorithms (Second Edition), Jean Meeus, 1998
   * <p/>
   * <pre>
   * Meaning of variables used in this method body:
   *
   * JDE - Julian Ephemeris Day (JDE) Number of days since the epoch,
   *       -4712 Jan 01, 12:00:00 UTC
   * T   - Julian centuries since the epoch, JDE 2451545.0 or
   *       2000 Jan 01 12:00:00
   * L1  - Moon's mean longitude
   * D   - Mean elongation of the moon
   * M   - Sun's Mean Anomaly
   * M1  - Moon's Mean Anomaly
   * F   - Moon's argument of latitude
   * k   - Illuminated fraction
   *
   * </pre>
   *
   * @param yearUTC   int Year for instant of illumination
   * @param monthUTC  int Month for instant of illumination (1-12)
   * @param dateUTC   int Date for instant of illumination
   * @param hourUTC   int Hour for instant of illumination
   * @param minuteUTC int Minute for instant of illumination
   * @param secondUTC int Second for instant of illumination
   * @return double The illuminated percentage of the moon
   */
  public static double getMoonIllumination(int yearUTC, int monthUTC, int dateUTC, int hourUTC, int minuteUTC, int secondUTC) {
    Calendar epoch = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    Calendar now = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

    /* Julian Day 0 - Jan 01, -4712 12:00:00 UTC */
    epoch.set(Calendar.YEAR, -4712);
    epoch.set(Calendar.MONTH, 0 /* Jan */);
    epoch.set(Calendar.DATE, 1);
    epoch.set(Calendar.HOUR_OF_DAY, 12);
    epoch.set(Calendar.MINUTE, 0);
    epoch.set(Calendar.SECOND, 0);

    /* Instant for which to calculate the moon illumination fraction */
    now.set(Calendar.YEAR, yearUTC);
    now.set(Calendar.MONTH, monthUTC - 1);
    now.set(Calendar.DATE, dateUTC);
    now.set(Calendar.HOUR_OF_DAY, hourUTC);
    now.set(Calendar.MINUTE, minuteUTC);
    now.set(Calendar.SECOND, secondUTC);

    double JDE = (now.getTimeInMillis() - epoch.getTimeInMillis()) / 86400000.0;
    double T = (JDE - 2451545.0) / 36525;

    double L1 = 218.3164477 + (481267.88123421 * T) - (0.0015786 * Math.pow(T, 2)) + (Math.pow(T, 3) / 538841.0) - (Math
      .pow(T, 4) / 65194000.0);
    while (L1 < 0) L1 += 360.0;
    while (L1 >= 360) L1 -= 360.0;

    double D = 297.8501921 + (445267.1114034 * T) - (0.0018819 * Math.pow(T, 2)) + (Math.pow(T, 3) / 545868.0) - (Math
      .pow(T, 4) / 113065000.0);
    while (D < 0) D += 360.0;
    while (D >= 360) D -= 360.0;

    double M = 357.5291092 + (35999.0502909 * T) - (0.0001536 * Math.pow(T, 2)) + (Math.pow(T, 3) / 24490000.0);
    while (M < 0) M += 360.0;
    while (M >= 360) M -= 360.0;

    double M1 = 134.9633964 + (477198.8675055 * T) + (0.0087414 * Math.pow(T, 2)) + (Math.pow(T, 3) / 69699.0) - (Math
      .pow(T, 4) / 14712000.0);
    while (M1 < 0) M1 += 360.0;
    while (M1 >= 360) M1 -= 360.0;

    double F = 93.2720950 + (483202.0175233 * T) - (0.0036539 * Math.pow(T, 2)) - (Math.pow(T, 3) / 3526000.0) + (Math
      .pow(T, 4) / 863310000.0);
    while (F < 0) F += 360.0;
    while (F >= 360) F -= 360.0;


    double i = 180.0
      - D
      - 6.289 * sin(M1)
      + 2.100 * sin(M)
      - 1.274 * sin(2 * D - M1)
      - 0.658 * sin(2 * D)
      - 0.214 * sin(2 * M1)
      - 0.110 * sin(D);

    double k = (1.0 + cos(i)) / 2.0;

    return ((double) Math.round(k * 1000.0)) / 10.0;
  }


  /**
   * Find the date and time of the next full moon
   *
   * @param startDate Calendar Find the next full moon on or after this date
   * @return Calendar The date and time of the next full moon
   */
  public static Calendar getNextNewMoon(Calendar startDate) {
    return getNextMoonPhase(startDate, 0.00);
  }


  /**
   * Find the date and time of the next full moon
   *
   * @param startDate Calendar Find the next full moon on or after this date
   * @return Calendar The date and time of the next full moon
   */
  public static Calendar getNextFirstQuarter(Calendar startDate) {
    return getNextMoonPhase(startDate, 0.25);
  }


  /**
   * Find the date and time of the next full moon
   *
   * @param startDate Calendar Find the next full moon on or after this date
   * @return Calendar The date and time of the next full moon
   */
  public static Calendar getNextFullMoon(Calendar startDate) {
    return getNextMoonPhase(startDate, 0.50);
  }


  /**
   * Find the date and time of the next full moon
   *
   * @param startDate Calendar Find the next full moon on or after this date
   * @return Calendar The date and time of the next full moon
   */
  public static Calendar getNextLastQuarter(Calendar startDate) {
    return getNextMoonPhase(startDate, 0.75);
  }


  /**
   * Find the date and time of the next moon phase
   * <p/>
   * This formula is taken from:  Astromonical Algorithms (Second Edition),
   * Jean Meeus, 1998, Chapter 49 (Phases of the Moon)
   *
   * @param startDate Calendar Find the next full moon on or after this date
   * @param kFraction double Tells us which next phase to find (0.0 = New Moon; 0.25 = First Quarter; 0.50 = Full Moon; 0.75 = Last Quarter)
   * @return Calendar The date and time of the next full moon
   */
  private static Calendar getNextMoonPhase(Calendar startDate, double kFraction) {
    Calendar epoch = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    Calendar nextPhase = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

    /* Julian Day 0 - Jan 01, -4712 12:00:00 UTC */
    epoch.set(Calendar.YEAR, -4712);
    epoch.set(Calendar.MONTH, 0 /* Jan */);
    epoch.set(Calendar.DATE, 1);
    epoch.set(Calendar.HOUR_OF_DAY, 12);
    epoch.set(Calendar.MINUTE, 0);
    epoch.set(Calendar.SECOND, 0);
    epoch.set(Calendar.MILLISECOND, 0);

    double k = (int) (((startDate.get(Calendar.YEAR) + ((double) startDate.get(Calendar.DAY_OF_YEAR) / 365.25)) - 2000) * 12.3685);
    k += kFraction;

    do {
      double T = k / 1236.85;
      double JDE = 2451550.09766
        + 29.530588861 * k
        + 0.00015437 * Math.pow(T, 2)
        - 0.000000150 * Math.pow(T, 3)
        + 0.00000000073 * Math.pow(T, 4);

      nextPhase.setTimeInMillis(epoch.getTimeInMillis() + (long) (JDE * 86400000.0));

      /* increment for the next iteration if we found the previous full moon */
      k += 1.0;
    }
    while (startDate.after(nextPhase));

    return nextPhase;
  }


  public static void main(String[] args) {
    test_getMoonRiseSet();
//    test_getMoonIllumination();
//    test_getNextMoonPhase();
  }


  public static void test_getMoonRiseSet() {
    int JAN = 0;
    int FEB = 1;
    int MAR = 2;
    int APR = 3;
    int MAY = 4;
    int JUN = 5;
    int JUL = 6;
    int AUG = 7;
    int SEP = 8;
    int OCT = 9;
    int NOV = 10;
    int DEC = 11;

    java.text.DateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
    dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

    Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
    c.set(Calendar.YEAR, 2008);
    c.set(Calendar.MONTH, JUN);
    c.set(Calendar.DAY_OF_MONTH, 3);
    c.set(Calendar.HOUR_OF_DAY, 0);
    c.set(Calendar.MINUTE, 0);
    c.set(Calendar.SECOND, 0);

    System.out.print("Moon Rise for " + dateFormat.format(c.getTime()) + ": ");
    System.out.println(dateFormat.format(getMoonRise(c, -105, 40).getTime()));

    System.out.print("Moon Set  for " + dateFormat.format(c.getTime()) + ": ");
    System.out.println(dateFormat.format(getMoonSet(c, -105, 40).getTime()));
  }

  public static void test_getMoonIllumination() {
    System.out.println("  March 2014 New Moon: " + MoonAlmanac.getMoonIllumination(2014, 3, 1, 8, 0, 0));
    System.out.println("  October 2014 Last Q: " + MoonAlmanac.getMoonIllumination(2014, 10, 15, 19, 12, 0));
    System.out.println("  September 2008 Full: " + MoonAlmanac.getMoonIllumination(2008, 9, 15, 9, 13, 0));
    System.out.println("  February 2015 First: " + MoonAlmanac.getMoonIllumination(2015, 2, 25, 17, 14, 0));
  }


  public static void test_getNextMoonPhase() {
    java.text.DateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss z");
    dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

    Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

    c.set(Calendar.YEAR, 2015);
    c.set(Calendar.MONTH, 0);
    c.set(Calendar.DAY_OF_MONTH, 18);
    c.set(Calendar.HOUR_OF_DAY, 0);
    c.set(Calendar.MINUTE, 0);
    c.set(Calendar.SECOND, 0);

    System.out.println("New moon (USNO): 2015-01-20 13:14:00 UTC");
    System.out.println("New moon (java): " + dateFormat.format(getNextNewMoon(c).getTime()) + "\n");

    System.out.println("First Qu (USNO): 2015-01-27 04:48:00 UTC");
    System.out.println("First Qu (java): " + dateFormat.format(getNextFirstQuarter(c).getTime()) + "\n");

    System.out.println("Full moo (USNO): 2015-02-03 23:09:00 UTC");
    System.out.println("Full moo (java): " + dateFormat.format(getNextFullMoon(c).getTime()) + "\n");

    System.out.println("Last Qua (USNO): 2015-02-12 03:50:00 UTC");
    System.out.println("Last Qua (java): " + dateFormat.format(getNextLastQuarter(c).getTime()) + "\n");
  }

  private static double[] getMoonPosition(Observer obs) {
    // julian date
    double jdobs = jd(obs);
    double T = (jdobs - 2451545.0) / 36525;
    double T2 = T * T;
    double T3 = T2 * T;
    double T4 = T3 * T;
    // Moons mean longitude L'
    double LP = 218.3164477 + 481267.88123421 * T - 0.0015786 * T2 + T3 / 538841.0 - T4 / 65194000.0;
    // Moons mean elongation
    double D = 297.8501921 + 445267.1114034 * T - 0.0018819 * T2 + T3 / 545868.0 - T4 / 113065000.0;
    // Suns mean anomaly
    double M = 357.5291092 + 35999.0502909 * T - 0.0001536 * T2 + T3 / 24490000.0;
    // Moons mean anomaly M'
    double MP = 134.9633964 + 477198.8675055 * T + 0.0087414 * T2 + T3 / 69699.0 - T4 / 14712000.0;
    // Moons argument of latitude
    double F = 93.2720950 + 483202.0175233 * T - 0.0036539 * T2 - T3 / 3526000.0 + T4 / 863310000.0;

    // Additional arguments
    double A1 = 119.75 + 131.849 * T;
    double A2 = 53.09 + 479264.290 * T;
    double A3 = 313.45 + 481266.484 * T;
    double E = 1 - 0.002516 * T - 0.0000074 * T2;
    double E2 = E * E;
    // Sums of periodic terms from table 45.A and 45.B
    double Sl = 0.0;
    double Sr = 0.0;
    for (int i = 0; i < 60; i++) {
      double Eterm = 1;
      if (Math.abs(T45AM[i]) == 1) Eterm = E;
      if (Math.abs(T45AM[i]) == 2) Eterm = E2;
      Sl += T45AL[i] * Eterm * sin(rev(T45AD[i] * D + T45AM[i] * M + T45AMP[i] * MP + T45AF[i] * F));
      Sr += T45AR[i] * Eterm * cos(rev(T45AD[i] * D + T45AM[i] * M + T45AMP[i] * MP + T45AF[i] * F));
    }
    double Sb = 0.0;
    for (int i = 0; i < 60; i++) {
      double Eterm = 1;
      if (Math.abs(T45BM[i]) == 1) Eterm = E;
      if (Math.abs(T45BM[i]) == 2) Eterm = E2;
      Sb += T45BL[i] * Eterm * sin(rev(T45BD[i] * D + T45BM[i] * M + T45BMP[i] * MP + T45BF[i] * F));
    }
    // Additional additive terms
    Sl = Sl + 3958 * sin(rev(A1)) + 1962 * sin(rev(LP - F)) + 318 * sin(rev(A2));
    Sb = Sb - 2235 * sin(rev(LP)) + 382 * sin(rev(A3)) + 175 * sin(rev(A1 - F)) +
      175 * sin(rev(A1 + F)) + 127 * sin(rev(LP - MP)) - 115 * sin(rev(LP + MP));
    // geocentric longitude, latitude and distance
    double mglong = rev(LP + Sl / 1000000.0);
    double mglat = rev(Sb / 1000000.0);
    if (mglat > 180.0) mglat = mglat - 360;
    double mr = Math.round(385000.56 + Sr / 1000.0);
    // Obliquity of Ecliptic
    double obl = 23.4393 - 3.563E-9 * (jdobs - 2451543.5);
    // RA and dec
    double ra = rev(atan2(sin(mglong) * cos(obl) - tan(mglat) * sin(obl),
                          cos(mglong))) / 15.0;
    double dec = rev(asin(sin(mglat) * cos(obl) + cos(mglat) * sin(obl) * sin(mglong)));
    if (dec > 180.0) dec = dec - 360;
    // phase angle
    double pa = 180.0 - D - 6.289 * sin(MP) + 2.1 * sin(M) - 1.274 * sin(2 * D - MP)
      - 0.658 * sin(2 * D) - 0.214 * sin(2 * MP) - 0.11 * sin(D);
    // Altitude and azimuth
    double[] altaz = radtoaa(ra, dec, obs);

    return new double[]{ra, dec, mr, altaz[0], altaz[1], rev(pa)};
  }


  private static double jd(Observer obs) {
    double j = jd0(obs.year, obs.month, obs.day);
    j += (obs.hours + ((obs.minutes + obs.tzOffset) / 60.0) + (obs.seconds / 3600.0)) / 24;
    return j;
  }


  private static double jd0(int year, int month, int day) {
    double y = year;
    double m = month;
    if (m < 3) {
      m += 12;
      y -= 1;
    }
    double a = Math.floor(y / 100);
    double b = 2 - a + Math.floor(a / 4);
    double j = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;

    return j;
  }


  private static double[] radtoaa(double ra, double dec, Observer obs) {
    double lst = localSidereal(obs);
    double x = cos(15.0 * (lst - ra)) * cos(dec);
    double y = sin(15.0 * (lst - ra)) * cos(dec);
    double z = sin(dec);
    // rotate so z is the local zenith
    double xhor = x * sin(obs.latitude) - z * cos(obs.latitude);
    double yhor = y;
    double zhor = x * cos(obs.latitude) + z * sin(obs.latitude);
    double azimuth = rev(atan2(yhor, xhor) + 180.0); // so 0 degrees is north
    double altitude = atan2(zhor, Math.sqrt(xhor * xhor + yhor * yhor));

    return new double[]{altitude, azimuth};
  }


  private static double localSidereal(Observer obs) {
    /* Local Sidereal Time (LST)
         1. Convert the GST to decimal hours and the longitude to decimal degrees. If longitude is west then L is negative.
         2. Calculate LST. LST=GST+(L/15)
         3. Reduce LST to a value between 0 and 24 by adding or subtracting multiples of 24. This is the LST in decimal hours.
    */

    double gst = gSidereal(obs);
    double lst = gst + (1.00273790935 * (obs.hours + (obs.minutes + obs.tzOffset + (obs.seconds / 60.0)) / 60.0));
    lst += obs.longitude / 15.0;
    while (lst < 0) lst += 24.0;
    while (lst > 24) lst -= 24.0;

    return lst;
  }


  private static double gSidereal(Observer obs) {
    /* Greenwich Sidereal Time (GST)

      1. Calculate JD (Julian Date) corresponding to 0 hours GMT for this date. (This value should end in .5)
      2. Calculate UT. This is the GMT in decimal hours.
      3. Calculate T. T=(JD-2451545.0)/36525.0
      4. Calculate T0. T0=6.697374558+ (2400.051336*T)+(0.000025862*T2)+(UT*1.0027379093)
      5. Reduce T0 to a value between 0 and 24 by adding or subtracting multiples of 24. This is the GST in decimal hours.
    */

    double jd = jd0(obs.year, obs.month, obs.day);
    double t = (jd - 2451545.0) / 36525.0;
    double to = rev(100.46061837 + t * (36000.770053608 + t * (0.000387933 - t / 38710000.0))) / 15.0;

    return to;
  }


  public static double[] getMoonriseset(int yearUTC, int monthUTC, int dateUTC, double longitude, double latitude) {
    Observer obs = new Observer();

    obs.year = yearUTC;
    obs.month = monthUTC;
    obs.day = dateUTC;
    obs.hours = 0;
    obs.minutes = 0;
    obs.seconds = 0;
    obs.longitude = longitude;
    obs.latitude = latitude;


    //getMoonriseset( obs );
    return getMoonriseset(obs);
  }


  public static double[] getMoonriseset(Observer obs) {
    // obs is a reference variable make a copy
    Observer obscopy = obs.clone();
    obscopy.hours = 0;
    obscopy.minutes = 0;
    obscopy.seconds = 0;
    // array to return -1 means not found
    double[] riseset = new double[]
      {
        -1, -1};
    // elh is the elevation at the hour elhdone is true if elh calculated
    double[] elh = new double[25];
    boolean[] elhdone = new boolean[25];
    for (int i = 0; i <= 24; i++) {
      elhdone[i] = false;
    }
    double[] moontab = getMoonPosition(obscopy);
    elh[0] = moontab[3];
    elhdone[0] = true;
    obscopy.hours = 24;
    moontab = getMoonPosition(obscopy);
    elh[24] = moontab[3];
    elhdone[24] = true;
    // search for moonrise and set
    for (int rise = 0; rise < 2; rise++) {
      boolean found = false;
      double hfirst = 0;
      double hlast = 24;
      obscopy.minutes = 0;
      obscopy.seconds = 0;
      // Try a binary chop on the hours to speed the search
      while (Math.ceil((hlast - hfirst) / 2) > 1) {
        double hmid = (hfirst + Math.round((hlast - hfirst) / 2));
        if (!elhdone[(int) hmid]) {
          obscopy.hours = (int) hmid;
          moontab = getMoonPosition(obscopy);
          elh[(int) hmid] = moontab[3];
          elhdone[(int) hmid] = true;
        }
        if (((rise == 0) && (elh[(int) hfirst] <= 0.0) && (elh[(int) hmid] >= 0.0)) ||
          ((rise == 1) && (elh[(int) hfirst] >= 0.0) && (elh[(int) hmid] <= 0.0))) {
          hlast = hmid;
          found = true;
          continue;
        }
        if (((rise == 0) && (elh[(int) hmid] <= 0.0) && (elh[(int) hlast] >= 0.0)) ||
          ((rise == 1) && (elh[(int) hmid] >= 0.0) && (elh[(int) hlast] <= 0.0))) {
          hfirst = hmid;
          found = true;
          continue;
        }
        break;
      }
      // If the binary chop did not find a 1 hour interval
      if ((hlast - hfirst) > 1) {
        for (int i = (int) hfirst; i < hlast; i++) {
          found = false;
          if (!elhdone[i + 1]) {
            obscopy.hours = i + 1;
            moontab = getMoonPosition(obscopy);
            elh[i + 1] = moontab[3];
            elhdone[i + 1] = true;
          }
          if (((rise == 0) && (elh[i] <= 0.0) && (elh[i + 1] >= 0.0)) ||
            ((rise == 1) && (elh[i] >= 0.0) && (elh[i + 1] <= 0.0))) {
            hfirst = i;
            hlast = i + 1;
            found = true;
            break;
          }
        }
      }

      if (!found) {
        //check last and first numbers
        if ((rise == 1) && (elh[24] >= 0.0) && (elh[0] <= 0.0)) {
          hfirst = 24;
          hlast = 24;
          found = true;
        }
      }
      // simple linear interpolation for the minutes
      if (found) {
        double elfirst = elh[(int) hfirst];
        double ellast = elh[(int) hlast];
        obscopy.hours = (int) hfirst;
        obscopy.minutes = 30;
        moontab = getMoonPosition(obscopy);
        if ((rise == 0) && (moontab[3] <= 0.0)) {
          hfirst = hfirst + 0.5;
          elfirst = moontab[3];
        }
        if ((rise == 0) && (moontab[3] > 0.0)) {
          hlast = hfirst + 0.5;
          ellast = moontab[3];
        }
        if ((rise == 1) && (moontab[3] <= 0.0)) {
          hlast = hfirst + 0.5;
          ellast = moontab[3];
        }
        if ((rise == 1) && (moontab[3] > 0.0)) {
          hfirst = hfirst + 0.5;
          elfirst = moontab[3];
        }
        double eld = Math.abs(elfirst) + Math.abs(ellast);
        riseset[rise] = hfirst + (hlast - hfirst) * Math.abs(elfirst) / eld;
      }
    } // End of rise/set loop
    return (riseset);
  }


  public static String hmString(double t) {
    double hours = Math.abs(t);
    double minutes = Math.round(60.0 * (hours - Math.floor(hours)));
    hours = Math.floor(hours);
    if (minutes >= 60) {
      hours += 1;
      minutes -= 60;
    }
    if (hours >= 24) {
      hours -= 24;
    }
    String hmstr = (t < 0) ? "-" : "";
    hmstr = ((hours < 10) ? "0" : "") + (int) hours;
    hmstr += ((minutes < 10) ? ":0" : ":") + (int) minutes;

    return hmstr;
  }


  public static Calendar getMoonRise(Calendar obsTime, double longitude, double latitude) {
    int yearUTC = obsTime.get(Calendar.YEAR);
    int monthUTC = obsTime.get(Calendar.MONTH) + 1;
    int dateUTC = obsTime.get(Calendar.DATE);
    Calendar moonRise = null;

    double[] moonRiseSet = MoonAlmanac.getMoonriseset(yearUTC, monthUTC, dateUTC, longitude, latitude);
    if (moonRiseSet[0] != -1) {
      double hourUTC = Math.floor(Math.abs(moonRiseSet[0]));
      double minuteUTC = Math.round(60.0 * (Math.abs(moonRiseSet[0]) - Math.floor(Math.abs(moonRiseSet[0]))));

      if (minuteUTC >= 60) {
        hourUTC += 1;
        minuteUTC -= 60;
      }
      if (hourUTC >= 24) {
        hourUTC -= 24;
        dateUTC++;
      }

      moonRise = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

      moonRise.set(Calendar.YEAR, yearUTC);
      moonRise.set(Calendar.MONTH, monthUTC - 1);
      moonRise.set(Calendar.DATE, dateUTC);
      moonRise.set(Calendar.HOUR_OF_DAY, (int) hourUTC);
      moonRise.set(Calendar.MINUTE, (int) minuteUTC);
      moonRise.set(Calendar.SECOND, 0);
    }

    return moonRise;
  }


  public static Calendar getMoonSet(Calendar obsTime, double longitude, double latitude) {
    int yearUTC = obsTime.get(Calendar.YEAR);
    int monthUTC = obsTime.get(Calendar.MONTH) + 1;
    int dateUTC = obsTime.get(Calendar.DATE);
    double naValue = -1;
    Calendar moonRise = null;
    double[] moonRiseSet = MoonAlmanac.getMoonriseset(yearUTC, monthUTC, dateUTC, longitude, latitude);
    if (moonRiseSet[1] != naValue) {
      double hourUTC = Math.floor(Math.abs(moonRiseSet[1]));
      double minuteUTC = Math.round(60.0 * (Math.abs(moonRiseSet[1]) - Math.floor(Math.abs(moonRiseSet[1]))));

      if (minuteUTC >= 60) {
        hourUTC += 1;
        minuteUTC -= 60;
      }
      if (hourUTC >= 24) {
        hourUTC -= 24;
        dateUTC++;
      }

      moonRise = Calendar.getInstance(TimeZone.getTimeZone("UTC"));

      moonRise.set(Calendar.YEAR, yearUTC);
      moonRise.set(Calendar.MONTH, monthUTC - 1);
      moonRise.set(Calendar.DATE, dateUTC);
      moonRise.set(Calendar.HOUR_OF_DAY, (int) hourUTC);
      moonRise.set(Calendar.MINUTE, (int) minuteUTC);
      moonRise.set(Calendar.SECOND, 0);
    }
    return moonRise;
  }


  /**
   * Convenience method to computer the rev in degrees
   *
   * @param angle double
   * @return double
   */
  private static double rev(double angle) {
    while (angle >= 360) angle -= 360;
    while (angle < 0) angle += 360;

    return angle;
//    return angle - Math.floor( angle / 360.0 ) * 360.0;
  }


  /**
   * Convenience method to compute the sin in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double sin(double degrees) {
    return Math.sin(degrees * (Math.PI / 180.0));
  }


  /**
   * Convenience method to compute the cos in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double cos(double degrees) {
    return Math.cos(degrees * (Math.PI / 180.0));
  }


  /**
   * Convenience method to compute the tan in degrees
   *
   * @param degrees double
   * @return double
   */
  private static double tan(double degrees) {
    return Math.tan(degrees * (Math.PI / 180.0));
  }


  /**
   * Convenience method to return the atan in degrees
   *
   * @param oa double
   * @return double
   */
  private static double atan(double oa) {
    return (180.0 / Math.PI) * Math.atan(oa);
  }


  /**
   * Convenience method to return the atan in degrees
   *
   * @param oa double
   * @return double
   */
  private static double atan2(double o, double a) {
    return (180.0 / Math.PI) * Math.atan2(o, a);
  }


  /**
   * Convenience method to return the asin in degrees
   *
   * @param oh double
   * @return double
   */
  private static double asin(double oh) {
    return (180.0 / Math.PI) * Math.asin(oh);
  }


  /**
   * Convenience method to return the acos in degrees
   *
   * @param oa double
   * @return double
   */
  private static double acos(double ah) {
    return (180.0 / Math.PI) * Math.acos(ah);
  }
}


