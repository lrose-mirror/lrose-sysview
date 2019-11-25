// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  UnitConversionDecorator
//
//  $Id: UnitConversionDecorator.java,v 1.17 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;

import edu.ucar.rap.msg.*;
import java.io.*;
import java.util.*;
import edu.ucar.rap.util.unit.StaticUnitConverter;

/**
 *  This decorator performs unit conversion on variables in a data set.
 */
public class UnitConversionDecorator extends DataSetDecorator
{
  /** StaticUnitConverter unit names to database short unit names map. */
  private static final HashMap dbUnits = new HashMap();
  static
  {
    //Maintainance issues to be solved in 1.2
    dbUnits.put( StaticUnitConverter.SECOND, IDataConst.ATTRIBUTE_UNITS_SECOND );
    dbUnits.put( StaticUnitConverter.MINUTE, IDataConst.ATTRIBUTE_UNITS_MINUTE );
    dbUnits.put( StaticUnitConverter.HOUR, IDataConst.ATTRIBUTE_UNITS_HOUR );
    dbUnits.put( StaticUnitConverter.MILLIMETERS, IDataConst.ATTRIBUTE_UNITS_MILLIMETERS );
    dbUnits.put( StaticUnitConverter.CENTIMETERS, IDataConst.ATTRIBUTE_UNITS_CENTIMETERS );
    dbUnits.put( StaticUnitConverter.METERS, IDataConst.ATTRIBUTE_UNITS_METERS );
    dbUnits.put( StaticUnitConverter.KILOMETERS, IDataConst.ATTRIBUTE_UNITS_KILOMETERS );
    dbUnits.put( StaticUnitConverter.FEET, IDataConst.ATTRIBUTE_UNITS_FEET );
    dbUnits.put( StaticUnitConverter.MILES, IDataConst.ATTRIBUTE_UNITS_MILES );
    dbUnits.put( StaticUnitConverter.GRAMS, IDataConst.ATTRIBUTE_UNITS_GRAMS );
    dbUnits.put( StaticUnitConverter.KILOGRAMS, IDataConst.ATTRIBUTE_UNITS_KILOGRAMS );
    dbUnits.put( StaticUnitConverter.METERS_PER_SECOND, IDataConst.ATTRIBUTE_UNITS_METERS_PER_SECOND );
    dbUnits.put( StaticUnitConverter.MILES_PER_HOUR, IDataConst.ATTRIBUTE_UNITS_MILES_PER_HOUR );
    dbUnits.put( StaticUnitConverter.CELSIUS, IDataConst.ATTRIBUTE_UNITS_CELSIUS );
    dbUnits.put( StaticUnitConverter.FAHRENHEIT, IDataConst.ATTRIBUTE_UNITS_FAHRENHEIT );
    dbUnits.put( StaticUnitConverter.KELVIN, IDataConst.ATTRIBUTE_UNITS_KELVIN );
    dbUnits.put( StaticUnitConverter.BARS, IDataConst.ATTRIBUTE_UNITS_BAR );
    dbUnits.put( StaticUnitConverter.MILLIBARS, IDataConst.ATTRIBUTE_UNITS_MILLIBARS );
    dbUnits.put( StaticUnitConverter.PASCALS, IDataConst.ATTRIBUTE_UNITS_PASCALS );
    dbUnits.put( StaticUnitConverter.HECTOPASCALS, IDataConst.ATTRIBUTE_UNITS_HECTOPASCALS );
    dbUnits.put( StaticUnitConverter.MILLIMETERS_MERCURY, IDataConst.ATTRIBUTE_UNITS_MILLIMETERS_MERCURY );
    dbUnits.put( StaticUnitConverter.POUNDS_PER_SQUARE_INCH, IDataConst.ATTRIBUTE_UNITS_POUNDS_PER_SQUARE_INCH );
  }

  /** The collection of unit converters to run on the data set.
   *  Must be a List, No more Vectors.
   */
  Object unitConverters;

  /**
   *  Construct a new UnitConversionDecorator instance.
   *
   *  @param ids the data set.
   *  @param params the decorator parameters.
   *
   */
  public UnitConversionDecorator( IDataSet ids, HashMap params )
  {
    super( ids, params );

    //  Get the set of unit converters to run from the parameters.
    Object unitConverters = params.get( PARAM_UNIT_CONVERTERS );
    this.unitConverters = unitConverters;
  }

  /**
   *  Decorate the data set.
   */
  public void decorate( Msg response )
  {
    try
    {
      doUnitConversion( response );
    }
    catch( Throwable t)
    {
      response.error( "UnitConversionDecorator ", t );
    }
  }

  /**
   *  Perform all of the unit conversions.
   */
  public void doUnitConversion( Msg response )
  {
    if( unitConverters != null )
    {
      Iterator iter = ((List)unitConverters).iterator();
      while( iter.hasNext() )
      {
        StaticUnitConverter converter = (StaticUnitConverter)iter.next();
        doUnitConversion( converter, response  );
      }
    }
  }

  /**
   *   Run a single unit converter on all applicable variables.
   */
  public void doUnitConversion( StaticUnitConverter converter, Msg response  )
  {
    try
    {
      String unitFrom = converter.getFromUnits();
      String unitTo = converter.getToUnits();
      String newUnitFrom = (String)dbUnits.get( unitFrom );
      String newUnitTo = (String)dbUnits.get( unitTo );
      if( newUnitFrom != null )
      {
        unitFrom = newUnitFrom;
      }
      if( newUnitTo != null )
      {
        unitTo = newUnitTo;
      }
      List varsFrom = getVariables( unitFrom );
      Iterator iter = varsFrom.iterator();
      while( iter.hasNext() )
      {
        Variable v = (Variable) iter.next();
        Object data = v.getData();
        Object newData = converter.convert( data );
        if( newData != null && newData instanceof Serializable )
        {
          v.setData( (Serializable)newData );
          v.setUnits( unitTo );
        }
      }
    }
    catch( Throwable t )
    {
      response.error("Unit coverter problem "+converter.toString(), t);
    }
  }

}


