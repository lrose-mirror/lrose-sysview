// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IDataSetDecorator
//
//  $Id: IDataSetDecorator.java,v 1.13 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.decorator;
import edu.ucar.rap.msg.*;

/**
 *  This interface should be defined by classes
 *  which decorate a data set.
 */
public interface IDataSetDecorator
{
  //
  //  Each decorator should have a constant defined here.
  //
  /** Unit conversion decorator. */
  static final String DECORATOR_UNIT_CONVERSION = "UnitConversionDecorator";
  /** Derived fields decorator. */
  static final String DECORATOR_DERIVED_FIELDS  = "DerivedFieldsDecorator";
  /** Population control decorator. */
  static final String DECORATOR_POPLULATION_CONTROL = "DataConversionPopulationControlDecorator";
  /** BadValue to Nan decorator. */
  static final String DECORATOR_BAD_VALUE_TO_NAN = "DataConversionBadValueToNaNDecorator";
  /** Quality Control decorator. */
  static final String DECORATOR_QC = "QCDecorator";
  /** Height Interpolate decorator */
  static final String DECORATOR_HEIGHT_INTERPOLATE = "HeightInterpolateDecorator";
  /** Pressure Interpolate decorator */
  static final String DECORATOR_PRESSURE_INTERPOLATE = "PressureInterpolateDecorator";
  /** Sounding interpolate decorator */
  static final String DECORATOR_SOUNDING_INTERPOLATE = "SoundingInterpolaterDecorator";
  /** Pseudo sounding creation decorator */
  static final String DECORATOR_PSEUDO_SOUNDING = "PseudoSoundingDecorator";

  //
  //  The decorators have specially defined parameters.
  //
  /** Unit conversions parameter. */
  static final String PARAM_UNIT_CONVERTERS = "UnitConverters";
  /** Derived Fields parameter. */
  static final String PARAM_DERIVED_FIELDS = "DerivedFields";
  /** QC algorithms parameter. */
  static final String PARAM_QC_ALGORITHMS = "QCAlgorithms";
  /** Height interpolate interval. */
  static final String PARAM_HEIGHT_INTERPOLATE_INTERVAL = "HeightInterpolateInterval";
  /** Sounding interpolate height coordinates. */
  static final String PARAM_SOUNDING_INTERPOLATE_COORDINATES = "SoundingHeightCoordinates";
  /** Pressure interpolate interval. */
  static final String PARAM_PRESSURE_INTERPOLATE_INTERVAL = "PressureInterpolateInterval";
  /** Latitude for pseudo soundings */
  static final String PARAM_LATITUDE                      = "Latitude";
  /** Latitude for pseudo soundings */
  static final String PARAM_LONGITUDE                     = "Longitude";


  /**
   *  Decorate the data set.
   */
  void decorate( Msg response );
}


