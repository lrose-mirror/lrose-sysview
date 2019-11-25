// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;


import javax.crypto.*;
import javax.crypto.spec.*;

import java.util.*;


/**
 * Provides support for encoding and decoding passwords so they are not placed in
 * configuration files in clear text.
 * It works by using the Key associates with the desKeyData below, so changing
 * desKeyData will generate different encodings.
 * The low level encoding returns a byte array, that byte array is converted to a
 * a string of hex values (two for each byte).
 * The hex encoded is utilized to eliminate any kind of special characters in the
 * encoded value, so that they may be placed in a text configuration file with no
 * problems.
 *
 * Usage:
 * Starting with database password YoHoho
 * Create an EncryptionHelper eh
 * String enc = eh.encode( "YoHoho )
 * Place enc in your configuration files
 * Later read the configuration value and get the String enc
 * String pass = eh.decode( enc )
 *
 * Testing:
 * The main associated with  this class runs tests, generating various random
 * strings, encoding and then decoding
 *
 * Warning:
 * If you make changes in this code make sure to test it on windoze as well
 * as linux boxes, as I have seen the same test pass on one but fail on the other.
 * (Although this was probably before I used my own hex code routines).
 *
 * @author raines
 */
public class EncryptionHelper {

    private static final byte[] desKeyData = "ecretsay_eykay".getBytes();
    private boolean debug = false; 

    private Cipher getEncryptCipher() {
        try {
            DESKeySpec desKeySpec = new DESKeySpec(desKeyData);
            SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance("DES");
            SecretKey desKey = secretKeyFactory.generateSecret(desKeySpec);
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(Cipher.ENCRYPT_MODE, desKey);
            return cipher;
        } catch (Exception ex) {
            return null;
        }
    }

    private Cipher getDecryptCipher() {
        try {
            DESKeySpec desKeySpec = new DESKeySpec(desKeyData);
            SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance("DES");
            SecretKey desKey = secretKeyFactory.generateSecret(desKeySpec);
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(Cipher.DECRYPT_MODE, desKey);
            return cipher;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Encrypt an input string.
     * The encrypted string is encoded to hex values for placing
     * in text configuration files.
     *
     * @param inPlain  - plain text string to encode
     * @return encoded string of hex characters
     */
    public String encrypt(String inPlain) {
        try {
            byte[] msgIn = inPlain.getBytes();

            byte[] msgEncrypt = getEncryptCipher().doFinal(msgIn);

            if (debug) {
                System.out.println("msgEncrypt: " + new String(msgEncrypt));
            }

            String codedHex = HexByteHelper.bytesToHex(msgEncrypt);
            return codedHex;

        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Decrypts a string encrypted by the above encrypt.
     * The above encrypt returns a string of hex values.
     *
     * @param codedHex  - encrypted string to decrypt
     * @return the clear text
     */
    public String decrypt(String codedHex) {
        try {

            byte[] coded = HexByteHelper.hexStringToBytes(codedHex);

            byte[] plain = getDecryptCipher().doFinal(coded);

            String plainStr = new String(plain);

            return plainStr;

        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Tests that encoding and then decoding result in the same value
     * as the input.
     *
     * @param in  input string for test
     * @throws java.lang.Exception
     */
    public void testRoundTrip(String in) throws Exception {
        final String methodName = "EncryptionHelper.testRoundTrip() ";

        System.out.println(methodName + "start testRoundTrip: " + in);
        
        String enHexStr = encrypt(in);
        System.out.println(methodName + "enHexStr: " + enHexStr);
        
        String deHexStr = decrypt(enHexStr);

        if (deHexStr == null) {
            System.out.println(methodName + "hex decrypt null failed: in " + in);
            System.exit(1);
            throw new Exception("hex decrypt null failed: in " + in);
        }

        System.out.println(methodName + "deHexStr: " + deHexStr);

        if (deHexStr.equals(in)) {
            System.out.println(methodName + "Yup it worked");
        } else {
            System.out.println(methodName + "FAILED");
            System.out.println(methodName + "hex decrypt failed: in " + in );
            System.exit(1);
            throw new Exception("hex decrypt failed: in " + in);
        }
    }

    /**
     * For testing, generate a random string of length less than max
     *
     * @param r  Random generator for reuse
     * @param max maximum length of the returned string
     * @return
     */
    public static String getRandomString(Random r, int max){
        StringBuffer sb = new StringBuffer();
        int len = 1 + r.nextInt( max );
        int t = 0;
        for (int i = 1; i <= len; i++) {
            t = r.nextInt(255);
            sb.append( (byte) t );
        }
        //System.out.print("random String: " + sb.toString());
        return sb.toString();
    }
    
    private static final String ARGUMENT_DECRYPT = "decrypt";
    private static final String ARGUMENT_ENCRYPT = "encrypt";
    private static final String ARGUMENT_MODE = "mode";
    private static final String ARGUMENT_PREFIX = "-";
    
    public static void main(String[] args) throws Exception {

        if (0 == args.length) {
            printUsage();
        }
        else {
            boolean isEncrypt = false;
            List<String> inputStrings = new ArrayList<String>();
            for (int index=0; index<args.length; index++) {
                String argument = args[index];
                if (argument.startsWith(ARGUMENT_PREFIX)) {
                    argument = argument.substring(ARGUMENT_PREFIX.length()).toLowerCase();
                    if (argument.startsWith(ARGUMENT_ENCRYPT)) {
                        isEncrypt = true;
                    }
                    else if (argument.startsWith(ARGUMENT_MODE)) {
                        isEncrypt = (0 <= argument.indexOf(ARGUMENT_ENCRYPT));
                    }
                }
                else {
                    inputStrings.add(argument);
                }
            }
            
            EncryptionHelper helper = new EncryptionHelper();
            for (int index=0; index<inputStrings.size(); index++) {
                String inputString = inputStrings.get(index);
                String outputString =  (isEncrypt ? helper.encrypt(inputString) : helper.decrypt(inputString));
                System.out.println(outputString);
            }
        }
    }

    static void printUsage() {
        System.out.println("Usage: java EncryptionHelper [-mode] stringData");
        System.out.println("    -mode: Optional, the default is -decript.");
        System.out.println("           available options: -encrypt / -decrypt / -mode=encrypt / -mode=decrypt");
        System.out.println("           -encrypt / -mode=encrypt : returns the encrypted value");
        System.out.println("           -decrypt / -mode=decrypt : returns the decrypted value");
        System.out.println("    Fore example:");
        System.out.println("    To decrypt the string [abc]: java EncryptionHelper abc");
        System.out.println("        java EncryptionHelper abc");
        System.out.println("        java EncryptionHelper -decrypt abc");
        System.out.println("        java EncryptionHelper -mode=decrypt abc");
        System.out.println("    To encrypt the string [abc]:");
        System.out.println("        java EncryptionHelper -encrypt abc");
        System.out.println("        java EncryptionHelper -mode=encrypt abc");
    }
    
    static void test(String[] args) throws Exception {

        EncryptionHelper te = new EncryptionHelper();
        te.testRoundTrip("fubar / % is it all//");

        // test with strings of doubles
        te.testRoundTrip("0.4718080591797019");
        for (int ix = 0; ix < 10000; ix++) {
            te.testRoundTrip(String.valueOf(Math.random()));
        }

        // test with random character strings
        Random r = new Random();
        System.out.println( getRandomString(r, 4) );
        System.out.println( getRandomString(r, 4) );

        // max length 100 strings
        for(int ix=0; ix<10000; ix++){
            te.testRoundTrip( getRandomString(r, 100) );
        }

        // max length 10 strings
        for(int ix=0; ix<10000; ix++){
            te.testRoundTrip( getRandomString(r, 10) );
        }

    }
}
