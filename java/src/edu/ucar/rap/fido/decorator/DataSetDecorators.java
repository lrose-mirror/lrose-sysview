// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataSetDecorators
//
//  $Id: DataSetDecorators.java,v 1.20 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.decorator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;


import edu.ucar.rap.fido.data.Fields;
import edu.ucar.rap.util.unit.StaticUnitConverter;

/**
 *
 */
public class DataSetDecorators extends HashMap
{
  /**  The list of unit converters. */
  // MAINTAINANCE ISSUES! 1.2
  private ArrayList unitConverters = new ArrayList();
  private ArrayList qcAlgorithm = new ArrayList();
  private HashMap heightInterpolateParams;
  private HashMap soundingInterpolateParams;
  private HashMap pressureInterpolateParams;
  private HashMap pseudoSoundingParams;
  private HashMap derivedFieldParams;
  private Fields fields;

  /**
   *  Create a new DataSetDecorators instance.
   */
  public DataSetDecorators()
  {
    //  Set up the unit conversion list
    HashMap unitConverterParams       = new HashMap();
    HashMap qcParams                  = new HashMap();
    heightInterpolateParams   = new HashMap();
    soundingInterpolateParams = new HashMap();
    pressureInterpolateParams = new HashMap();
    pseudoSoundingParams      = new HashMap();
    derivedFieldParams         = new HashMap();
    fields = new Fields();

    put( DataSetDecorator.DECORATOR_UNIT_CONVERSION, unitConverterParams );
    put( DataSetDecorator.DECORATOR_QC, qcParams );
    put( DataSetDecorator.DECORATOR_HEIGHT_INTERPOLATE, heightInterpolateParams );
    put( DataSetDecorator.DECORATOR_PRESSURE_INTERPOLATE, pressureInterpolateParams );
    put( DataSetDecorator.DECORATOR_SOUNDING_INTERPOLATE, soundingInterpolateParams );
    put( DataSetDecorator.DECORATOR_PSEUDO_SOUNDING, pseudoSoundingParams );
    put( DataSetDecorator.DECORATOR_DERIVED_FIELDS, derivedFieldParams );
    unitConverterParams.put( DataSetDecorator.PARAM_UNIT_CONVERTERS, unitConverters );
    derivedFieldParams.put( DataSetDecorator.PARAM_DERIVED_FIELDS, fields );
    qcParams.put( DataSetDecorator.PARAM_QC_ALGORITHMS, qcAlgorithm );
  }

  /**
   * Return the decorator hash map.
   */
  public HashMap getDecorators()
  {
    return this;
  }

  /**
   *  Set the height interpolation interval meters.
   */
  public void addHeightInterpolate( int interval )
  {
    heightInterpolateParams.put( DataSetDecorator.PARAM_HEIGHT_INTERPOLATE_INTERVAL, new Integer( interval ) );
  }

  /**
   *  Set the pressure interpolation interval mb.
   */
  public void addPressureInterpolate( int interval )
  {
    pressureInterpolateParams.put( DataSetDecorator.PARAM_PRESSURE_INTERPOLATE_INTERVAL, new Integer( interval ) );
  }

  /**
   *  Set the sounding interpolation height coordinates.
   * @param heightCoordinates  "pressure" or "height"
   * @param interval   mb or meters 25, 100 default respectively.
   */
  public void addSoundingInterpolate( String heightCoordinates, int interval )
  {
    soundingInterpolateParams.put( DataSetDecorator.PARAM_SOUNDING_INTERPOLATE_COORDINATES, heightCoordinates );
    soundingInterpolateParams.put( DataSetDecorator.PARAM_HEIGHT_INTERPOLATE_INTERVAL, new Integer( interval ) );
  }

  /**
   * Set the pseudo sounding parameters.
   *
   * @param latitude
   * @param longitude
   */
  public void addPseudoSounding( double latitude, double longitude )
  {
    pseudoSoundingParams.put( DataSetDecorator.PARAM_LATITUDE, new Double( latitude ) );
    pseudoSoundingParams.put( DataSetDecorator.PARAM_LONGITUDE, new Double( longitude ) );
  }

  /**
   *  Add a unit converter.
   */
  public void addUnitConverter( StaticUnitConverter unitConverter )
  {
    unitConverters.add( unitConverter );
  }

  /**
   *  Add a qc algorithm.
   */
  public void addQcAlgorithm( String algo )
  {
    qcAlgorithm.add( algo );
  }

  /**
   * Add a new Field.
   */
  public void addField( String field )
  {
    fields.addField( field );
  }

  public void setFields( Fields fields )
  {
    this.fields = fields;
    derivedFieldParams.put( DataSetDecorator.PARAM_DERIVED_FIELDS, fields );
  }

  /**
   *  Returns true if this decorator container is empty.
   */
  public boolean isEmpty()
  {
    boolean empty = true;
    if( ! unitConverters.isEmpty() )
    {
      empty = false;
    }
    else if( ! qcAlgorithm.isEmpty() )
    {
      empty = false;
    }
    else if( ! heightInterpolateParams.isEmpty() )
    {
      empty = false;
    }
    else if( ! soundingInterpolateParams.isEmpty() )
    {
      empty = false;
    }
    else if( ! pressureInterpolateParams.isEmpty() )
    {
      empty = false;
    }
    else if( ! pseudoSoundingParams.isEmpty() )
    {
      empty = false;
    }
    else if( ! derivedFieldParams.isEmpty() )
    {
      empty = false;
    }
    return empty;
  }

  public boolean hasA( String decoratorName )
  {
    Object decorator = get( decoratorName );
    if( decorator != null )
      return true;
    return false;
  }

  /**
   *  Remove empty decorators.
   */
  public void finalizeDecorator()
  {
    if( unitConverters.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_UNIT_CONVERSION );
    }
    if( qcAlgorithm.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_QC );
    }
    if( heightInterpolateParams.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_HEIGHT_INTERPOLATE );
    }
    if( soundingInterpolateParams.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_SOUNDING_INTERPOLATE );
    }
    if( pressureInterpolateParams.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_PRESSURE_INTERPOLATE );
    }
    if( pseudoSoundingParams.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_PSEUDO_SOUNDING );
    }
    if( derivedFieldParams.isEmpty() )
    {
      remove( DataSetDecorator.DECORATOR_DERIVED_FIELDS );
    }
  }

  /**
   *  To String method.
   */
  public String toString()
  {
    StringBuffer sbuffer = new StringBuffer();
    sbuffer.append( "Decorator < UnitConvertor <" );
    Iterator iter = unitConverters.iterator();
    while( iter.hasNext() )
    {
      sbuffer.append( " "+iter.next() );
    }
    sbuffer.append(" > >");
    return sbuffer.toString();
  }

}


