// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  GetAvailableDataCommandHandlerTest
//
//  $Id: GetAvailableDataCommandTest.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.test.server.command;

import junit.framework.TestCase;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.fido.server.command.GetAvailableDataCommand;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.msg.*;


public class GetAvailableDataCommandTest extends TestCase
{

  public GetAvailableDataCommandTest( String name )
  {
    super( name );
  }

  public void testSurface()
  {
    Constraints constraints = new Constraints();
    Double minLat = new Double( 25.0 );
    Double maxLat = new Double( 45.0 );
    Double maxLon = new Double( -110.0 );
    Double minLon = new Double( -114.0 );
    MinMaxConstraint mmLat = new MinMaxConstraint( IDBDataConst.DB_LATITUDE, minLat, maxLat );
    MinMaxConstraint mmLon = new MinMaxConstraint( IDBDataConst.DB_LONGITUDE, minLon, maxLon );
    constraints.addConstraint( mmLat );
    constraints.addConstraint( mmLon );

    //
    //  second, create the request and response messages.
    //
    Msg request = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_AVAILABLE_DATA );
    request.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
    request.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
    request.put( FIDOMsgConst.KEY_SITE_TYPE, "mesowest" );
    Msg response = request.createResponse();

    //
    //  Third, create the command and call handleCommand().
    //
    GetAvailableDataCommand command = new GetAvailableDataCommand();
    command.handleCommand( request, response );

    CalendarWrapper [] dateRange = (CalendarWrapper [])response.get( FIDOMsgConst.KEY_DATERANGE );
    assertTrue( dateRange != null );
    assertTrue( dateRange.length == 2 );

    System.out.println( "Surface data is available from " + dateRange[ 0 ] + " to " + dateRange[ 1 ] );
  }

  public void testRangeSurface()
  {
    Constraints constraints = new Constraints();
    Double minLat = new Double( 25.0 );
    Double maxLat = new Double( 45.0 );
    Double maxLon = new Double( -110.0 );
    Double minLon = new Double( -114.0 );
    MinMaxConstraint mmLat = new MinMaxConstraint( IDBDataConst.DB_LATITUDE, minLat, maxLat );
    MinMaxConstraint mmLon = new MinMaxConstraint( IDBDataConst.DB_LONGITUDE, minLon, maxLon );
    constraints.addConstraint( mmLat );
    constraints.addConstraint( mmLon );

    //
    //  second, create the request and response messages.
    //
    Msg request = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_AVAILABLE_DATA );
    request.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE );
    request.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
    request.put( FIDOMsgConst.KEY_SITE_TYPE, "sams" );
    Msg response = request.createResponse();

    //
    //  Third, create the command and call handleCommand().
    //
    GetAvailableDataCommand command = new GetAvailableDataCommand();
    command.handleCommand( request, response );

    CalendarWrapper [] dateRange = (CalendarWrapper [])response.get( FIDOMsgConst.KEY_DATERANGE );
    assertTrue( dateRange != null );
    assertTrue( dateRange.length == 2 );

    System.out.println( "Range surface data is available from " + dateRange[ 0 ] + " to " + dateRange[ 1 ] );
  }
}


