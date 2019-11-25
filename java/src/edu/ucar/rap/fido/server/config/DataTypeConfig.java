// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataTypeConfig
//
//  $Id: DataTypeConfig.java,v 1.7 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.server.config;

import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.util.log.*;
import java.util.*;
import org.jdom2.*;

/**
 *  This class configures the list of datatypes from an XML document.
 */
public class DataTypeConfig extends AbstractServerConfig
{
  /**
   *  Create a new DataTypeConfig instance.
   */
  public DataTypeConfig()
  {
    super( XML_ELEMENT_FIDO_DATATYPE );
  }

  /**
   *  Configure the datatype section.
   */
  protected void configure( Element dataTypeElement )
  {
    List dataTypeEntries = dataTypeElement.getChildren( XML_ELEMENT_FIDO_DATATYPE_ENTRY );
    if( dataTypeEntries.size() > 0 )
    {
      //  Clear out the default data source list.
      NotificationMgr.getInstance().clearDataSources();

      Iterator iter = dataTypeEntries.iterator();
      while ( iter.hasNext() )
      {
        Element entryElement = (Element)iter.next();
        String dataType = entryElement.getTextNormalize();
        String dataSource = entryElement.getAttributeValue( XML_ATTRIBUTE_FIDO_DATATYPE_SOURCE );
        NotificationMgr.getInstance().addDataSource( dataType, dataSource.toUpperCase() );
      }
    }
  }
}


