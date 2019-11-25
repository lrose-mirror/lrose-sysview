// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * FlowLineConfig
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import edu.ucar.rap.xml.*;
import org.jdom2.*;
import java.util.*;
import java.util.logging.*;

public class FlowLineConfig implements Config
{
  private static Logger logger = Logger.getLogger(FlowLineConfig.class.getName());

  public String onTop = "true";
  public String arrow = "1";
  public String description = "";
  public Vector vertices = new Vector();

  public FlowLineConfig()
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
    Attribute arrowAttribute = config.getAttribute( "arrow" );
    if( arrowAttribute != null )
    {
    arrow = arrowAttribute.getValue();
    }
    Attribute descriptionAttribute = config.getAttribute( "description" );
    if( descriptionAttribute != null )
    {
    description = descriptionAttribute.getValue();
    }

    List points = config.getChildren( "VERTEX" );//, Namespace.getNamespace( "http://www.4dwx.org/CQT" ) );
    Iterator it = points.iterator();
    while( it.hasNext() )
    {
      Element pointElement = (Element) it.next();
      try
      {
        VertexConfig vc = (VertexConfig) XMLFactory.makeObject( pointElement );
        vertices.add( vc );
      }
      catch( Throwable t )
      {
        logger.log(Level.SEVERE, "FlowLineConfig.initFromXML() - Unable to make VertexConfig from XML config file." , t );
      }
    }
  }

  public Element toXML()
  {
    Element config = new Element( "THING" );

    Attribute classAttribute = new Attribute( XMLizable.CLASS_NAME, getClass().getName() );
    config.setAttribute( classAttribute );

    Attribute onTopAttribute = new Attribute( "onTop", onTop );
    config.setAttribute( onTopAttribute );

    Attribute arrowAttribute = new Attribute( "arrow", arrow );
    config.setAttribute( arrowAttribute );

    Attribute descriptionAttribute = new Attribute( "description", SysViewObject.encodeNL(description ));
    config.setAttribute( descriptionAttribute );

    Iterator verts = vertices.iterator();
    while( verts.hasNext() )
    {
      Config vertConfig = (Config) verts.next();
      Element vertEle = vertConfig.toXML();
      config.addContent( vertEle );
    }

    return config;
  }

  public SysViewObject makeObject(DiagramObject parent, Config config)
  {
    return new FlowLineObject(parent, (FlowLineConfig)config);
  }
}


