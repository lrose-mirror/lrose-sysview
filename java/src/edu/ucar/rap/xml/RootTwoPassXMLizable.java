// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.util.Map;

/**
 * Represents a root object that does the loading and keeps a reference to the bucket
 * <p>Company: UCAR/NCAR</p>
 * @author braeckel@ucar.edu
 * @version %I%, %G%
 */

public interface RootTwoPassXMLizable extends TwoPassXMLizable
{
  /**
   * The application can (optionally) pass in a version number representing the expected xml
   * version.  If the number specified in the xml does not match the passed-in version, this
   * class will throw AppXmlVersionMismatchException.
   */
  public static final String APP_XML_VERSION_ATTR = "appXmlVersion";

  public void setBucket( Map bucket );

  public Map getBucket();
}


