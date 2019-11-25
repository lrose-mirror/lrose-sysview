// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.constraint.*;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: FIDOMonitor.java,v 1.14 2012/09/25 16:51:57 gaydos Exp $
 */
public class FIDOMonitor extends Monitor implements IFIDOStateChangedObserver, IFIDOMsgHandler
{
  protected static final String VALUE_CLASS_NAME = "java.lang.Boolean";

  private Object  msgId;
  private boolean fidoStateChanged = false;
  private boolean fidoResponseReceived = false;
  private boolean fidoRemoveDataObserverResponseReceived = false;
  private boolean fidoLoginResponseReceived = false;

  /**
   * Default constructor
   */
  public FIDOMonitor()
  {
  }


  /**
   * For IFIDOStateChangedObserver interface
   */
  public void fidoStateChanged( int newState )
  {
    fidoStateChanged = true;

    if( newState == FIDOProxy.FIDO_STATE_AVAILABLE )
    {
      FIDORequest request = FIDORequestFactory.createLoginRequest( "Zudnik" );
      request.sendRequest( this );
    }
  }


  /**
   * For IFIDOMsgHandler interface
   */
  public boolean handleMsg( Msg m )
  {
    FIDOResponse response = new FIDOResponse( m );

    if( response.get( Msg.KEY_COMMAND ).equals( FIDOMsgConst.COMMAND_NEW_DATA_NOTIFICATION ) )
    {
      fidoResponseReceived = true;
    }

    else if( response.get( Msg.KEY_COMMAND ).equals( FIDOMsgConst.COMMAND_REMOVE_DATA_OBSERVER ) )
    {
      fidoRemoveDataObserverResponseReceived = true;
    }

    else if( response.get( Msg.KEY_COMMAND ).equals( FIDOMsgConst.COMMAND_LOGIN ) )
    {
    }

    else
    {
      Log.warning( "Unrecognized FIDO message received: " + response.get( Msg.KEY_COMMAND ), null );
      return false;
    }

    return true;
  }


  /**
   * Check FIDO
   */
  public void check()
  {
    FIDOProxy fidoProxy = null;

    /* set the time this is being checked */
    setTimeNow();

    try
    {
      int       fidoState = 0;

      /* Get the FIDO proxy */
      fidoProxy = FIDOProxy.getFIDO();

      fidoProxy.startClient( FIDOProxy.DEFAULT_PORT, getTarget() );
      fidoProxy.addFIDOStateChangedObserver( this );

      /* wait until the FIDO state changes, or up to 10 seconds */
      int c = 0;
      while( c++ < 20 && ! fidoStateChanged )
      {
        Thread.sleep( 500 );
      }
      fidoState = fidoProxy.getFIDOState();
      if( fidoState == FIDOProxy.FIDO_STATE_UNAVAILABLE )
      {
        setValue( new Boolean( false ) );
        fidoProxy.removeFIDOStateChangedObserver( this );
        return;
      }

      FIDORequest request = createRegisterDataObserverRequest( );
      request.sendRequest( this );
      /* wait until FIDO sends a response, or up to 10 seconds */
      c = 0;
      while( c++ < 20 && ! fidoResponseReceived )
      {
        Thread.sleep( 500 );
      }

      /* Set the value */
      setValue( new Boolean( fidoResponseReceived ) );
    }
    catch( Throwable t )
    {
      Log.warning( "Could not check FIDO state", t );
      setValue( new Boolean( false ) );
    }
    finally
    {
      fidoProxy.removeFIDOStateChangedObserver( this );
      if( msgId != null )
      {
        FIDORequest removeRequest = createRemoveDataObserverRequest( msgId );
        removeRequest.sendRequest( this );
      }
      fidoProxy.stopClient();
    }
  }


  /**
   *  Create a message to register a data observer.
   */
  public FIDORequest createRegisterDataObserverRequest( )
  {
    FIDORequest request = FIDORequestFactory.createRegisterDataObserverRequest( DataType.RANGESURFACE );
    request.addConstraint( new AgeConstraint( IDataConst.VAR_TIMESTAMP, "hours", 24 ) );
    request.setSiteCode( "dpg_s1" );
    msgId = request.get( MsgKey.ID );
    return request;
  }

  /**
   *  Create a message to remove the data observer.
   */
  public FIDORequest createRemoveDataObserverRequest( Object id )
  {
    FIDORequest request = FIDORequestFactory.createRemoveDataObserverRequest( id );
    return request;
  }


  /**
   * Get the state of the item based on the user configuration
   */
  public int getState( UserConfig userConfig )
  {
    if( value == null )
    {
      return NO_REPORT;
    }
    else if( ((Boolean) value).booleanValue() )
    {
      return GREEN;
    }
    else
    {
      return RED;
    }
  }


  /**
   * The value of the item as a string
   */
  public String valueToString()
  {
    if( value == null )
    {
      return "Could not check FIDO state";
    }

    return value.toString();
  }


  /**
   * The expected value of the item as a string
   */
  public String expectedValueToString()
  {
    if( expectedValue == null )
    {
      return "true";
    }

    return expectedValue.toString();
  }


  /**
   * Get the type of 'value' this monitor stores
   *
   * @return THe type of 'value' this monitor stores
   */
  public String getValueType()
  {
    return this.VALUE_CLASS_NAME;
  }


  /**
   * Get the text message based on the state of the item
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    if( state == RED )
    {
      return "FIDO is NOT available on " + getTarget() + " from " + getHost() + ".";
    }
    else if( state == YELLOW )
    {
      return "FIDO is sort of available on " + getTarget() + " from " + getHost() + ".  What does that mean?!";
    }
    else if( state == GREEN )
    {
      return "FIDO is available on " + getTarget() + " from " + getHost() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the FIDO server on " + getTarget() + " from " + getHost() + ".";
    }
    else
    {
      Log.warning( "Unrecognized state returned from FIDOMonitor.getState: " + state, null );
      return "Unable to check the FIDO server on " + getTarget() + " from " + getHost() + ".";
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    return "Red means that FIDO is not running.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    return "This will not report a yellow value.";
  }


  /**
   * Test the FIDO monitor
   */
  public static void main( String[] args )
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.monitor.FIDOMonitor [firewall] [gateway] [host] [fido_host]" );
      System.exit(0);
    }

    Monitor m = new FIDOMonitor();
    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );

    m.sendOut();

    System.out.println( "FIDOMonitor message: " + m.getMessage( null ) );
  }
}


