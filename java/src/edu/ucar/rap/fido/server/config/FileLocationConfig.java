// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FileLocationConfig
//
//  $Id: FileLocationConfig.java,v 1.6 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.file.*;
import edu.ucar.rap.fido.server.*;
import java.util.*;
import org.jdom2.*;

/**
 *
 */
public class FileLocationConfig extends AbstractServerConfig
{
  /**
   *
   */
  public FileLocationConfig()
  {
    super( XML_ELEMENT_FIDO_FILE_LOCATION );
  }

  /**
   *  Configure the file location section.
   */
  protected void configure( Element dataTypeElement )
  {
    List fileLocationEntries = dataTypeElement.getChildren( XML_ELEMENT_FIDO_FILE_LOCATION_ENTRY );
    if( fileLocationEntries.size() > 0 )
    {
      FileLocations locations = FileLocations.getInstance();
      Iterator iter = fileLocationEntries.iterator();
      while ( iter.hasNext() )
      {
        Element entryElement = (Element)iter.next();
        String directory = entryElement.getTextNormalize();
        String dataType = entryElement.getAttributeValue( XML_ATTRIBUTE_FIDO_FILE_LOCATION_DATATYPE );
        String type = entryElement.getAttributeValue( XML_ATTRIBUTE_FIDO_FILE_LOCATION_TYPE );

        ServerLog.debug( ServerLog.MODULE_CONFIG, "Setting file location (" + dataType + ", " + type + ", " + directory + ")" );
        locations.setLocation( dataType, type, directory );
      }
    }
  }

}


