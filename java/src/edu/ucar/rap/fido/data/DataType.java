// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataType
//
//  $Id: DataType.java,v 1.19 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import edu.ucar.rap.fido.msg.*;
import java.util.*;

/**
 *  This class represents a FIDO data type.
 */
public class DataType implements FIDOMsgConst, IMsgStringValue
{
  /**  The data type. */
  private String dataType;

  /**  Map for data types. */
  static private HashMap dataTypeMap = new HashMap();

  public final static DataType TERRAIN                  = new DataType( VALUE_DATA_TYPE_TERRAIN );
  public final static DataType LIGHTNING                = new DataType( VALUE_DATA_TYPE_LIGHTNING );
  public final static DataType SURFACE                  = new DataType( VALUE_DATA_TYPE_SURFACE );
  public final static DataType RANGESURFACE             = new DataType( VALUE_DATA_TYPE_RANGESURFACE );
  public final static DataType MICROSTEPSURFACE         = new DataType( VALUE_DATA_TYPE_MICROSTEPSURFACE );
  public final static DataType PROFILER                 = new DataType( VALUE_DATA_TYPE_PROFILER );
  public final static DataType SOUNDING                 = new DataType( VALUE_DATA_TYPE_SOUNDING );
  public final static DataType SATELLITE                = new DataType( VALUE_DATA_TYPE_SATELLITE );
  public final static DataType MM5                      = new DataType( VALUE_DATA_TYPE_MM5 );
  public final static DataType PSEUDO_SURFACE           = new DataType( VALUE_DATA_TYPE_PSEUDO_SURFACE );
  public final static DataType PSEUDO_PROFILER          = new DataType( VALUE_DATA_TYPE_PSEUDO_PROFILER );
  public final static DataType PSEUDO_SOUNDING          = new DataType( VALUE_DATA_TYPE_PSEUDO_SOUNDING );
  public final static DataType RONG_MM5                 = new DataType( VALUE_DATA_TYPE_RONG_MM5 );
  public final static DataType VMET_MM5                 = new DataType( VALUE_DATA_TYPE_VMET_MM5 );
  public final static DataType CLIMO_MM5                = new DataType( VALUE_DATA_TYPE_CLIMO_MM5 );
  public final static DataType CQT_MM5                  = new DataType( VALUE_DATA_TYPE_CQT_MM5 );
  public final static DataType CQT_MM5_AVAILABLE_DATA   = new DataType( VALUE_DATA_TYPE_CQT_MM5_AVAILABLE_DATA );
  public final static DataType SAMS_STATISTICS          = new DataType( VALUE_DATA_TYPE_SAMS_STATISTICS );
  public final static DataType SAMS_VARIANCE_STATISTICS = new DataType( VALUE_DATA_TYPE_SAMS_VARIANCE_STATISTICS );
  public final static DataType SCIPUFF_DOSAGE           = new DataType( VALUE_DATA_TYPE_SCIPUFF_DOSAGE );
  public final static DataType MDV                      = new DataType( VALUE_DATA_TYPE_MDV );

  static
  {
    dataTypeMap.put( VALUE_DATA_TYPE_TERRAIN, TERRAIN );
    dataTypeMap.put( VALUE_DATA_TYPE_LIGHTNING, LIGHTNING );
    dataTypeMap.put( VALUE_DATA_TYPE_SURFACE, SURFACE );
    dataTypeMap.put( VALUE_DATA_TYPE_RANGESURFACE, RANGESURFACE );
    dataTypeMap.put( VALUE_DATA_TYPE_MICROSTEPSURFACE, MICROSTEPSURFACE );
    dataTypeMap.put( VALUE_DATA_TYPE_PROFILER, PROFILER );
    dataTypeMap.put( VALUE_DATA_TYPE_SOUNDING, SOUNDING );
    dataTypeMap.put( VALUE_DATA_TYPE_SATELLITE, SATELLITE );
    dataTypeMap.put( VALUE_DATA_TYPE_MM5, MM5 );
    dataTypeMap.put( VALUE_DATA_TYPE_PSEUDO_SURFACE, PSEUDO_SURFACE );
    dataTypeMap.put( VALUE_DATA_TYPE_PSEUDO_PROFILER, PSEUDO_PROFILER );
    dataTypeMap.put( VALUE_DATA_TYPE_PSEUDO_SOUNDING, PSEUDO_SOUNDING );
    dataTypeMap.put( VALUE_DATA_TYPE_RONG_MM5, RONG_MM5 );
    dataTypeMap.put( VALUE_DATA_TYPE_VMET_MM5, VMET_MM5 );
    dataTypeMap.put( VALUE_DATA_TYPE_CLIMO_MM5, CLIMO_MM5 );
    dataTypeMap.put( VALUE_DATA_TYPE_CQT_MM5, CQT_MM5 );
    dataTypeMap.put( VALUE_DATA_TYPE_CQT_MM5_AVAILABLE_DATA, CQT_MM5_AVAILABLE_DATA );
    dataTypeMap.put( VALUE_DATA_TYPE_SAMS_STATISTICS, SAMS_STATISTICS );
    dataTypeMap.put( VALUE_DATA_TYPE_SAMS_VARIANCE_STATISTICS, SAMS_VARIANCE_STATISTICS );
    dataTypeMap.put( VALUE_DATA_TYPE_SCIPUFF_DOSAGE, SCIPUFF_DOSAGE );
    dataTypeMap.put( VALUE_DATA_TYPE_MDV, MDV );
  }

  /**
   *  Get a data type from the name.
   */
  public static DataType getDataType( String name )
  {
    DataType dataType = (DataType)dataTypeMap.get( name );
    return dataType;
  }

  /**
   *  Create a new DataType instance.
   *
   *  @param the data type.
   */
  public DataType( String dataType )
  {
    this.dataType = dataType;
  }

  /**
   *  Set the data type.
   *  @deprecated.  This should be immutable.
   */
  public void setDataType( String dataType )
  {
    this.dataType = dataType;
  }

  /**
   *  Get the data type.
   */
  public String getDataType()
  {
    return dataType;
  }

  /**
   *  Get a string representation of this data type.
   */
  public String toString()
  {
    return dataType;
  }

  public boolean equals( Object o )
  {
    if( !(o instanceof DataType) )
      return false;

    DataType otherType = (DataType) o;

    return getDataType().equals( otherType.getDataType() );
  }
}


