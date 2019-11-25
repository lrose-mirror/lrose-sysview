// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * AnnotationConfig
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import edu.ucar.rap.xml.*;
import org.jdom2.*;

public class AnnotationConfig implements Config
{
  public String onTop = "true";
  public String xloc = "100";
  public String yloc = "100";
  public String color = "0x000000";
  public String font = "Dialog-plain-14";
  public String annotation = "Annotation";
  public String description = "";

  public AnnotationConfig()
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
    Attribute colorAttribute = config.getAttribute( "color" );
    if( colorAttribute != null )
    {
    color = colorAttribute.getValue();
    }
    Attribute fontAttribute = config.getAttribute( "font" );
    if( fontAttribute != null )
    {
    font = fontAttribute.getValue();
    }
    Attribute annotationAttribute = config.getAttribute( "annotation" );
    if( annotationAttribute != null )
    {
    annotation = annotationAttribute.getValue();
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

    Attribute xlocAttribute = new Attribute( "xloc", xloc );
    config.setAttribute( xlocAttribute );

    Attribute ylocAttribute = new Attribute( "yloc", yloc );
    config.setAttribute( ylocAttribute );

    Attribute colorAttribute = new Attribute( "color", color );
    config.setAttribute( colorAttribute );

    Attribute fontAttribute = new Attribute( "font", font );
    config.setAttribute( fontAttribute );

    Attribute annotationAttribute = new Attribute( "annotation", annotation );
    config.setAttribute( annotationAttribute );

    Attribute descriptionAttribute = new Attribute( "description", SysViewObject.encodeNL(description ));
    config.setAttribute( descriptionAttribute );

    return config;
  }

  public SysViewObject makeObject(DiagramObject parent, Config config)
  {
    return new AnnotationObject(parent, (AnnotationConfig)config);
  }
}


