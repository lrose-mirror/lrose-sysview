// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;
import java.util.Vector;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: CompositeFileSizeMonitor.java,v 1.8 2012/09/25 16:51:57 gaydos Exp $
 */

public class CompositeFileSizeMonitor extends CompositeMonitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * Default constructor
   */
  public CompositeFileSizeMonitor()
  {
  }


  /**
   * Return the class name of the value stored in this type of monitor
   *
   * @return The class name of the value stored in this type of monitor
   */
  public String getValueType( )
  {
    return VALUE_CLASS_NAME;
  }


  /**
   * Get the message for the e-mail
   *
   * @param userConfig The user configurate to determine the state and the message
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    if( state == RED )
    {
      return "The collection of files is much smaller than expected.";
    }
    else if( state == YELLOW )
    {
      return "The collection of files is smaller than expected.";
    }
    else if( state == GREEN )
    {
      return "The collection of files is the correct size.";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to find the size of the file collection.";
    }
    else
    {
      Log.warning( "CompositeFileSizeMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to find the size of the file collection.";
    }
  }


  /**
   *
   */
  public String expectedValueToString( )
  {
    return getFileCollectionExpectedSize() + " bytes";
  }


  /**
   *
   */
  public String valueToString( )
  {
    return getFileCollectionSize() + " bytes";
  }


  /**
   *
   */
  public Object getExpectedValue( )
  {
    return new Long( getFileCollectionExpectedSize() );
  }


  /**
   *
   */
  public Object getValue( )
  {
    return new Long( getFileCollectionSize() );
  }


  /**
   * Get the size, in bytes, of the file collection
   */
  public long getFileCollectionSize( )
  {
    long   size  = 0;

    if( collection != null )
    {
      for( int i = 0; i < collection.size(); i++ )
      {
        try
        {
          Monitor m = (Monitor) collection.elementAt(i);
          Number  n = (Number) m.getValue();
          size += n.longValue();
        }
        catch( Throwable t )
        {
          Log.warning( "", t );
        }
      }
    }
    else
    {
      Log.info( "CompositeMonitor has no children: " + getDomain() + " - " + getApplication() + " - " + getTopic() + " - " + getHost() );
    }

    return size;
  }


  /**
   * Get the size, in bytes, of the file collection
   */
  public long getFileCollectionExpectedSize( )
  {
    long   size  = 0;
    Vector value = getCollection();

    if( value != null )
    {
      for( int i = 0; i < value.size(); i++ )
      {
        Monitor m = (Monitor) value.elementAt(i);
        Number  n = (Number) m.getExpectedValue();

        size += n.longValue();
      }
    }
    else
    {
      Log.info( "CompositeMonitor has no children: " + getDomain() + " - " + getApplication() + " - " + getTopic() + " - " + getHost() );
    }

    return size;
  }


  /**
   * Get the state of this monitor
   *
   * @param userConfig The user configuration used to get the state
   */
  public int getState( UserConfig userConfig )
  {
    long expectedSize = getFileCollectionExpectedSize();
    long yellow       = (long) ((userConfig.getThresholdYellow() / 100F) * (float) expectedSize);
    long red          = (long) ((userConfig.getThresholdRed() / 100F) * (float) expectedSize);
    long value        = getFileCollectionSize();

    if( value <= red ) return RED;
    else if( value <= yellow ) return YELLOW;
    else if( value > yellow ) return GREEN;
    else return NO_REPORT;
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    float expected  = ( (Long) getExpectedValue() ).floatValue();
    float redThresh = uc.getThresholdRed();
    float redValue  = expected * ( redThresh / 100F );

    return "Red is less than " + redValue + " bytes.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float expected = ( (Long) getExpectedValue() ).floatValue();
    float yellowThresh = uc.getThresholdYellow();
    float yellowValue  = expected * ( yellowThresh / 100F );

    return "Yellow is less than " + yellowValue + " bytes.";
  }
}


