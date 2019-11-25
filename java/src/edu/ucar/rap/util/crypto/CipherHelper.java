package edu.ucar.rap.util.crypto;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.*;
import java.util.Formatter;

/**
 * @author David Hahn (hahnd@ucar.edu)
 * $Id: CipherHelper.java,v 1.3 2015/11/04 19:54:43 hahnd Exp $
 * Copyright 1999-2013 UCARF.  All rights reserved.
 */
public abstract class CipherHelper
{
  /**
   * The symmetric key
   */
  private static byte[] KEY;


  /**
   * The initialization vector
   */
  private static byte[] IV;


  /**
   * Generate random data securely.  Useful for creating a new key and IV
   *
   * @param sizeInBytes Number of bytes of random data (e.g. 16 bytes = 128 bits)
   * @return Securely generated random data
   * @throws NoSuchAlgorithmException Not likely seen
   */
  public static final byte[] generateRandomData( int sizeInBytes ) throws NoSuchAlgorithmException
  {
    byte[] data = new byte[ sizeInBytes ];

    SecureRandom rng = SecureRandom.getInstance( "SHA1PRNG" );
    rng.nextBytes( data );

    return data;
  }


  /**
   * Set the symmetric key used for encryption
   *
   * @param key The symmetric key
   */
  public static void setKey( byte[] key )
  {
    KEY = key;
  }


  /**
   * Set the initialization vector used for encryption
   *
   * @param iv The initialization vector
   */
  public static void setIV( byte[] iv )
  {
    IV = iv;
  }


  /**
   * Encrypt the given string
   *
   * @param plainText Plain text to encrypt
   * @return ciphertext
   */
  public static final byte[] encrypt( String plainText ) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException
  {
    SecretKeySpec key    = new SecretKeySpec( KEY, "AES" );
    Cipher        cipher = Cipher.getInstance( "AES/CBC/PKCS5Padding" );
    byte[]        input  = plainText.getBytes();

    cipher.init( Cipher.ENCRYPT_MODE, key, new IvParameterSpec( IV ) );
    byte[] encrypted = new byte[ cipher.getOutputSize( input.length ) ];
    int    encLen    = cipher.update( input, 0, input.length, encrypted, 0 );
    encLen += cipher.doFinal( encrypted, encLen );

    return encrypted;
  }


  /**
   * Decrypt the given ciphertext
   *
   * @param cipherText The ciphertext
   * @return Plain text
   */
  public static final String decrypt( byte[] cipherText ) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException, InvalidKeyException, ShortBufferException, IllegalBlockSizeException, BadPaddingException
  {
    SecretKeySpec key    = new SecretKeySpec( KEY, "AES" );
    Cipher        cipher = Cipher.getInstance( "AES/CBC/PKCS5Padding" );

    cipher.init( Cipher.DECRYPT_MODE, key, new IvParameterSpec( IV ) );
    byte[] decrypted = new byte[ cipher.getOutputSize( cipherText.length ) ];
    int    decLen    = cipher.update( cipherText, 0, cipherText.length, decrypted, 0 );
    decLen += cipher.doFinal( decrypted, decLen );

    return new String( decrypted ).substring( 0, decLen );
  }


  /**
   * Convert a string to a hex representation
   * 
   * @param bytes The string to convert to hex
   * @return A hex representation of the string
   */
  public static final String toHex( byte[] bytes )
  {
    /* convert the checksum to hex */
    Formatter formatter = new Formatter();
    for( byte b: bytes )
    {
      formatter.format("%02x", b);
    }
    return formatter.toString();
  }


  /**
   * Convert a hex string to a byte representation
   * 
   * @param s The hex string
   * @return The value of the hex string
   */
  public static final byte[] fromHex( String s )
  {
    byte[] value = new byte[ s.length() / 2 ];

    for( int i = 0; i < s.length(); i += 2 )
    {
      int j = Integer.parseInt( s.substring( i, i+2 ), 16 );
      value[i/2] = (byte)( j & 0x000000ff );
    }

    return value;
  }


  /**
   * Compute a checksum of a file
   * @param f The file
   * @return The hexadecimal checksum as a string
   */
  public static final String computeSHA1( File f ) throws NoSuchAlgorithmException, IOException
  {
    if( ! f.exists() )
    {
      return null;
    }

    byte[]          block = new byte[4096];
    MessageDigest sha1  = MessageDigest.getInstance( "SHA-1" );
    DataInputStream in    = new DataInputStream( new FileInputStream( f ) );

    /* compute the checksum with the data in the file */
    while( in.available() > 0 )
    {
      int size = in.read( block, 0, Math.min( block.length, in.available() ) );
      sha1.update( block, 0, size );
    }
    in.close();
    byte[] chksum = sha1.digest();

    /* convert the checksum to hex */
    Formatter formatter = new Formatter();
    for( byte b: chksum )
    {
      formatter.format("%02x", b);
    }

    /* return the hex string */
    return formatter.toString();
  }


  /**
   * Compute a checksum of a file
   * @param s The string
   * @return The hexadecimal checksum as a string
   */
  public static final String computeSHA1( String s ) throws NoSuchAlgorithmException, IOException
  {
    if( s == null )
    {
      return null;
    }

    /* compute the checksum with the data in the file */
    MessageDigest sha1 = MessageDigest.getInstance( "SHA-1" );
    sha1.update( s.getBytes(), 0, s.length() );
    byte[] chksum = sha1.digest();

    /* convert the checksum to hex */
    Formatter formatter = new Formatter();
    for( byte b: chksum )
    {
      formatter.format("%02x", b);
    }

    /* return the hex string */
    return formatter.toString();
  }


  /**
   * This can be used from the command line to create ciphertext from plaintext
   *
   * @param args plaintext
   */
  public static void main( String[] args ) throws Throwable
  {
    if( args.length == 0 ) printUsageAndExit();

    for( int i = 0; i < args.length; i++ )
    {
      if( "-genkey".equals( args[i] ) )
      {
        int bits = Integer.parseInt( args[++i] );
        System.out.println( "Generating key and initialization vector: " + bits + " bits" );
        System.out.println( "  KEY: " + toHex( generateRandomData( bits/8 ) ) );
        System.out.println( "   IV: " + toHex( generateRandomData( bits/8 ) ) );
      }
      else if( "-decrypt".equals( args[i] ) )
      {
        String key = args[++i]; setKey( fromHex( key ) );
        String iv  = args[++i]; setIV( fromHex( iv ) );
        String ct  = args[++i];
        System.out.println( ct + " => " + decrypt( fromHex( ct ) ) );
      }
      else if( "-encrypt".equals( args[i] ) )
      {
        String key = args[++i]; setKey( fromHex( key ) );
        String iv  = args[++i]; setIV( fromHex( iv ) );
        String pt  = args[++i];
        System.out.println( pt + " => " + toHex( encrypt( pt ) ) );
      }
      else
      {
        printUsageAndExit();
      }
    }
  }


  public static void printUsageAndExit()
  {
    System.out.println( "Usage:" );
    System.out.println( "  -genkey  <keysize_in_bits>" );
    System.out.println( "  -decrypt <hex_key> <hex_iv> <hex_ciphertext>" );
    System.out.println( "  -encrypt <hex_key> <hex_iv> <plaintext>" );
    System.exit( 0 );
  }
}
