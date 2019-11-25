// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FileLocations
//
//  $Id: FileLocations.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;

import java.util.*;

/**
 *  This class maps file data types to directories.
 */
public class FileLocations
{
  /**
   *  The singleton instance.
   */
  private static FileLocations instance = new FileLocations();


  /**
   *  The key to the locations map.
   */
  static class DataType
  {
    String dataType;
    String type;

    DataType( String dataType, String type )
    {
      this.dataType = dataType;
      this.type = type;
    }

    public boolean equals( Object obj )
    {
      boolean equal = false;
      DataType dt = (DataType)obj;
      if( dt.type == null )
      {
        equal = dataType.equals( dt.dataType ) && type == null;
      }
      else
      {
        equal = type != null && dataType.equals( dt.dataType ) && type.equals( dt.type );
      }
      return equal;
    }

    /**
     *  Required for the key lookup to work in a HashMap.
     */
    public int hashCode()
    {
      int code;
      if( type == null )
      {
        code = dataType.hashCode();
      }
      else
      {
        code = dataType.hashCode() + type.hashCode();
      }
      return code;
    }
  }

  /**
   *  The locations map.
   */
  private static HashMap locationInfo = new HashMap();

  /**
   *
   */
  private FileLocations()
  {
  }

  /**
   *  Get the FileLocations instance.
   */
  public static FileLocations getInstance()
  {
    return instance;
  }

  /**
   *  Set a location.
   */
  public void setLocation( String dataType, String type, String directory )
  {
    DataType dt = new DataType( dataType, type );
    locationInfo.put( dt, directory );
  }

  /**
   *  Get a location.
   */
  public String getLocation( String dataType, String type )
  {
    DataType dt = new DataType( dataType, type );
    String directory = (String)locationInfo.get( dt );
    return directory;
  }

//  public static void main( String [] args )
//  {
//    FileLocations locations = FileLocations.getInstance();
//    DataType dt = new DataType( "Satellite", "IR" );
//    locations.setLocation( "Satellite", "IR", "directory1" );
//    DataType dt2 = new DataType( "Satellite", "IR" );
//    System.out.println( "dt " + ( ( dt.equals( dt2 ) ) ? "equals" : "does not equal" ) + " dt2" );
//    String directory = locations.getLocation( "Satellite", "IR" );
//    System.out.println( "The directory is: '" + directory + "' (should be 'directory1')" );
//    dt2 = new DataType( "Satellite", "VIS" );
//    System.out.println( "dt " + ( ( dt.equals( dt2 ) ) ? "equals" : "does not equal" ) + " dt2" );
//  }
}


