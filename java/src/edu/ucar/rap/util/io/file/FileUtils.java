// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io.file;

/**
 * <p> </p>
 * <p> </p>
 * <p>Company: UCAR/NCAR/RAL</p>
 * @author braeckel
 * @version %I%, %G%
 */

public class FileUtils
{

  /**
   * Returns a String that is the given file's name without the extension.
   * For example, "/tmp/silly.str" would be returned as "/tmp/silly"
   * @param fileName
   * @return
   */
  public static String removeFileExtension( String fileName )
  {
    int indexOfLastPeriod = fileName.lastIndexOf( "." );
    if( indexOfLastPeriod == -1 )
      return fileName;
    return fileName.substring( 0, indexOfLastPeriod );
  }

  /**
   * Returns the given file name's extension.
   * For example, "/tmp/silly.str" would return "str"
   * @param fileName
   * @return
   */
  public static String getFileExtension( String fileName )
  {
    int indexOfLastPeriod = fileName.lastIndexOf( "." );
    return fileName.substring( indexOfLastPeriod + 1 );
  }

  /**
   * Returns the file name from the given file path, based on finding the
   * last file separator in the name ('/' for Unix, '\' for Windows).
   * For example, "/tmp/silly.str" would return "silly.str"
   * @param filePath
   * @return
   */
  public static String getFileName( String filePath )
  {
    String separator = System.getProperty( "file.separator" );
    int indexOfLastSeparator = filePath.lastIndexOf( separator );
    return filePath.substring( indexOfLastSeparator + 1 );
  }

  public static void main( String[] args )
  {
    String fileName = "/tmp/silly.str";
    System.out.println( getFileName( fileName ) );
  }
}


