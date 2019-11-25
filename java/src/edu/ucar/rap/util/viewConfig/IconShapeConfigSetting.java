// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:50:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * Created by braeckel on Sep 1, 2008
 */
package edu.ucar.rap.util.viewConfig;

/**
 * Represents a an icon shape configuration setting, which can be 'Square', 'Triangle', or 'Circle'
 *
 * @author      Aaron Braeckel
 */
public class IconShapeConfigSetting extends ListConfigSetting
{
  public static final String SQUARE = "Square";
  public static final String TRIANGLE = "Triangle";
  public static final String CIRCLE = "Circle";

  private static String[] _shapes = new String[] {
    SQUARE,
    TRIANGLE,
    CIRCLE,
  };

  public IconShapeConfigSetting()
  throws ConfigException
  {
    super( _shapes, _shapes,
           new ListConfigRestriction( ListConfigRestriction.SINGLE_SELECT, true ) );


    setLabel( "Shape" );
  }

  public IconShapeConfigSetting(String shapeName) throws ConfigException
  {
    this();
    setInitialSelectedValue( shapeName );
    setSelectedValue( shapeName );
  }

  public IconShapeConfigSetting( IconShapeConfigSetting other )
  throws ConfigException
  {
    super( other );
  }

  public void setShape( String shapeName ){
    setSelectedValue( shapeName );
  }

  /**
   * Return a copy of this ConfigSetting
   *
   * @return a copy of this ConfigSetting
   */
  public Object clone()
  {
    IconShapeConfigSetting clonedCS = null;

    try
    {
      clonedCS = new IconShapeConfigSetting(this);
    }
    catch( ConfigException ce )
    {
      ce.printStackTrace();
    }

    return clonedCS;
  }
}


