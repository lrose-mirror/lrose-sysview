// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.db;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.time.CalendarWrapper;

import edu.ucar.rap.msg.SendMail;

/**
 * Stores information for a particular user/domain/application/topic
 *
 *
 * @author David Hahn
 * @date Thu May 31 11:49:41 MDT 2001
 * @version $Id: UserConfig.java,v 1.34 2012/09/25 16:51:57 gaydos Exp $
 */
public class UserConfig implements java.io.Serializable
{
  /**
   * The username of this user
   */
  protected String username;


  /**
   * The e-mail address of this user
   */
  protected String email;


  /**
   * The domain of this configuration
   */
  protected String domain;


  /**
   * The application of this configuration
   */
  protected String application;


  /**
   * The topic of this configuration
   */
  protected String topic;


  /**
   * The value at which this is a yellow alert (different monitors handle this differently e_g_ %, late time, etc...)
   */
  protected float thresholdYellow;


  /**
   * The value at which this is a red alert (different monitors handle this differently e_g_ %, late time, etc...)
   */
  protected float thresholdRed;


  /**
   * This is the last state of this user config
   */
  protected int lastState;


  /**
   * This tells us whether or not an e-mail should be sent for a transition to red
   */
  protected boolean sendTransitionToRed;


  /**
   * This tells us whether or not an e-mail should be sent for a transition to yellow
   */
  protected boolean sendTransitionToYellow;


  /**
   * This tells us whether or not an e-mail should be sent for a transition to green
   */
  protected boolean sendTransitionToGreen;


  /**
   * This tells us whether or not an e-mail should be sent for a transition to no report
   */
  protected boolean sendTransitionToNoReport;


  /**
   * This tells us whether or not an e-mail should be sent for a red alert
   */
  protected boolean sendRed;


  /**
   * This tells us whether or not an e-mail should be sent for a yellow alert
   */
  protected boolean sendYellow;


  /**
   * This tells us whether or not an e-mail should be sent for a green status
   */
  protected boolean sendGreen;


  /**
   * This tells us whether or not an e-mail should be sent for a no report status
   */
  protected boolean sendNoReport;


  /**
   * The state of this message
   */
  protected int state;


  /**
   * The minimum delay (in seconds) between sending e-mails with this topic (default value is one day (86400 seconds))
   */
  protected long sendFrequency;


  /**
   * The e-mail message that will be sent
   */
  protected String message;


  /**
   * Get the username
   *
   * @return The user name
   */
  public String getUsername( )
  {
    return username;
  }


  /**
   * Set the username
   *
   * @param username The new user name value
   */
  public void setUsername( String username )
  {
    this.username = username;
  }


  /**
   * Get the email
   *
   * @return The user's e-mail address
   */
  public String getEmail( )
  {
    return email;
  }


  /**
   * Set the email
   *
   * @param email The new e-mail address value
   */
  public void setEmail( String email )
  {
    this.email = email;
  }


  /**
   * Get the domain
   *
   * @return The domain for this user
   */
  public String getDomain( )
  {
    return domain;
  }


  /**
   * Set the domain
   *
   * @param domain The new domain value
   */
  public void setDomain( String domain )
  {
    this.domain = domain;
  }


  /**
   * Get the application
   *
   * @return The application name
   */
  public String getApplication( )
  {
    return application;
  }


  /**
   * Set the application
   *
   * @param application The new application value
   */
  public void setApplication( String application )
  {
    this.application = application;
  }


  /**
   * Get the topic
   *
   * @return The topic name
   */
  public String getTopic( )
  {
    return topic;
  }


  /**
   * Set the topic
   *
   * @param topic The new topic value
   */
  public void setTopic( String topic )
  {
    this.topic = topic;
  }


  /**
   * Get the yellow threshold
   *
   * @return The yellow threshold value
   */
  public float getThresholdYellow( )
  {
    return thresholdYellow;
  }


  /**
   * Set the yellow threshold
   *
   * @param thresholdYellow The new yellow threshold value
   */
  public void setThresholdYellow( float thresholdYellow )
  {
    this.thresholdYellow = thresholdYellow;
  }


  /**
   * Get the red threshold
   *
   * @return The red threshold value
   */
  public float getThresholdRed( )
  {
    return thresholdRed;
  }


  /**
   * Set the red threshold
   *
   * @param thresholdRed The new red threshold value
   */
  public void setThresholdRed( float thresholdRed )
  {
    this.thresholdRed = thresholdRed;
  }

  /**
   * Get the last state
   *
   * @return The last state
   */
  public int getLastState()
  {
    return lastState;
  }


  /**
   * Set the last state
   *
   * @param lastState The last state
   */
  public void setLastState( int lastState )
  {
    this.lastState = lastState;
  }


  /**
   * Get the transition to red value
   *
   * @return The transition to red value
   */
  public boolean getSendTransitionToRed()
  {
    return sendTransitionToRed;
  }


  /**
   * Set transition to red
   *
   * @param sendTransitionToRed
   */
  public void setSendTransitionToRed( boolean sendTransitionToRed )
  {
    this.sendTransitionToRed = sendTransitionToRed;
  }


  /**
   * Get the transition to yellow value
   *
   * @return The transition to yellow value
   */
  public boolean getSendTransitionToYellow()
  {
    return sendTransitionToYellow;
  }


  /**
   * Set transition to yellow
   *
   * @param sendTransitionToYellow
   */
  public void setSendTransitionToYellow( boolean sendTransitionToYellow )
  {
    this.sendTransitionToYellow = sendTransitionToYellow;
  }


  /**
   * Get the transition to green value
   *
   * @return The transition to green value
   */
  public boolean getSendTransitionToGreen()
  {
    return sendTransitionToGreen;
  }


  /**
   * Set transition to green
   *
   * @param sendTransitionToGreen
   */
  public void setSendTransitionToGreen( boolean sendTransitionToGreen )
  {
    this.sendTransitionToGreen = sendTransitionToGreen;
  }


  /**
   * Get the transition to no report value
   *
   * @return The transition to no report value
   */
  public boolean getSendTransitionToNoReport()
  {
    return sendTransitionToNoReport;
  }


  /**
   * Set transition to no report
   *
   * @param sendTransitionToNoReport
   */
  public void setSendTransitionToNoReport( boolean sendTransitionToNoReport )
  {
    this.sendTransitionToNoReport = sendTransitionToNoReport;
  }


  /**
   * Get send red alert
   *
   * @return True if an alert should be sent in a red state, otherwise false
   */
  public boolean getSendRed( )
  {
    return sendRed;
  }


  /**
   * Set send red alert
   *
   * @param sendRed The new send red status value
   */
  public void setSendRed( boolean sendRed )
  {
    this.sendRed = sendRed;
  }


  /**
   * Get send yellow alert
   *
   * @return True if an alert should be sent in a yellow state, otherwise false
   */
  public boolean getSendYellow( )
  {
    return sendYellow;
  }


  /**
   * Set send yellow alert
   *
   * @param sendYellow The new send yellow status value
   */
  public void setSendYellow( boolean sendYellow )
  {
    this.sendYellow = sendYellow;
  }


  /**
   * Get send green status
   *
   * @return True if an alert should be sent in a green state, otherwise false
   */
  public boolean getSendGreen( )
  {
    return sendGreen;
  }


  /**
   * Set send green status
   *
   * @param sendGreen The new send green status value
   */
  public void setSendGreen( boolean sendGreen )
  {
    this.sendGreen = sendGreen;
  }


  /**
   * Get the send no report status
   *
   * @return True if an alert should be sent in a no report state, otherwise false
   */
  public boolean getSendNoReport( )
  {
    return sendNoReport;
  }


  /**
   * Set send no report status
   *
   * @param sendNoReport The new send no report value
   */
  public void setSendNoReport( boolean sendNoReport )
  {
    this.sendNoReport = sendNoReport;
  }


  /**
   * Get the state
   *
   * @return The state
   */
  public int getState( )
  {
    return state;
  }


  /**
   * Reset the user config state to the NO REPORT state
   */
  public void resetState()
  {
    state = Monitor.NO_REPORT;
  }


  /**
   * Reset the message to the empty string
   */
  public void resetMessage()
  {
    message = "";
  }

  /**
   * Set the state (a less critical state will not overwrite a more critical state)
   *
   * @param state The new state (if it is more critical)
   * @return The new state
   */
  public int setState( int state )
  {
    /* If we already have a state that is not a NO_REPORT, don't change it! */
    if( this.state != Monitor.NO_REPORT && state == Monitor.NO_REPORT )
    {
      return this.state;
    }

    if( this.state < state )
      this.state = state;

    return state;
  }


  /**
   * Get the minimum time between e-mail messages of this topic
   *
   * @return The minimum time between e-mail messages for this domain-application-topic
   */
  public long getSendFrequency( )
  {
    return sendFrequency;
  }


  /**
   * Set the minimum time between e-mail messages of this topic
   *
   * @param sendFrequency The minimum time between e-mail messages for this domain-application-topic
   */
  public void setSendFrequency( long sendFrequency )
  {
    this.sendFrequency = sendFrequency;
  }


  /**
   * Get the message string
   *
   * @return The message created with one or more monitors (Used for the e-mail message)
   */
  public String getMessage( )
  {
    return message;
  }


  /**
   * Append a string to the end of a message
   *
   * @param msgBit The string to append to the end of the message
   */
  private void appendMessage( String msgBit )
  {
    if( message == null )
      message = "";

    message += msgBit + "\n";
  }


  /**
   * Convert the information in this object to a string
   *
   * @return The information in this object as a String
   */
  public String toString()
  {
    int    state       = getState();
    String stateString = Monitor.STATE_TEXT[ state ];
    return "username     : " + getUsername() +
           "\nemail        : " + getEmail() +
           "\ntopic        : " + getTopic() +
           "\napp          : " + getApplication() +
           "\ndomain       : " + getDomain() +
           "\nstate        : " + stateString + " (" + getState() + ")" +
           "\nsend x2red   : " + getSendTransitionToRed() +
           "\nsend x2yellow: " + getSendTransitionToYellow() +
           "\nsend x2green : " + getSendTransitionToGreen() +
           "\nsend x2norep : " + getSendTransitionToNoReport() +
           "\nsend red     : " + getSendRed() +
           "\nsend yel     : " + getSendYellow() +
           "\nsend gre     : " + getSendGreen() +
           "\nsend nrp     : " + getSendNoReport() +
           "\nred          : " + getThresholdRed() +
           "\nyellow       : " + getThresholdYellow() + "\n";
  }


  /**
   * Determine if this object matches a monitor object
   *
   * @param monitor The monitor to determine if it matches
   * @return True if this object matches a monitor object, otherwise false
   */
  public boolean matches( Monitor monitor )
  {
    if( domain.equals(monitor.getDomain()) && application.equals(monitor.getApplication()) && topic.equals(monitor.getTopic()) )
      return true;
    else
      return false;
  }


  /**
   * Add the monitor to this user configuration
   */
  public void addMonitor( Monitor monitor )
  {
    int state = monitor.getState( this );
    setState( state );

    if( state == Monitor.NO_REPORT && (sendNoReport || sendTransitionToNoReport) )
    {
      appendMessage( monitor.getMessageHeader( this ) + monitor.getMessage( this ) + "\n- - - - - - - - - - - - - - - - - - - - - - \n\n" );
    }
    else if( state == Monitor.GREEN && (sendGreen || sendTransitionToGreen) )
    {
      appendMessage( monitor.getMessageHeader( this ) + monitor.getMessage( this ) + "\n- - - - - - - - - - - - - - - - - - - - - - \n\n" );
    }
    else if( state == Monitor.YELLOW && (sendYellow || sendTransitionToYellow) )
    {
      appendMessage( monitor.getMessageHeader( this ) + monitor.getMessage( this ) + "\n- - - - - - - - - - - - - - - - - - - - - - \n\n" );
    }
    else if( state == Monitor.RED && (sendRed || sendTransitionToRed) )
    {
      appendMessage( monitor.getMessageHeader( this ) + monitor.getMessage( this ) + "\n- - - - - - - - - - - - - - - - - - - - - - \n\n" );
    }
  }


  /**
   * Decide if we should send a message or not
   *
   * @return The decision
   */
  private boolean shouldSendMessage( )
  {
    int lastState            = getLastState();
    int state                = getState();
    boolean sendXRed         = getSendTransitionToRed();
    boolean sendXYellow      = getSendTransitionToYellow();
    boolean sendXGreen       = getSendTransitionToGreen();
    boolean sendXNoReport    = getSendTransitionToNoReport();
    boolean sendRed          = getSendRed();
    boolean sendYellow       = getSendYellow();
    boolean sendGreen        = getSendGreen();
    boolean sendNoReport     = getSendNoReport();
    boolean readyToSendAgain = false;

    /* get the last time a message was sent with this topic */
    try
    {
      MonitorDatabase mdb  = MonitorDatabase.makeMonitorDatabase();
      CalendarWrapper last = mdb.getLastMessageTime( this );
      CalendarWrapper now  = CalendarWrapper.now();

      if( last == null )
      {
        readyToSendAgain = true;
      }
      else if( now.getTime() - last.getTime() < getSendFrequency() )
      {
        readyToSendAgain = true;
      }
    }
    catch( Throwable t )
    {
      Log.error("Exception was thrown while trying to get the last message time; assuming it is not time yet.", t);
      readyToSendAgain = false;
    }

    if( state == Monitor.RED )
    {
      if( lastState != Monitor.RED && sendXRed ) return true;
      if( readyToSendAgain && sendRed ) return true;
    }
    else if( state == Monitor.YELLOW )
    {
      if( lastState != Monitor.YELLOW && sendXYellow ) return true;
      if( readyToSendAgain && sendYellow ) return true;
    }
    else if( state == Monitor.GREEN )
    {
      if( lastState != Monitor.GREEN && sendXGreen ) return true;
      if( readyToSendAgain && sendGreen ) return true;
    }
    else if( state == Monitor.NO_REPORT )
    {
      if( lastState != Monitor.NO_REPORT && sendXNoReport ) return true;
      if( readyToSendAgain && sendNoReport ) return true;
    }

    return false;
  }


  /**
   * Send a message if a message exists
   */
  public void sendMessage( )
  {
    /* determine if a message should be sent */
    if( ! shouldSendMessage() )
      return;

    /* make sure we have a message to send */
    if( message == null  || message.length() == 0 )
      return;

    /* try to send an e-mail */
    try
    {
      MonitorDatabase mdb        = MonitorDatabase.makeMonitorDatabase();
      String          from       = "zudnik@4dwx.org";
      String          replyTo    = mdb.getSubscriberList(getDomain(), getApplication(), getTopic());
      String          to         = getEmail();
      String          subject    = getDomain() + " - " + getApplication() + " - " + getTopic() + " (" + Monitor.STATE_TEXT[ getState() ] + ")";
      String          message    = getMessage();

      /* send the message */
      SendMail.sendMail( from, to, null, null, subject, message );

      /* save a record of sending this message */
      mdb.saveEmail( getEmail(), getDomain(), getApplication(), getTopic(), getMessage() );
    }
    catch( Throwable t )
    {
      Log.error( "Other execption while sending message", t );
    }
  }
}


