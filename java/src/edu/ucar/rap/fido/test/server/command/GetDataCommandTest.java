// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.server.command;

import java.util.*;
import junit.framework.TestCase;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.fido.server.command.GetDataCommand;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.msg.*;

public class GetDataCommandTest extends TestCase
{

  public GetDataCommandTest( String name )
  {
    super( name );
  }

  public void testLightning()
  {
    //  Test lightning data.
    //
    //  First, create all of the constraints and decorators.
    //
    Constraints constraints = new Constraints();
    CalendarWrapper maxTime = CalendarWrapper.now();
    CalendarWrapper minTime = new CalendarWrapper( maxTime );
    minTime.add( Calendar.HOUR , -1 );
    MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
    constraints.addConstraint( mm );
    ValueConstraint amp = new ValueConstraint( IDBDataConst.DB_AMPLITUDE, new Integer( -14 ) );
    constraints.addConstraint( amp );
    OrderByConstraint order = new OrderByConstraint( IDBDataConst.DB_TIMESTAMP );
    constraints.addConstraint( order );
    // Add a fake decorator just to see if decorators work...
    Hashtable decorators = new Hashtable();
    Vector unitConversions = new Vector();
    unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT );
    decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );

    //
    //  second, create the request and response messages.
    //
    Msg request = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );
    request.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
    request.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
    request.put( FIDOMsgConst.KEY_DECORATOR, decorators );
    Msg response = request.createResponse();

    //
    //  Third, create the command handler and call handleCommand().
    //
    GetDataCommand command = new GetDataCommand();
    command.handleCommand( request, response );

    //
    //  Last, Get the data and check to see if it looks correct.
    //
    DataSet ds = (DataSet) response.get( FIDOMsgConst.KEY_DATA );
    Iterator li = ds.getDataIterator();
    while( li.hasNext() )
    {
      LightningSample data = (LightningSample)li.next();
      assertTrue( data.getTime() <= maxTime.getTime() );
      assertTrue( data.getTime() >= minTime.getTime() );
    }

  }

  public void testSurface()
  {
    //  Test surface data.
    //
    //  First, create all of the constraints and decorators.
    //
    Constraints constraints = new Constraints();
    CalendarWrapper maxTime = CalendarWrapper.now();
    CalendarWrapper minTime = new CalendarWrapper( maxTime );
    minTime.add( Calendar.HOUR , -12 );
    MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
    constraints.addConstraint( mm );
    ValueConstraint sc = new ValueConstraint( IDBDataConst.DB_SITE_CODE, "ZNP" );
    constraints.addConstraint( sc );
    OrderByConstraint order = new OrderByConstraint( IDBDataConst.DB_TIMESTAMP );
    constraints.addConstraint( order );
    Hashtable decorators = new Hashtable();
    Vector unitConversions = new Vector();
    unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_KM_TO_MILE );
    decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );

    //
    //  second, create the request and response messages.
    //
    Msg request = new Msg( "1", FIDOMsgConst.COMMAND_GET_DATA );
    request.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
    request.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
    request.put( FIDOMsgConst.KEY_DECORATOR, decorators );
    Msg response = request.createResponse();

    //
    //  Third, create the command handler and call handleCommand().
    //
    GetDataCommand command = new GetDataCommand();
    command.handleCommand( request, response );

    //
    //  Last, Get the data and check to see if it looks correct.
    //
    DataSet ds = (DataSet) response.get( FIDOMsgConst.KEY_DATA );
    Iterator li = ds.getDataIterator();
    while( li.hasNext() )
    {
      SurfaceSample data = (SurfaceSample)li.next();
      assertTrue( data.getDt() <= maxTime.getTime() );
      assertTrue( data.getDt() >= minTime.getTime() );
    }
  }

}


