// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgHandlerProxyTest
//
//  $Id: MsgHandlerProxyTest.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.test.server;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.file.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.server.*;
import edu.ucar.rap.msg.*;

import edu.ucar.rap.util.time.CalendarWrapper;
import junit.framework.TestCase;

public class MsgHandlerProxyTest extends TestCase
{


  public MsgHandlerProxyTest( String name )
  {
    super( name );
  }

  public void setUp()
  {

  }

  public void testLocalGetData()
  {

    Msg m = new Msg( "TestLocalGetData", FIDOMsgConst.COMMAND_GET_DATA );
    CalendarWrapper minTime = CalendarWrapper.valueOf( "2001-07-24 15:00:00" );
    CalendarWrapper maxTime = CalendarWrapper.valueOf( "2001-07-24 15:30:00" );
    Constraints constraints = new Constraints();
    MinMaxConstraint mm = new MinMaxConstraint( IFileDataConst.FILE_TIMESTAMP, minTime, maxTime );
    constraints.addConstraint( mm );
    ValueConstraint dirConstraint = new ValueConstraint( IFileDataConst.FILE_DIRECTORY, "/WSMR/ext_obs/goesir" );
    constraints.addConstraint( dirConstraint );
    ValueConstraint typeConstraint = new ValueConstraint( IFileDataConst.FILE_TYPE, "IR" );
    constraints.addConstraint( typeConstraint );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE );
    m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

    IMsgHandler mh = new MsgHandlerProxy( m );
    Msg response = mh.handleMsg( m );

    assertTrue( response != null );
    assertTrue( FIDOMsgConst.VALUE_DATA_CLASS_DATASET.equals( response.get( FIDOMsgConst.KEY_DATA_CLASS ) ) );

    DataSet ds = (DataSet)response.get( FIDOMsgConst.KEY_DATA );

    assertTrue( ds != null );
    System.out.println( ds );
  }

  public void testRemoteGetData()
  {
    Msg m = new Msg( "TestLocalGetData", FIDOMsgConst.COMMAND_GET_DATA );
    CalendarWrapper minTime = CalendarWrapper.valueOf( "2001-07-24 15:00:00" );
    CalendarWrapper maxTime = CalendarWrapper.valueOf( "2001-07-24 15:30:00" );
    Constraints constraints = new Constraints();
    MinMaxConstraint mm = new MinMaxConstraint( IFileDataConst.FILE_TIMESTAMP, minTime, maxTime );
    constraints.addConstraint( mm );
    ValueConstraint dirConstraint = new ValueConstraint( IFileDataConst.FILE_DIRECTORY, "/WSMR/ext_obs/goesir" );
    constraints.addConstraint( dirConstraint );
    ValueConstraint typeConstraint = new ValueConstraint( IFileDataConst.FILE_TYPE, "IR" );
    constraints.addConstraint( typeConstraint );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE );
    m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

    IMsgHandler mh = new MsgHandlerProxy( m );
    Msg response = mh.handleMsg( m );
    assertTrue( response != null );
    assertTrue( FIDOMsgConst.VALUE_DATA_CLASS_DATASET.equals( response.get( FIDOMsgConst.KEY_DATA_CLASS ) ) );

    DataSet ds = (DataSet)response.get( FIDOMsgConst.KEY_DATA );

    assertTrue( ds != null );
    System.out.println( ds );
  }

//  public boolean sendMsg( Msg m )
//  {
//    assertTrue( m != null );
//    System.out.println( "Message Received: " + m );
//    return true;
//  }

}


