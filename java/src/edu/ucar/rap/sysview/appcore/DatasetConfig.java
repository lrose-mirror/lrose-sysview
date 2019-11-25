// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DatasetConfig
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import org.jdom2.Attribute;
import org.jdom2.Element;

import edu.ucar.rap.xml.XMLizable;
import edu.ucar.rap.sysview.extensions.IMapInfoConst;

public class DatasetConfig implements Config
{
  public String onTop = "true";
  public String dataType = "Unknown";
  public String dataDir = "Unknown";
  public String host = "Unknown";
  public String lateReference = IMapInfoConst.KEY_LAST_REG_TIME;
  public String lateDataSecs = "0";
  public String veryLateDataSecs = "0";
  public String xloc = "300";
  public String yloc = "50";
  public String priority = SysViewStatus.PRIORITY_HIGH_STRING;
  public String status = SysViewStatus.STATUS_DOWN_STRING;
  public String infoLink  = "";
  public String description = "";

  public DatasetConfig()
  {
  }

  public void initFromXML( Element config )
  throws Exception
  {
    Attribute onTopAttribute = config.getAttribute( "onTop" );
    if( onTopAttribute != null )
    {
      onTop = onTopAttribute.getValue();
    }
    Attribute dataTypeAttribute = config.getAttribute( "dataType" );
    if( dataTypeAttribute != null )
    {
    dataType = dataTypeAttribute.getValue();
    }
    Attribute dataDirAttribute = config.getAttribute( "dataDir" );
    if( dataDirAttribute != null )
    {
    dataDir = dataDirAttribute.getValue();
    }
    Attribute hostAttribute = config.getAttribute( "host" );
    if( hostAttribute != null )
    {
    host = hostAttribute.getValue();
    }
    Attribute lateReferenceAttribute = config.getAttribute( "lateReference" );
    if( lateReferenceAttribute != null )
    {
    lateReference = lateReferenceAttribute.getValue();
    }
    Attribute lateDataSecsAttribute = config.getAttribute( "lateDataSecs" );
    if( lateDataSecsAttribute != null )
    {
    lateDataSecs = lateDataSecsAttribute.getValue();
    }
    Attribute veryLateDataSecsAttribute = config.getAttribute( "veryLateDataSecs" );
    if( veryLateDataSecsAttribute != null )
    {
    veryLateDataSecs = veryLateDataSecsAttribute.getValue();
    }
    Attribute xlocAttribute = config.getAttribute( "xloc" );
    if( xlocAttribute != null )
    {
    xloc = xlocAttribute.getValue();
    }
    Attribute ylocAttribute = config.getAttribute( "yloc" );
    if( ylocAttribute != null )
    {
    yloc = ylocAttribute.getValue();
    }
    Attribute priorityAttribute = config.getAttribute( "priority" );
    if( priorityAttribute != null )
    {
    priority = priorityAttribute.getValue();
    }
    Attribute statusAttribute = config.getAttribute( "status" );
    if( statusAttribute != null )
    {
    status = statusAttribute.getValue();
    }
    Attribute infoLinkAttribute = config.getAttribute( "infoLink" );
    if( infoLinkAttribute != null )
    {
    infoLink = infoLinkAttribute.getValue();
    }
    Attribute descriptionAttribute = config.getAttribute( "description" );
    if( descriptionAttribute != null )
    {
    description = descriptionAttribute.getValue();
    }
  }

  public Element toXML()
  {
    Element config = new Element( "THING" );

    Attribute classAttribute = new Attribute( XMLizable.CLASS_NAME, getClass().getName() );
    config.setAttribute( classAttribute );

    Attribute onTopAttribute = new Attribute( "onTop", onTop );
    config.setAttribute( onTopAttribute );

    Attribute dataTypeAttribute = new Attribute( "dataType", dataType );
    config.setAttribute( dataTypeAttribute );

    Attribute dataDirAttribute = new Attribute( "dataDir", dataDir );
    config.setAttribute( dataDirAttribute );

    Attribute hostAttribute = new Attribute( "host", host );
    config.setAttribute( hostAttribute );

    Attribute lateReferenceAttribute = new Attribute( "lateReference", lateReference );
    config.setAttribute( lateReferenceAttribute );

    Attribute lateDataSecsAttribute = new Attribute( "lateDataSecs", lateDataSecs );
    config.setAttribute( lateDataSecsAttribute );

    Attribute veryLateDataSecsAttribute = new Attribute( "veryLateDataSecs", veryLateDataSecs );
    config.setAttribute( veryLateDataSecsAttribute );

    Attribute xlocAttribute = new Attribute( "xloc", xloc );
    config.setAttribute( xlocAttribute );

    Attribute ylocAttribute = new Attribute( "yloc", yloc );
    config.setAttribute( ylocAttribute );

    Attribute statusAttribute = new Attribute( "status", status );
    config.setAttribute( statusAttribute );

    Attribute priorityAttribute = new Attribute( "priority", priority );
    config.setAttribute( priorityAttribute );

    Attribute infoLinkAttribute = new Attribute( "infoLink", infoLink );
    config.setAttribute( infoLinkAttribute );

    Attribute descriptionAttribute = new Attribute( "description", SysViewObject.encodeNL(description ));
    config.setAttribute( descriptionAttribute );

    return config;
  }

  public SysViewObject makeObject(DiagramObject parent, Config config)
  {
    return new DatasetObject(parent, (DatasetConfig)config);
  }
}


