// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcessConfig
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import edu.ucar.rap.xml.*;
import org.jdom2.*;

public class ProcessConfig implements Config
{
  public String onTop = "true";
  public String processInstance = "Unknown";
  public String processName = "Unknown";
  public String host = "Unknown";
  public String xloc = "300";
  public String yloc = "150";
  public String priority = SysViewStatus.PRIORITY_HIGH_STRING;
  public String status = SysViewStatus.STATUS_DOWN_STRING;
  public String infoLink  = "";
  public String description = "";

  public ProcessConfig()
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
    Attribute processInstanceAttribute = config.getAttribute( "processInstance" );
    if( processInstanceAttribute != null )
    {
    processInstance = processInstanceAttribute.getValue();
    }
    Attribute processNameAttribute = config.getAttribute( "processName" );
    if( processNameAttribute != null )
    {
    processName = processNameAttribute.getValue();
    }
    Attribute hostAttribute = config.getAttribute( "host" );
    if( hostAttribute != null )
    {
    host = hostAttribute.getValue();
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

    Attribute processInstanceAttribute = new Attribute( "processInstance", processInstance );
    config.setAttribute( processInstanceAttribute );

    Attribute processNameAttribute = new Attribute( "processName", processName );
    config.setAttribute( processNameAttribute );

    Attribute hostAttribute = new Attribute( "host", host );
    config.setAttribute( hostAttribute );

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
    return new ProcessObject(parent, (ProcessConfig)config);
  }
}


