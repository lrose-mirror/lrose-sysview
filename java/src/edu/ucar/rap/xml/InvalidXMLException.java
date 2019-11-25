// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

/**
 * An Exception that is thrown when invalid XML is found
 *
 * @author braeckel@ucar.edu
 */
public class InvalidXMLException extends Exception
{
  public InvalidXMLException( String message )
  {
    super( message );
  }

  public InvalidXMLException( Throwable cause )
  {
    super( cause );
  }

  public InvalidXMLException( String message, Throwable cause )
  {
    super( message, cause );
  }
}


