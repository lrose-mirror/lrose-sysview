// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.Vector;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: ClusterNetworkMonitor.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */

public class ClusterNetworkMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Integer";


  /**
   * A list of PingMonitor objects for each node of the cluster
   */
  protected Vector networkMonitors;


  /**
   * Default constructor
   */
  public ClusterNetworkMonitor()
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
   * Check all the nodes in a cluster to see if they are pingable (up)
   */
  public void check()
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      createNetworkMonitors();
      checkNetworkMonitors();
      countNodesUp();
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
  public void source( ClusterNetworkMonitor src )
  {
    super.source( src );
    this.networkMonitors = src.networkMonitors;
  }


  /**
   * Count the number of nodes that were pingable
   */
  private void countNodesUp()
  {
    int nodesUp   = 0;
    int nodesDown = 0;

    /* count the number of nodes up and the number down */
    for( int i = 0; i < networkMonitors.size(); i++ )
    {
      Monitor m = (Monitor) networkMonitors.elementAt(i);

      if( m.getValue().equals("true") )
      {
        nodesUp++;
      }
      else
      {
        nodesDown++;
      }
    }

    setValue("" + nodesUp);
  }


  /**
   * Check the PingMonitors in the networkMonitors Vector
   */
  private void checkNetworkMonitors()
  {
    for( int i = 0; i < networkMonitors.size(); i++ )
    {
      Monitor m = (Monitor) networkMonitors.elementAt(i);

      m.check();
    }
  }


  /**
   * Create all the PingMonitor and put them in the networkMonitors Vector
   */
  private void createNetworkMonitors()
  {
    try
    {
      int nodeCount = ((Integer) getExpectedValue()).intValue();

      /* make a place to store the network monitors for each node */
      networkMonitors = new Vector();

      /* make a monitor for each of the nodes */
      for( int i = 0; i < nodeCount; i++ )
      {
        Monitor m = new PingMonitor();

        /* set some information about the network monitors */
        m.setDomain( getDomain() );
        m.setApplication( getApplication() );
        m.setTopic( getTopic() );
        m.setFirewall( getFirewall() );
        m.setGateway( getGateway() );
        m.setHost( getHost() );

        /* set the target */
        if( i == 0 )
        {
          m.setTarget( "Master" );
        }
        else
        {
          m.setTarget( "Node" + i );
        }

        /* add this monitor to the list */
        networkMonitors.addElement( m );
      }
    }
    catch( Throwable t )
    {
      Log.error( "edu.ucar.rap.zudnik.ClusterNetworkMonitor.check(): Could not check cluster network status", t );
    }
  }


  /**
   * Get the message based on the user configuration
   *
   * @param userConfig The user configuration for this monitor
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    if( state == RED )
    {
      return "There are only " + getValue() + " nodes pingable out of the expected " + getExpectedValue() + " nodes.";
    }
    else if( state == YELLOW )
    {
      return "There are " + getValue() + " nodes pingable out of the expected " + getExpectedValue() + " nodes.";
    }
    else if( state == GREEN )
    {
      return "There are " + getValue() + " nodes pingable out of the expected " + getExpectedValue() + " nodes.";
    }
    else if( state == NO_REPORT )
    {
      return "There are " + getValue() + " nodes pingable out of the expected " + getExpectedValue() + " nodes.";
    }
    else
    {
      return "Unable to check the number of pingable nodes on the " + getTarget() + " cluster.  Check that the RMI services are running";
    }
  }


  /**
   * Get the state of this monitor based on user configurable information
   *
   * @param userConfig User configurable information
   */
  public int getState( UserConfig userConfig )
  {
    if( getValue() == null )
    {
      return NO_REPORT;
    }
    else
    {
      int nodesUp   = ((Integer) getValue()).intValue();

      if( nodesUp <= userConfig.getThresholdRed() ) return RED;
      if( nodesUp <= userConfig.getThresholdYellow() ) return YELLOW;
      if( nodesUp > userConfig.getThresholdYellow() ) return GREEN;
    }

    return NO_REPORT;
  }


  /**
   * Get a human readable value string
   *
   * @return A human readable value string
   */
  public String valueToString( )
  {
    return ((Integer) value) + " nodes pingable";
  }


  /**
   * Get a human readable value string
   *
   * @return A human readable value string
   */
  public String expectedValueToString( )
  {
    return ((Integer) expectedValue) + " nodes pingable";
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    float expected  = ( (Integer) getExpectedValue() ).floatValue();
    float redThresh = uc.getThresholdRed();
    float redValue  = expected * ( redThresh / 100F );

    return "Red is fewer than " + redValue + "nodes pingable.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float expected = ( (Integer) getExpectedValue() ).floatValue();
    float yellowThresh = uc.getThresholdYellow();
    float yellowValue  = expected * ( yellowThresh / 100F );

    return "Yellow is fewer than " + yellowValue + " nodes pingable.";
  }


  /**
   * Test this class
   */
  public static void main( String[] args )
  {
    Monitor cnm = new ClusterNetworkMonitor();

    cnm.setFirewall("");
    cnm.setGateway("");
    cnm.setHost("dtra-c1.rap.ucar.edu");
    cnm.setDomain("DTRA");
    cnm.setApplication("general");
    cnm.setTopic("Dtra-c1 Cluster Status");
    cnm.setExpectedValue("32");
    cnm.setTarget("");
    cnm.sendOut();

    UserConfig uc = new UserConfig();

    uc.setThresholdYellow( 31 );
    uc.setThresholdRed( 30 );

    int    state    = ((ClusterNetworkMonitor) cnm).getState( uc );
    String stateStr = Monitor.STATE_TEXT[ state ];
    //String stateStr = (state == GREEN ? "GREEN" : (state == YELLOW ? "YELLOW" : (state == RED ? "RED" : STATE_TEXT[NO_REPORT])));

    System.out.println( "State: " + stateStr + "(" + state + ")" );
  }
}


