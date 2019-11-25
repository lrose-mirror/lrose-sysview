// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by braeckel on May 29, 2008
 */
package edu.ucar.rap.xml;

import java.util.logging.Logger;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import edu.ucar.rap.util.log.LoggerUtils;

public class DefaultErrorHandler implements ErrorHandler {
  private static final Logger _log = Logger.getLogger( DefaultErrorHandler.class.getName() );

  public void warning( SAXParseException ex )
  {
    _log.warning( "Error Parsing config file " + getXMLErrorLocation(ex) );
    LoggerUtils.logStackTrace( _log, ex );
  }

  public void error( SAXParseException ex )
  {
    _log.warning( "Error Parsing config file " + getXMLErrorLocation(ex) );
    LoggerUtils.logStackTrace( _log, ex );
  }

  public void fatalError( SAXParseException ex ) throws SAXException {
    _log.severe( getXMLErrorLocation(ex) );
    _log.throwing( this.getClass().getName(), "fatalError", ex );
    throw ex;
  }

  private String getXMLErrorLocation( SAXParseException ex )
  {
    StringBuffer str = new StringBuffer();

    String systemId = ex.getSystemId();
    if (systemId != null) {
      int index = systemId.lastIndexOf('/');
      if (index != -1)
        systemId = systemId.substring(index + 1);
      str.append(systemId);
    }
    str.append(":");
    str.append(ex.getLineNumber());
    str.append(":");
    str.append(ex.getColumnNumber());

    return str.toString();
  }
}


