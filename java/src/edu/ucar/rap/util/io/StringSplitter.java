// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:24 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import java.util.StringTokenizer;

public class StringSplitter
{
//ADD: deal with data conversion exceptions?! throw them?

    public static String[] split(String s) {
        return split(s, " \t");
    }

    public static String[] split(String str, String delim) {
        if (str == null) {return null;}
        StringTokenizer st = new StringTokenizer(str, delim);
        int n = st.countTokens();
        String[] tokens = new String[n];
        for (int i=0; i<n; i++) {
            tokens[i] = st.nextToken();
        }

        return tokens;
    }

    public static int[] splitInts(String s) {
        String[] ss = split(s);
        int n = ss.length;
        int[] array = new int[n];

        for (int i=0; i<n; i++) {
            array[i] = Integer.parseInt(ss[i]);
        }

        return array;
    }

    public static long[] splitLongs(String s) {
        String[] ss = split(s);
        int n = ss.length;
        long[] array = new long[n];

        for (int i=0; i<n; i++) {
            array[i] = Long.parseLong(ss[i]);
        }

        return array;
    }

    public static boolean[] splitBooleans(String s) {
        String[] ss = split(s);
        int n = ss.length;
        boolean[] array = new boolean[n];

        for (int i=0; i<n; i++) {
            array[i] = Boolean.getBoolean(ss[i]);
        }

        return array;
    }

    public static float[] splitFloats(String s) {
        String[] ss = split(s);
        int n = ss.length;
        float[] array = new float[n];

        for (int i=0; i<n; i++) {
            array[i] = Float.parseFloat(ss[i]);
        }

        return array;
    }

    public static double[] splitDoubles(String s) {
        String[] ss = split(s);
        int n = ss.length;
        double[] array = new double[n];

        for (int i=0; i<n; i++) {
            array[i] = Double.parseDouble(ss[i]);
        }

        return array;
    }


}


