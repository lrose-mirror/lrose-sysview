// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;
import java.net.*;
import java.util.*;
import edu.ucar.rap.zudnik.Director;
import edu.ucar.rap.zudnik.db.*;
import edu.ucar.rap.zudnik.command.ZudnikMsgConst;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.HttpMessage;
import java.lang.reflect.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 *
 * @author David Hahn
 * @date Mon Feb 5 14:16:57 MST 2001
 * @version $Id: Monitor.java,v 1.22 2012/09/25 16:51:57 gaydos Exp $
 */
public abstract class Monitor implements java.io.Serializable
{
  /**
   * Value of a critical state
   */
  public static final int RED = 4;


  /**
   * Value of a warning state
   */
  public static final int YELLOW = 3;


  /**
   * Value of an operational state
   */
  public static final int GREEN = 2;


  /**
   * Value of a no report state
   */
  public static final int NO_REPORT = 5;


  /**
   * The text to match the state
   */
  public static final String[] STATE_TEXT = new String[] { "ZERO", "ONE", "GREEN", "YELLOW", "RED", "NO REPORT", "SIX" };


  /**
   * A time stamp of when this monitor was checked
   */
  protected CalendarWrapper date;


  /**
   * The servlet directory
   */
  protected String SERVLET_DIRECTORY = "/servlets/edu.ucar.rap.msg.MsgHandlingServlet";


  /**
   * The host of the monitoring
   */
  protected String host;


  /**
   * The gateway for the host (to monitor a slave node, it must pass through the master node)
   */
  protected String gateway;


  /**
   * The gateway for the firewall; all of our firewalls have the web port open and tomcat running, this allows us to get through and further pass Monitor objects around behind the firewall
   */
  protected String firewall;


  /**
   * The target of this monitor
   */
  protected String target;


  /**
   * The domain to which this monitor belongs
   */
  protected String domain;


  /**
   * The group to which this monitor belongs
   */
  protected String groups;


  /**
   * The application to which this monitor belongs
   */
  protected String application;


  /**
   * The topic to which this monitor is part of
   */
  protected String topic;


  /**
   * The actual value of the item
   */
  protected Object value;


  /**
   * The expected value of the item
   */
  protected Object expectedValue;


  /**
   * Default constructor
   */
  public Monitor( )
  {
  }


  /**
   * Get a string description of this object
   *
   * @return A string description of this object
   */
  public String toString( )
  {
    String type = this.getClass().getName();
    String desc = type + "   " + gateway + "   " + host + "   " + target;

    return desc;
  }


  /**
   * Return the class name of the value stored in this type of monitor
   *
   * @return The class name of the value stored in this type of monitor
   */
  public abstract String getValueType( );


  /**
   * Set the date of this monitor
   *
   * @param date The date this monitor checked its target
   */
  public final void setTimestamp( java.sql.Timestamp date )
  {
    if( this.date == null )
    {
      this.date = CalendarWrapper.now();
    }

    this.date.setTime( date.getTime() / 1000 );
  }


  /**
   * Get the date of this monitor
   *
   * @return The date/time this monitor was checked
   */
  public final CalendarWrapper getTimestamp( )
  {
    return date;
  }


  /**
   * Set the host of this monitor
   *
   * @param host The new host of this monitor
   */
  public final void setHost( String host )
  {
    this.host = host;
  }


   /**
   * Get the host of this monitor
   *
   * @return The host of this monitor
   */
  public final String getHost( )
  {
    return host;
  }


  /**
   * Set the gateway of this host
   *
   * @param gateway The new gateway of this monitor
   */
  public final void setGateway( String gateway )
  {
    this.gateway = gateway;
  }


  /**
   * Get the gateway of this host
   *
   * @return The gateway of this host
   */
  public final String getGateway( )
  {
    return gateway;
  }


  /**
   * Set the firewall of this host ; If this parameter is set the monitor is first sent through tomcat to get through a firewall
   *
   * @param firewall The new firewall of this host
   */
  public final void setFirewall( String firewall )
  {
    this.firewall = firewall;
  }


  /**
   * Get the firewall of this host ; If this parameter is set the monitor is first sent through tomcat to get through a firewall
   *
   * @return The firewall of this host
   */
  public final String getFirewall( )
  {
    return firewall;
  }


  /**
   * Set the target of this monitor
   *
   * @param target The new target of this monitor
   */
  public final void setTarget( String target )
  {
    this.target = target;
  }


  /**
   * Get the target of this monitor
   *
   * @return The target of this monitor
   */
  public final String getTarget( )
  {
    return target;
  }


  /**
   * Set the domain of this monitor
   *
   * @param domain The new domain of this monitor
   */
  public final void setDomain( String domain )
  {
    this.domain = domain;
  }


  /**
   * Get the domain of this monitor
   *
   * @return Domain of this monitor
   */
  public final String getDomain( )
  {
    return domain;
  }


  /**
   * Set the application of this monitor
   *
   * @param application The application of this monitor
   */
  public final void setApplication( String application )
  {
    this.application = application;
  }


  /**
   * Get the application of this monitor
   *
   * @return Application of this monitor
   */
  public final String getApplication( )
  {
    return application;
  }


  /**
   * Set the topic of this monitor
   *
   * @param topic The new topic for this monitor
   */
  public final void setTopic( String topic )
  {
    this.topic = topic;
  }


  /**
   * Get the topic of this monitor
   *
   * @return The topic of this monitor
   */
  public final String getTopic( )
  {
    return topic;
  }


  /**
   * Set the value of the monitor; This data type will vary depending on the type of monitor, so it is saved as an Object
   *
   * @param value The value of the monitor
   */
  public void setValue( Object value )
  {
    if( value instanceof byte[] )
    {
      setValueString( new String( (byte[]) value ) );
    }
    else
    {
      this.value = value;
    }
  }


  /**
   * Get the value of the monitor; This data type will vary depending on the type of monitor, so it is saved as an Object
   *
   * @return The value of the monitor
   */
  public Object getValue( )
  {
    return value;
  }


  /**
   * Set the expected value of the test
   *
   * @param expectedValue The expected value of the test
   */
  public void setExpectedValue( Object expectedValue )
  {
    if( expectedValue instanceof byte[] )
    {
      setExpectedValueString( new String( (byte[]) expectedValue ) );
    }
    else
    {
      this.expectedValue = expectedValue;
    }
  }


  /**
   * Set the expected value from a string
   *
   * @param expectedString The expected value in the form of a string
   */
  public void setExpectedValueString( String expectedString )
  {
    try
    {
      Class       className     = Class.forName( getValueType() );
      Constructor constructor   = className.getConstructor( new Class[] { Class.forName( "java.lang.String" ) } );
      Object      expectedValue = constructor.newInstance( new Object[] { expectedString } );

      setExpectedValue( expectedValue );
    }
    catch( Throwable t )
    {
      Log.error( "Could not set expected value using setExpectedValueString( String ) method in Monitor.  Please override the method for " + this.getClass().getName() + ".", t );
    }
  }


  /**
   * Set the value from a string
   *
   * @param expectedString The expected value in the form of a string
   */
  public void setValueString( String valueString )
  {
    if( valueString == null || valueString.equals("") )
    {
      value = null;
      return;
    }

    try
    {
      /* if we are trying to set a boolean value, the string value may need some adjusting */
      if( getValueType().equals( "java.lang.Boolean" ) )
      {
        /* if the string value is a "t", it should be "true" */
        if( valueString.equals( "t" ) )
        {
          valueString = "true";
        }
        /* if the string value is a "f", it should be "false" */
        else if( valueString.equals( "f" ) )
        {
          valueString = "false";
        }
      }

      Class       className   = Class.forName( getValueType() );
      Constructor constructor = className.getConstructor( new Class[] { Class.forName( "java.lang.String" ) } );
      Object      value       = constructor.newInstance( new Object[] { valueString } );

      setValue( value );
    }
    catch( Throwable t )
    {
      Log.error( "Could not set expected value using setValueString( String ) method in Monitor.  Please override the method for " + this.getClass().getName() + ".", t );
    }
  }


  /**
   * Get the expected value of the test
   *
   * @return The expected value of the test
   */
  public Object getExpectedValue( )
  {
    return expectedValue;
  }


  /**
   * Compared two Monitors, tested fields are: host, gateway, and target
   *
   * @return True if the two objects are equal, otherwise false
   */
  public boolean equals( Monitor m )
  {
    /* make sure that the firewall and gateway parameters are not null */
    if( m.getFirewall() == null ) m.setFirewall("");
    if( m.getGateway() == null ) m.setGateway("");
    if( this.getFirewall() == null ) m.setFirewall("");
    if( this.getGateway() == null ) this.setGateway("");

    if( this.domain.equals(m.domain) &&
      this.application.equals(m.application) &&
      this.topic.equals(m.topic) &&
      this.firewall.equals(m.firewall) &&
      this.host.equals(m.host) &&
      this.gateway.equals(m.gateway) &&
      this.target.equals(m.target) )
    {
      if( this.getClass().getName().equals( m.getClass().getName() ) ) return true;
    }

    return false;
  }


  /**
   * Execute a command and return the input stream from it
   *
   * @param command The UNIX command to execute
   * @return The strings from the input stream from the command
   */
  public static Vector executeCommand( String command )
  {
    try
    {
      Runtime        r = Runtime.getRuntime();
      Process        p = r.exec(command);
      Vector         v = new Vector();
      BufferedReader i = new BufferedReader(new InputStreamReader(p.getInputStream()));
      String         b = null;

      while( (b = i.readLine()) != null )
      {
        v.addElement(b);
      }

      try
      {
        p.waitFor();
      }
      catch( InterruptedException ignore )
      {
      }

      return v;
    }
    catch( Throwable t )
    {
      Log.error( "Could not execute system call: " + command, t );
      Vector v = new Vector();
      v.addElement(t.getMessage());
      return v;
    }
  }


  /**
   * Send this monitor to the next host in the route; after this method is called
   * this monitor will have been checked.
   */
  public void sendOut( )
  {
    Msg     request  = null;
    Msg     response = null;
    Monitor monitor  = null;

    /* build a request for a firewall and send it */
    if( ( getFirewall( ) != null ) && ( ! getFirewall( ).equals( "" ) ) )
    {
      request = new Msg( ZudnikMsgConst.getUniqueID( ), ZudnikMsgConst.COMMAND_PASS_THROUGH );
      request.put( ZudnikMsgConst.KEY_MONITOR, this );

      response = sendOutServlet( request, getFirewall() );
    }

    /* build a request for a gateway and send it */
    else if( (getGateway( ) != null ) && ( ! getGateway( ).equals( "" ) ) )
    {
      request = new Msg( ZudnikMsgConst.getUniqueID( ), ZudnikMsgConst.COMMAND_PASS_THROUGH );
      request.put( ZudnikMsgConst.KEY_MONITOR, this );

      response = sendOutRMI( request, getGateway( ), Director.RMI_TIME_OUT );
    }

    /* build a request for a host and send it */
    else if( ( getHost( ) != null ) && ( ! getHost( ).equals( "" ) ) )
    {
      request = new Msg( ZudnikMsgConst.getUniqueID( ), ZudnikMsgConst.COMMAND_CHECK_MONITOR );
      request.put( ZudnikMsgConst.KEY_MONITOR, this );

      response = sendOutRMI( request, getHost( ), Director.RMI_TIME_OUT );
    }

    /* check the monitor locally */
    else
    {
      check( );
      return;
    }

    /* source the checked monitor */
    monitor = (Monitor) response.get( ZudnikMsgConst.KEY_MONITOR );
    this.source( monitor );
  }


  /**
   * Send this monitor to be checked via a servlet
   *
   * @param request The check request with "this" in it
   * @param host The host with the message handling servlet
   */
  protected Msg sendOutServlet( Msg request, String host )
  {
    try
    {
      URL                url      = new URL("http://" + host + SERVLET_DIRECTORY );
      HttpMessage        httpMsg  = new HttpMessage(url);
      ObjectInputStream  in       = new ObjectInputStream(httpMsg.sendPostMessage(request));
      Msg                response = (Msg) in.readObject();

      return response;
    }
    catch(Throwable t)
    {
      Log.error("Monitor.sendOutServlet", t);
      return request.createResponse();
    }
  }


  /**
   * Send this monitor to be checked via RMI
   *
   * @return A message with the checked monitor
   */
  protected Msg sendOutRMI( Msg request, String host, int timeOut )
  {
    try
    {
      SendOutRMITimerThread rmiTimer = new SendOutRMITimerThread( request, host );
      synchronized( request )
      {
        // Make this a Daemon thread!!!
        rmiTimer.start();
        try
        {
          request.wait( timeOut * 1000 );
        }
        catch( Throwable t ) {}
      }

      if( ! rmiTimer.responseOK )
      {
        Msg     response = request.createResponse();
        Monitor monitor  = (Monitor) response.get(ZudnikMsgConst.KEY_MONITOR);

        monitor.setValue( null );
        Log.info( "Monitor.sendOutRMI: RMI connection timed out to host: " + host + " while trying to check: \n" +
                  " Domain: " + monitor.getDomain() + "\n" +
                  " Application: " + monitor.getApplication() + "\n" +
                  " Topic: " + monitor.getTopic() + "\n" +
                  " Target: " + monitor.getTarget() + "\n"
                );
        return response;
      }
      else
      {
        return rmiTimer.getResponse();
      }
    }
    catch( Throwable t )
    {
      try
      {
        Msg     response = request.createResponse();
        Monitor monitor  = (Monitor) response.get(ZudnikMsgConst.KEY_MONITOR);

        monitor.setValue( null );
        Log.warning("Monitor.sendOutRMI", t);
        return response;
      }
      catch( Throwable t2 )
      {
        Log.error( "Could not set the monitor's value to null after a failed check", t2 );
        return null;
      }
    }
  }


  /**
   * Create a monitor header in the format:
   *
   * DOMAIN - APPLICATION - TOPIC
   *   Host      : ...
   *   Target    : ...
   *   Expected  : ...
   *   Actual    : ...
   *   Thresholds: ...
   *   State     : ...
   */
  public String getMessageHeader( UserConfig userConfig )
  {
    int    state       = this.getState( userConfig );
    String stateString = Monitor.STATE_TEXT[ state ];

    String messageHeader =
      getDomain() + " - " + getApplication() + " - " + getTopic() + "\n" +
      "  Host      : " + getHost() + "\n" +
      "  Target    : " + getTarget() + "\n" +
      "  Expected  : " + expectedValueToString() + "\n" +
      "  Actual    : " + valueToString() + "\n" +
      "  Thresholds: " + "\n" +
      "     Red    : " + getRedStateReason( userConfig ) + "\n" +
      "     Yellow : " + getYellowStateReason( userConfig ) + "\n" +
      "  State     : " + stateString + "\n\n";

    return messageHeader;
  }


  /**
   * Suck information out of a monitor and put it in this one
   *
   * @param src The monitor to suck the information out of
   */
  public void source( Monitor src )
  {
    try
    {
      if( src == null || src.getTimestamp() == null )
      {
        String sourceHost = "< " + getGateway() + " - " + getHost() + " >";

        Log.warning( this.getClass().getName() + " was returned with null timestamp.  Service is possibly down: " + sourceHost, null );

        if( src != null )
        {
          sourceHost = src.getHost();
          src.setTimestamp( new java.sql.Timestamp(new Date().getTime() ) );
          src.setValue( null );
        }
        else
        {
          return;
        }
      }

      setApplication( src.getApplication() );
      setDomain( src.getDomain() );
      setExpectedValue( src.getExpectedValue() );
      setFirewall( src.getFirewall() );
      setGateway( src.getGateway() );
      setHost( src.getHost() );
      setTarget( src.getTarget() );
      setTimestamp( new java.sql.Timestamp( new Date().getTime() ) );
      setTopic( src.getTopic() );
      setValue( src.getValue() );
    }
    catch(Throwable t)
    {
      Log.error("Could not copy information into monitor", t);
    }
  }


  /**
   * Set the monitor's date/time to be the current time
   */
  public void setTimeNow( )
  {
    /* set the time this is being checked */
    date = CalendarWrapper.now();
  }


  /**
   * Checks required values
   */
  public abstract void check( );


  /**
   * Get the state of this monitor depending on the UserConfig
   *
   * @param The user configuration information
   * @return The state of this monitor/userConfig pair
   */
  public abstract int getState( UserConfig userConfig );


  /**
   * Get the value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public abstract String valueToString( );


  /**
   * Get the expected value of this monitor in a human readable format
   *
   * @return A human readable expected value string
   */
  public abstract String expectedValueToString( );


  /**
   * Get the message of this monitor (message describes the state)
   *
   * @return The message of this monitor
   */
  public abstract String getMessage( UserConfig userConfig );


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public abstract String getRedStateReason( UserConfig userConfig );


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public abstract String getYellowStateReason( UserConfig userConfig );
}

class SendOutRMITimerThread extends Thread
{
  private Msg request;
  private Msg response;
  private String host;
  public boolean responseOK = false;

  public SendOutRMITimerThread( Msg request, String host )
  {
    this.request = request;
    this.host = host;
  }

  public Msg getResponse( )
  {
    return response;
  }

  public void run( )
  {
    try
    {
      responseOK = false;
      response = RMIProxy.sendMsg( request, "rmi://" + host + "/" );
      synchronized( request )
      {
          responseOK = true;
          request.notifyAll();
      }
    }
    catch( Throwable t )
    {
      try
      {
        response = request.createResponse();
        synchronized( request )
        {
          responseOK = true;
          request.notifyAll();
        }
        Monitor monitor  = (Monitor) response.get(ZudnikMsgConst.KEY_MONITOR);

        monitor.setValue( null );
        Log.error("Monitor.sendOutRMI", t);
      }
      catch( Throwable t2 )
      {
        Log.error( "Could not set monitor's value to null after failed check", t2 );
      }
    }
  }
}


