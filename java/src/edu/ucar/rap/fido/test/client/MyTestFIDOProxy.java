// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.client;

import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.time.CalendarWrapper;

import java.util.*;

public class MyTestFIDOProxy
{
  private static IFIDOMsgHandler handler = new TestMsgHandler();

  public MyTestFIDOProxy()
  {
  }


  public static void main( String [] args )
  {
    EnvironmentVariables.init( args );
    Log.getInstance().setLogToDB( false );
    Log.getInstance().setLogToFile( true );
    Log.getInstance().setLogToScreen( true );
    Log.getInstance().setLogLevel( Severity.DEBUG );
    Log.getInstance().setFilePath( EnvironmentVariables.get("LOG_DIR", "." ) );

    FIDOProxy fp = FIDOProxy.getFIDO();

    fp.startClient( 4556, "localhost" );
    //fp.registerMsgHandler( new TestMsgHandler() );

    //testLightning();
//    testSurface();
    testNotification();

    //testQuitNotification();

    //fp.stopClient();
  }

  private static void testQuitNotification()
  {
    try
    {
      Thread.sleep( 10000 );
    }
    catch( Throwable ignore ){}

    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_QUIT );

    FIDOProxy fp = FIDOProxy.getFIDO();
    fp.sendMsg( m, null );
  }

  private static void testLightning()
  {
    try
    {
      FIDOProxy fp = FIDOProxy.getFIDO();
      Constraints constraints = new Constraints();

//      CalendarWrapper minTime = CalendarWrapper.valueOf( "2001-05-29 00:00:00" );
//      CalendarWrapper maxTime = CalendarWrapper.valueOf( "2001-07-01 00:00:00" );
//      MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
//      constraints.addConstraint( mm );
        long mt = CalendarWrapper.now().getTime() - 3600L;
        CalendarWrapper minTime = new CalendarWrapper( mt );
        //CalendarWrapper maxTime = CalendarWrapper.valueOf( "2001-07-01 00:00:00" );
        MinConstraint mm = new MinConstraint( IDBDataConst.DB_TIMESTAMP, minTime );
        constraints.addConstraint( mm );

      ValueConstraint amp = new ValueConstraint(IDBDataConst.DB_AMPLITUDE, new Integer(-14));
      constraints.addConstraint( amp );

      OrderByConstraint order = new OrderByConstraint( IDBDataConst.DB_TIMESTAMP );
      constraints.addConstraint( order );

      Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      // Add a fake decorator just to see if decorators work...
      Hashtable decorators = new Hashtable();
      Vector unitConversions = new Vector();
      unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT );
//      unitConversions.addElement( VALUE_DECORATOR_UNIT_CONVERSION_METERS_PER_SECOND_TO_MILES_PER_HOUR );
      decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );
      m.put( FIDOMsgConst.KEY_DECORATOR, decorators );

      fp.sendMsg( m, handler );
    }
    catch( Throwable t )
    {
      Log.error( "Test FIDO Proxy LIGHTNING", t );
    }
  }

  private static void testNotification()
  {
    try
    {
      FIDOProxy fp = FIDOProxy.getFIDO();

      Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER );
      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
      fp.sendMsg( m, handler );

//      Msg m = new Msg( IdGenerator.getId(), FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER );
//      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
//      fp.sendMsg( m );
    }
    catch( Throwable t )
    {
      Log.error( "Test FIDO Proxy Notification", t );
    }
  }

  private static void testSurface()
  {
    try
    {
      FIDOProxy fp = FIDOProxy.getFIDO();

      Constraints constraints = new Constraints();

      CalendarWrapper minTime = CalendarWrapper.valueOf( "2001-05-29 00:00:00" );
      CalendarWrapper maxTime = CalendarWrapper.valueOf( "2001-07-01 00:00:00" );
      MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
      constraints.addConstraint( mm );

      ValueConstraint sc = new ValueConstraint(IDBDataConst.DB_SITE_CODE, "ZNP");
      constraints.addConstraint( sc );

      OrderByConstraint order = new OrderByConstraint( IDBDataConst.DB_TIMESTAMP );
      constraints.addConstraint( order );

      Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      // Add a KM to mile decorator just to see if decorators work...
      Hashtable decorators = new Hashtable();
      Vector unitConversions = new Vector();
      unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_KM_TO_MILE );
      decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );
      m.put( FIDOMsgConst.KEY_DECORATOR, decorators );

      fp.sendMsg( m, handler );

      try
      {
        Thread.sleep( 10000 );
      }
      catch( Throwable ignore ){}
    }
    catch( Throwable t )
    {
      Log.error( "Test FIDO Proxy SURFACE", t );
    }
  }

}


