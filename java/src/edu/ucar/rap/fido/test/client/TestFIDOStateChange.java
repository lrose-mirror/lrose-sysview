// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.client;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;

import edu.ucar.rap.xml.EnvironmentVariables;

public class TestFIDOStateChange implements IFIDOMsgHandler, IFIDOStateChangedObserver
{

  public boolean handleMsg( Msg response )
  {

    return true;
  }

  public void fidoStateChanged( int newState )
  {
    Log.debug( "FIDO state has changed: FIDO is "
      + ((newState == FIDOProxy.FIDO_STATE_AVAILABLE) ? "Available" : "Unavailable") );

//    if( newState == FIDOProxy.FIDO_STATE_UNAVAILABLE )
//    {
//      FIDOProxy fp = FIDOProxy.getFIDO();
//      fp.stopClient();
//    }
  }

  protected void testStateChange()
  {
    FIDOProxy fp = FIDOProxy.getFIDO();
    fp.setMessageTimeout( 20 );
    fp.setPingStrategy( FIDOProxy.PING_STRATEGY_ALWAYS );
    //fp.setPingStrategy( FIDOProxy.PING_STRATEGY_MESSAGE );
    fp.startClient( 4556, "localhost" );
    fp.addFIDOStateChangedObserver( this );

    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_PING );
    fp.sendMsg( m, this );
  }


  public static void main( String [] args )
  {
    EnvironmentVariables.init( args );
    Log.getInstance().setLogToDB( false );
    Log.getInstance().setLogToFile( true );
    Log.getInstance().setLogToScreen( true );
    Log.getInstance().setLogLevel( Severity.DEBUG );
    Log.getInstance().setFilePath( EnvironmentVariables.get("LOG_DIR", "." ) );

    TestFIDOStateChange tester = new TestFIDOStateChange();

    tester.testStateChange();
  }
}


