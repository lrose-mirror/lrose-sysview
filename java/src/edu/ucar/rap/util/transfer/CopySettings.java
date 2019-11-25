// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.transfer;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * This class contains a simple key-value Map for defining
 * how copies of objecst should be created.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class CopySettings
{
  private static final Logger _log = Logger.getLogger( CopySettings.class.getName() );

  protected Map _settings = new HashMap();

  /**
   * Map keys
   */
  public static final String COPY_DEPTH = "key_CopyDepth";

  /**
   * Map values
   */
  public static final String SHALLOW_COPY = "value_ShallowCopy";
  public static final String DEEP_COPY = "value_DeepCopy";
  public static final String TRUE = Boolean.toString( true );
  public static final String FALSE = Boolean.toString( false );

  public CopySettings()
  {
    // Deep copy by default
    _settings.put( COPY_DEPTH, DEEP_COPY );
  }

  /**
   * Associate the submitted key with the submitted value.
   */
  public void setValue( String key, Object value )
  {
    _settings.put( key, value );
  }

  /**
   * Get the value for the submitted key; may be null.
   */
  public Object getValue( String key )
  {
    return _settings.get( key );
  }

  /**
   * Convenience method for determing copy depth (shallow or deep).
   * Copies are deep by default.
   */
  public boolean isDeep()
  {
    String depth = (String) getValue( COPY_DEPTH );

    return (null == depth) ? true : depth.equals( DEEP_COPY );
  }

  /**
   * If the value of the submitted key is CopySettings.TRUE, return true.
   * Otherwise, return false.
   *
   * @param key
   * @return boolean : true if the value of the submitted
   * key is CopySettings.TRUE, false otherwise.
   */
  public boolean isValueTrue( String key )
  {
    Object value = getValue(key);

    try
    {
      return (null == value) ? false : ( (String) value).equals(CopySettings.TRUE);
    }
    catch( ClassCastException cce )
    {
      _log.warning( "CopySettings.isValueTrue: key '"+key+"' is not associated with a boolean value." );
    }

    return false;
  }

  /**
   * Set the copy depth to CopySettings.SHALLOW_COPY or CopySettings.DEEP_COPY.
   * If the submitted copyDepth is neither of these, the pre-existing copy depth
   * is maintained an a warning is logged.
   *
   * @param copyDepth : CopySettings.SHALLOW_COPY or CopySettings.DEEP_COPY.
   */
  public void setCopyDepth( String copyDepth )
  {
    if( !copyDepth.equals(SHALLOW_COPY) && !copyDepth.equals(DEEP_COPY) )
    {
      _log.warning( "CopySettings.setCopyDepth: '"+copyDepth+"' is not a valid copy depth." );
      return;
    }

    setValue( COPY_DEPTH, copyDepth );
  }
}



