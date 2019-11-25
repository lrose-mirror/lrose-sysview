// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.Vector;
import java.util.TimeZone;
import java.util.Calendar;
import java.util.Locale;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: CompositeMonitor.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */
public abstract class CompositeMonitor extends edu.ucar.rap.zudnik.monitor.Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.util.Vector";


  /**
   * The collection of other monitors
   */
  protected Vector collection;


  /**
   * Default constructor
   */
  public CompositeMonitor()
  {
    setTarget( "Composite" );
  }


  /**
   * Pick out all the monitors needed from the list
   */
  public CompositeMonitor( String domain, String application, String topic, Vector list )
  {
    setDomain( domain );
    setApplication( application );
    setTopic( topic );
    addMonitors( list );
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
   * Get the collection of monitors
   *
   * @return A Vector of Monitor objects
   */
  public Vector getCollection( )
  {
    return collection;
  }


  /**
   * Get all the messages from the child monitors and put them in one String
   *
   * @param userConfig The user configuration object
   * @return The messages from all of the child monitors
   */
  public String getMessage( UserConfig userConfig )
  {
    try
    {
      String message = "";

      for( int i = 0; i < collection.size(); i++ )
      {
        Monitor m = (Monitor) collection.elementAt( i );

        message += "  " + m.getMessage( userConfig ) + "\n";
      }

      return message;
    }
    catch( Throwable t )
    {
      Log.error( "Could not get messages from all child monitors", t );
      return null;
    }
  }


  /**
   * Check all of the monitors
   */
  public void check( )
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      if( collection != null )
      {
        for( int i = 0; i < collection.size(); i++ )
        {
          Monitor m = (Monitor) collection.elementAt(i);
          m.sendOut();
        }
      }
      else
      {
        Log.info( "CompositeMonitor has no children: " + getDomain() + " - " + getApplication() + " - " + getTopic() + " - " + getHost() );
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
    }
  }


  /**
   * Suck information out of a monitor and put it in this one
   *
   * @param src The monitor to suck the information out of
   */
  public void source( CompositeMonitor src )
  {
    super.source( src );
    this.collection = src.getCollection();
  }


  /**
   * Add a monitor to the collection
   *
   * @param monitor The monitor to add to the collection
   */
  public void addMonitor( Monitor monitor )
  {
    if( collection == null )
    {
      collection = new Vector();
    }

    collection.addElement( monitor );
  }


  /**
   * Pick out all the monitors needed from the list
   *
   * @param list A list of monitors
   */
  public void addMonitors( Vector list )
  {
    if( collection == null )
    {
      collection = new Vector();
    }

    for( int i = 0; i < list.size(); i++ )
    {
      Monitor m = (Monitor) list.elementAt(i);

      if( getDomain().equals( m.getDomain() ) &&
          getApplication().equals( m.getApplication() ) &&
          getTopic().equals( m.getTopic() ) )
      {
        addMonitor( m );
      }
    }
  }


  /**
   * This method is abstract, but has no meaning in this case
   *
   * @param value not used
   */
  public void setValueString( String value )
  {
    /* Do nothing */
  }
}


