// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:38 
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
 * @version $Id: CompositeFileDateMonitor.java,v 1.6 2012/09/25 16:51:57 gaydos Exp $
 */

public class CompositeFileDateMonitor extends CompositeMonitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * Default constructor
   */
  public CompositeFileDateMonitor()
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
    String message;
    int state = getState( userConfig );

    if( state == RED )
    {
      message = "All of the files in the collection are late.";
    }
    else if( state == YELLOW )
    {
      message = "One or more of the files in the collection are late.";
    }
    else if( state == GREEN )
    {
      message = "The collection of files are all on time.";
    }
    else if( state == NO_REPORT )
    {
      message = "Unable to find the dates on the collection of files.";
    }
    else
    {
      Log.warning( "CompositeFileDateMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      message = "Unable to find the dates on the collection of files.";
    }

    message += "\n" + super.getMessage( userConfig );

    return message;
  }


  /**
   *
   */
  public String getLatestExpectedFileString( )
  {
    long latest  = getLatestExpectedFile();
    int  minutes = (int) ( latest / 60 );
    int  seconds = (int) ( latest % 60 );

    return minutes + " minutes and " + seconds + " seconds";
  }


  /**
   *
   */
  public String getLatestFileString( )
  {
    long latest  = getLatestFile();
    int  minutes = (int) ( latest / 60 );
    int  seconds = (int) ( latest % 60 );

    return minutes + " minutes and " + seconds + " seconds";
  }


  /**
   *
   */
  public String expectedValueToString( )
  {
    return getLatestExpectedFileString();
  }


  /**
   *
   */
  public String valueToString( )
  {
    return getLatestFileString();
  }


  /**
   *
   */
  public Object getExpectedValue( )
  {
    return new Long( getLatestExpectedFile() );
  }


  /**
   *
   */
  public Object getValue( )
  {
    return new Long( getLatestFile() );
  }


  /**
   * Get the latest file in the group
   */
  public long getLatestFile( )
  {
    long latest = -1;

    for( int i = 0; i < collection.size(); i++ )
    {
      try
      {
        Monitor m = (Monitor) collection.elementAt(i);
        Number  n = (Number) m.getValue();
        if( n == null ) continue;
        if( n.longValue() > latest )
        {
          latest = n.longValue();
        }
      }
      catch( Throwable t )
      {
        Log.warning( "", t );
      }
    }

    return latest;
  }


  /**
   * Get the latest date of the file collection
   */
  public long getLatestExpectedFile( )
  {
    long   latest = -1;
    Vector value  = getCollection();

    if( value.size() >= 1 )
    {
      Monitor m = (Monitor) value.elementAt(0);
      Number  n = (Number) m.getExpectedValue();
      if( n != null )
      {
        latest = n.longValue();
      }
    }

    for( int i = 0; i < value.size(); i++ )
    {
      Monitor m = (Monitor) value.elementAt(i);
      Number  n = (Number) m.getExpectedValue();
      if( n == null ) continue;
      if( n.longValue() > latest )
      {
        latest = n.longValue();
      }
    }

    return latest;
  }


  /**
   * Get the state of this monitor
   *
   * @param userConfig The user configuration used to get the state
   */
  public int getState( UserConfig userConfig )
  {
    try
    {
      long expectedTime = getLatestExpectedFile();
      long yellow       = (long) ((userConfig.getThresholdYellow() / 100F) * (float) expectedTime);
      long red          = (long) ((userConfig.getThresholdRed() / 100F) * (float) expectedTime);
      long value        = getLatestFile();

      if( value == -1 ) return RED;
      if( value >= red ) return RED;
      else if( value >= yellow ) return YELLOW;
      else if( value < yellow ) return GREEN;
      else return NO_REPORT;
    }
    catch( Throwable t )
    {
      Log.warning( "Unable to get the state in CompositeFileDateMonitor.getState( UserConfig ): ", t );
      return NO_REPORT;
    }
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

    return "Red is later than " + redValue + " seconds.";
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

    return "Yellow is later than " + yellowValue + " seconds.";
  }
}


