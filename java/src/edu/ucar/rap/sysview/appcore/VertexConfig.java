// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * VertexConfig
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.Point;
import edu.ucar.rap.xml.*;
import org.jdom2.*;

public class VertexConfig implements Config
{

  public String xloc = "100";
  public String yloc = "100";

  public VertexConfig()
  {
  }

  public VertexConfig ( Point p )
  {
    xloc = "" + p.x;
    yloc = "" + p.y;
  }

  public void initFromXML( Element config )
  throws Exception
  {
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
  }

  public Element toXML()
  {
    Element config = new Element( "VERTEX" );

    Attribute classAttribute = new Attribute( XMLizable.CLASS_NAME, getClass().getName() );
    config.setAttribute( classAttribute );

    Attribute xlocAttribute = new Attribute( "xloc", xloc );
    config.setAttribute( xlocAttribute );

    Attribute ylocAttribute = new Attribute( "yloc", yloc );
    config.setAttribute( ylocAttribute );

    return config;
  }

  public SysViewObject makeObject(DiagramObject parent, Config config)
  {
    return null; //should never get here!!
  }
}


