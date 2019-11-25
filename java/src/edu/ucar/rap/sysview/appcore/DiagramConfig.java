// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DiagramConfig
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import edu.ucar.rap.xml.*;
import java.util.*;
import java.util.logging.*;
import org.jdom2.*;

public class DiagramConfig implements Config
{
  public String label = "DEFAULT LABEL";
  public String xloc  = "100";
  public String yloc  = "100";
  public String windowX  = "0";
  public String windowY  = "0";
  public String windowWidth  = "1000";
  public String windowHeight  = "1000";
  public String priority  = "PRIORITY_HIGH";
  public String status  = "STATUS_OKAY";
  public String infoLink  = "";
  public String description  = "";

  private ArrayList thingList = new ArrayList();
  private ArrayList subdiagramList = new ArrayList();

  private static Logger logger = Logger.getLogger(DiagramConfig.class.getName());

  public DiagramConfig()
  {
  }

  public DiagramConfig( DiagramObject root )
  {
    try
    {
      label = root.getLabel();
      xloc = "" + root.getXLocation();
      yloc = "" + root.getYLocation();
      windowX = "" + root.getWindowX();
      windowY = "" + root.getWindowY();
      windowWidth = "" + root.getWindowWidth();
      windowHeight = "" + root.getWindowHeight();
      status = SysViewStatus.statusToString( root.getStatus() );
      priority = SysViewStatus.priorityToString( root.getPriority() );
      infoLink = root.getInfoLink();
      description = root.getDescription();

      Enumeration children = root.getChildren(); // sub-diagrams
      while( children.hasMoreElements() )
      {
        SysViewObject svObj = (SysViewObject) children.nextElement();
        if( svObj instanceof DiagramObject )
        {
          DiagramObject dObj = (DiagramObject) svObj;
          DiagramConfig sub = new DiagramConfig( dObj );
          subdiagramList.add( sub );
        }
        else // must be a thingy
        {
          Config thingConfig = svObj.makeConfig();
          thingList.add( thingConfig );
        }
      }
    }
    catch( Throwable t )
    {
      logger.log(Level.SEVERE, "Can't create DiagramConfig for writing XML", t );
    }
  }

  public ArrayList getThingies()
  {
    return thingList;
  }

//  private ArrayList annotationList = new ArrayList();
//  private ArrayList flowlineList = new ArrayList();

  public ArrayList getDiagrams()
  {
    return subdiagramList;
  }

//  public ArrayList getAnnotations()
//  {
//    return annotationList;
//  }
//
//  public ArrayList getFlowlines()
//  {
//    return flowlineList;
//  }

  public void initFromXML( Element config )
  throws Exception
  {
    Attribute labelAttribute = config.getAttribute( "label" );
    if( labelAttribute != null )
    {
      label = labelAttribute.getValue();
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
    Attribute windowXAttribute = config.getAttribute( "windowX" );
    if( windowXAttribute != null )
    {
      windowX = windowXAttribute.getValue();
    }
    Attribute windowYAttribute = config.getAttribute( "windowY" );
    if( windowYAttribute != null )
    {
      windowY = windowYAttribute.getValue();
    }
    Attribute windowWidthAttribute = config.getAttribute( "windowWidth" );
    if( windowWidthAttribute != null )
    {
      windowWidth = windowWidthAttribute.getValue();
    }
    Attribute windowHeightAttribute = config.getAttribute( "windowHeight" );
    if( windowHeightAttribute != null )
    {
      windowHeight = windowHeightAttribute.getValue();
    }
    Attribute statusAttribute = config.getAttribute( "status" );
    if( statusAttribute != null )
    {
      status = statusAttribute.getValue();
    }
    Attribute priorityAttribute = config.getAttribute( "priority" );
    if( priorityAttribute != null )
    {
      priority = priorityAttribute.getValue();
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

    List subdiagrams = config.getChildren( "DIAGRAM" );//, Namespace.getNamespace( "http://www.4dwx.org/CQT" ) );
    Iterator it = subdiagrams.iterator();
    while( it.hasNext() )
    {
      Element subdiagramElement = (Element) it.next();
      try
      {
        DiagramConfig dc = (DiagramConfig) XMLFactory.makeObject( subdiagramElement );
        subdiagramList.add( dc );
      }
      catch( Throwable t )
      {
        logger.log(Level.SEVERE, "DiagramConfig.initFromXML() - Unable to make Sub Diagram Config from XML config file." , t );
      }
    }


    // Process any OTHER unknown nested elements, which may have more diagrams or things within them
    // These elements should not be made, but still conform to valid XML
    List others = config.getChildren( "OTHER" );
    it = others.iterator();
    while( it.hasNext() )
    {
      initFromXML( (Element)( it.next() ) );
    }

    List things = config.getChildren( "THING" );//, Namespace.getNamespace( "http://www.4dwx.org/CQT" ) );
    it = things.iterator();
    while( it.hasNext() )
    {
      Element thing = (Element) it.next();
      try
      {
        Config c = (Config) XMLFactory.makeObject( thing );
        thingList.add( c );
      }
      catch( Throwable t )
      {
        logger.log(Level.SEVERE, "DiagramConfig.initFromXML() - Unable to make Config from XML config file." , t );
      }
    }

  }

  public Element toXML()
  {
    Element config = new Element( "DIAGRAM" );

    Attribute classAttribute = new Attribute( XMLizable.CLASS_NAME, getClass().getName() );
    config.setAttribute( classAttribute );

    Attribute labelAttribute = new Attribute( "label", label );
    config.setAttribute( labelAttribute );

    Attribute xlocAttribute = new Attribute( "xloc", xloc );
    config.setAttribute( xlocAttribute );

    Attribute ylocAttribute = new Attribute( "yloc", yloc );
    config.setAttribute( ylocAttribute );

    Attribute windowXAttribute = new Attribute( "windowX", windowX );
    config.setAttribute( windowXAttribute );

    Attribute windowYAttribute = new Attribute( "windowY", windowY );
    config.setAttribute( windowYAttribute );

    Attribute windowWidthAttribute = new Attribute( "windowWidth", windowWidth );
    config.setAttribute( windowWidthAttribute );

    Attribute windowHeightAttribute = new Attribute( "windowHeight", windowHeight );
    config.setAttribute( windowHeightAttribute );

    Attribute statusAttribute = new Attribute( "status", status );
    config.setAttribute( statusAttribute );

    Attribute priorityAttribute = new Attribute( "priority", priority );
    config.setAttribute( priorityAttribute );

    Attribute infoLinkAttribute = new Attribute( "infoLink", infoLink );
    config.setAttribute( infoLinkAttribute );

    Attribute descriptionAttribute = new Attribute( "description", SysViewObject.encodeNL(description ));
    config.setAttribute( descriptionAttribute );

    Iterator subDiagrams = getDiagrams().iterator();
    while( subDiagrams.hasNext() )
    {
      Config diagConfig = (Config) subDiagrams.next();
      Element diagEle = diagConfig.toXML();
      config.addContent( diagEle );
    }

    Iterator subThingies = getThingies().iterator();
    while( subThingies.hasNext() )
    {
      Config thingConfig = (Config) subThingies.next();
      Element thingEle = thingConfig.toXML();
      config.addContent( thingEle );
    }

//    List subdiagrams = config.getChildren( "DIAGRAM" );//, Namespace.getNamespace( "http://www.4dwx.org/CQT" ) );
//    Iterator it = subdiagrams.iterator();
//    while( it.hasNext() )
//    {
//      Element subdiagramElement = (Element) it.next();
//      try
//      {
//        DiagramConfig dc = (DiagramConfig) XMLFactory.makeObject( subdiagramElement );
//        subdiagramList.add( dc );
//      }
//      catch( Throwable t )
//      {
//        logger.log(Level.SEVERE, "DiagramConfig.initFromXML() - Unable to make Sub Diagram Config from XML config file." , t );
//      }
//    }
//
//
//    List things = config.getChildren( "THING" );//, Namespace.getNamespace( "http://www.4dwx.org/CQT" ) );
//    it = things.iterator();
//    while( it.hasNext() )
//    {
//      Element thing = (Element) it.next();
//      try
//      {
//        Config c = (Config) XMLFactory.makeObject( thing );
//        thingList.add( c );
//      }
//      catch( Throwable t )
//      {
//        logger.log(Level.SEVERE, "DiagramConfig.initFromXML() - Unable to make Config from XML config file." , t );
//      }
//    }


    return config;
  }

  public SysViewObject makeObject(DiagramObject parent, Config config)
  {
    return null; // should never get here
  }
}






