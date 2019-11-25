// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

/**
 * Helper class for converting byte arrays to and from string
 * arrays of their hex values.
 *
 * TODO: Using StringBuffer for byteToHex below.
 * Not a biggie for now, since use is limited to password
 * encryption decryption
 *
 * @author raines
 */
public class HexByteHelper {


    /**
     * Convert a string of hex values to a array of bytes
     * @param str - string of hex values
     * @return byte array corresponding to the hex values
     */
    public static byte[] hexStringToBytes(String str) {
        int len = str.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Sequence length not even: " + len);
        }

        byte[] b = new byte[len / 2];

        for (int i = len - 1; i > 0; i -= 2) {
            char c = str.charAt(i);

            int bt = 0;

            int ix0 = hexCharToInt(c);
            char cNext = str.charAt(i - 1);

            int ix1 = hexCharToInt(cNext);

            bt = ix0 + 16 * ix1;

            b[i / 2] = (byte) bt;
        }
        return b;
    }

    /**
     * Convert a hex character to its associated decimal int
     * @param c hex character
     * @return decimal int value of the hex character
     */
    public static int hexCharToInt(char c) {
        int ix = 0;
        if (c >= 0x30 && c <= 0x39) {
            ix = c - 0x30;
        } // A-F (upper case)
        else if (c >= 0x41 && c <= 0x46) {
            ix = c - 0x37;
        } // a-f (lower case)
        else if (c >= 0x61 && c <= 0x66) {
            ix = c - 0x57;
        } else {
            throw new IllegalArgumentException("Not a hex value: " + c);

        }
        return ix;
    }

    /**
     * Convert a byte array to a string of hex characters
     * @param data byte array
     * @return string of hex characters
     */
    public static String bytesToHex(byte[] data) {
        StringBuffer buf = new StringBuffer();
        for (int i = 0; i < data.length; i++) {
            buf.append(byteToHex(data[i]).toUpperCase());
        }
        return (buf.toString());
    }

    /**
     * Convert a byte to a 2 character hex string
     *
     * TODO: Use input StringBuffer instead of returning
     * a string since String is immutable
     *
     * @param data byte
     * @return 2 character hex string
     */
    public static String byteToHex(byte data) {
        StringBuffer buf = new StringBuffer();
        // do unsigned right shift to get leftmost 4 bits
        buf.append(toHexChar((data >>> 4) & 0x0F));
        // get rightmost 4 bits
        buf.append(toHexChar(data & 0x0F));
        return buf.toString();
    }

    /**
     *  Convert an int to a hex char.
     * @param i  - input to convert to hex
     * @return - corresponding hex char
     */
    public static char toHexChar(int i) {
        if ((0 <= i) && (i <= 9)) {
            return (char) ('0' + i);
        } else {
            return (char) ('a' + (i - 10));
        }
    }

    /**
     * Convert a string of hex values to a byte
     * @param in
     * @return byte value associated with hx input
     */
    public static byte hexToByte(String in) {
        String str = in;
        int ix = Integer.parseInt(str, 16);
        byte ib = (byte) ix;
        //String st2 = Integer.toString(ib, 16);
        //System.out.println("st2: " + st2);
        return ib;
    }

    // assumes str is valid hex format, even length
    public static void testRoundTrip( String str ){
        byte[] ary = hexStringToBytes( str );
        String e = bytesToHex( ary );
        if ( str.equalsIgnoreCase( e )){
            System.out.println( "testRoundTrip failed: " + str + "  end: " + e );
            System.exit(1);
        }

    }
    public static void main(String[] args) {
        testRoundTrip("0aff" );
    }
}
