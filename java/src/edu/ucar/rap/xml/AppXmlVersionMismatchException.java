// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:28:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

/**
 * An Exception that is thrown when the in-code XML version does not match
 * the appXmlVersion specified in the XML configuration file.
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public class AppXmlVersionMismatchException extends RuntimeException
{
  /**
   * The version found when loading the XML
   */
  private String _foundVersion;

  /**
   * The version that was expected to have been found in the XML
   */
  private String _expectedVersion;

  public AppXmlVersionMismatchException( String message, String expectedVersion, String foundVersion )
  {
    super( message );
    _foundVersion = foundVersion;
    _expectedVersion = expectedVersion;
  }

  public String getExpectedVersion()
  {
    return _expectedVersion;
  }

  public String getFoundVersion()
  {
    return _foundVersion;
  }
}
