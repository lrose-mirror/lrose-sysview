// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:43:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FileOutput
//
//  $Id: NetCDFWriter.java,v 1.16 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.output;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.util.log.*;
import java.util.*;
import ucar.nc2.*;
import ucar.ma2.*;

/**
 *  This class writes a data set to a NetCDF output file.
 */
public class NetCDFWriter implements IFileWriter
{

  /**
   *  Create a new NetCDFWriter instance.
   */
  public NetCDFWriter()
  {
  }

  /**
   *  Write a data set to a NetCDF output file.
   *
   *  @param fileName The name of the NetCDF file to create.
   *  @param ids The data set to write into the new NetCDF file.
   */
  public boolean writeFile( String fileName, IDataSet ids )
  {
    DataSet ds = ids.getDataSet();
    NetcdfFileWriteable netcdfFile = null;

    try
    {
      HashMap dimTable = new HashMap();
      HashMap originTable = new HashMap();
      HashMap arrayTable = new HashMap();

      //  Initialize the NetCDF object.
      netcdfFile = new NetcdfFileWriteable();
      netcdfFile.setName( fileName );

      //  Get the dimensions from the data set and add them
      //  to the NetCDF file.
      int numDimensions = ds.getNumDimensions();
      for( int i = 0; i < numDimensions; i++ )
      {
        edu.ucar.rap.fido.data.Dimension dim = ds.getDimension( i );
        ucar.nc2.Dimension ncDim = netcdfFile.addDimension( dim.getName(), dim.getLength() );
        dimTable.put( dim, ncDim );
      }

      //  Get the variables from the data set and add them
      //  to the NetCDF file.
      int numVariables = ds.getNumVariables();

      for( int i = 0; i < numVariables; i++ )
      {
        edu.ucar.rap.fido.data.Variable var = ds.getVariable( i );
        if( var == null ) continue;
        edu.ucar.rap.fido.data.Dimension [] dims = var.getDimensions();
        int numDims = dims.length;
        ucar.nc2.Dimension [] ncDims = new ucar.nc2.Dimension[ numDims ];
        int [] origin = new int[ numDims ];
        for( int j = 0; j < numDims; j++ )
        {
          ucar.nc2.Dimension ncDim = (ucar.nc2.Dimension)dimTable.get( dims[ j ] );
          ncDims[ j ] = ncDim;
          origin[ j ] = 0;
        }
        String varName = var.getName();
        Object data = var.getData();
        ArrayAbstract array = getArray( data );

        /* Ignore the CONE_FACTOR and CENTER_LONGITUDE variables */
        if( varName.equals( IDataConst.VAR_CONE_FACTOR ) )
        {
          continue;
        }
        if( varName.equals( IDataConst.VAR_CENTER_LON ) )
        {
          continue;
        }

        if( array != null )
        {
          arrayTable.put( varName, array );
          Class dataType = array.getElementType();
          Log.verbose( "Adding variable: " + varName + " class: " + dataType );
          netcdfFile.addVariable( varName, dataType, ncDims );
          originTable.put( varName, origin );
          edu.ucar.rap.fido.data.Attribute [] atts = var.getAttributes();
          for( int j = 0; j < atts.length; j++ )
          {
            Object o = atts[ j ].getValue();
            if( o instanceof String )
            {
              String s = (String)o;
              netcdfFile.addVariableAttribute( varName, atts[ j ].getName(), s );
            }
            else if( o instanceof Number )
            {
              Number n = (Number)o;
              netcdfFile.addVariableAttribute( varName, atts[ j ].getName(), n );
            }
            else
            {
              netcdfFile.addVariableAttribute( varName, atts[ j ].getName(), o );
            }
          }
        }
        else
        {
          Log.warning( "NetCDFWriter.writeFile() - Cannot add variable: " + varName + ".  Data type not set.", null );
        }
      }

      //  Add the global attributes.
      int numAttributes = ds.getNumAttributes();
      for( int i = 0; i < numAttributes; i++ )
      {
        edu.ucar.rap.fido.data.Attribute att = ds.getAttribute( i );
        netcdfFile.addGlobalAttribute( att.getName(), att.getValue() );
      }

      //  Create the NetCDF file.  This creates the file and writes the header
      //  information, including dimensions, variables and attributes.
      netcdfFile.create();

      //  Now the NetCDF file is ready to write the data.  For each variable,
      //  copy the data into an AbstractArray and write it to the NetCDF file.
      for( int i = 0; i < numVariables; i++ )
      {
        edu.ucar.rap.fido.data.Variable var = ds.getVariable( i );
        if( var == null ) continue;
        String varName = var.getName();
        Object data = var.getData();
        if( data != null )
        {
          int [] origin = (int [])originTable.get( varName );
          ArrayAbstract array = (ArrayAbstract)arrayTable.get( varName );
          if( array != null )
          {
            netcdfFile.write( varName, origin, array );
          }
        }
      }

      //Not neccessary anymore?  Not in the new ucar.nc2 jar file
      //netcdfFile.close();
    }
    catch( Throwable t )
    {
      Log.error( "Couldn't write NetCDF file: " + fileName, t );
      return false;
    }

    return true;
  }

  /**
   *  Get a NetCDF Array from a data object.  If the object is a long
   *  array of rank 1, the object will first be copied to a int array
   *  of rank 1, because netCDF doesn't support long data types.
   */
  private ArrayAbstract getArray( Object data )
  {
    ArrayAbstract array = null;
    try
    {
      if( data instanceof long [] )
      {
        long [] larray = (long [])data;
        int [] newData = new int[ larray.length ];
        for( int i = 0; i < larray.length; i++ )
        {
          newData[ i ] = (int)larray[ i ];
        }
        array = ArrayAbstract.factory( newData );
      }
      else
      {

        array = ArrayAbstract.factory( data );
      }
    }
    catch( Throwable t )
    {
      Log.error( "NetCDFWriter.getArray() - Couldn't create NetCDF array for object of type: " + data.getClass().getName(),
                 t );
    }
    return array;
  }

  public static void main( String [] args )
  {
    Log.getInstance().setLogLevel( Severity.VERBOSE_DEBUG );

    DataSet ds = new DataSet( edu.ucar.rap.fido.msg.FIDOMsgConst.VALUE_DATA_TYPE_MM5 );
    edu.ucar.rap.fido.data.Dimension time = new edu.ucar.rap.fido.data.Dimension( "time", 2 );
    edu.ucar.rap.fido.data.Dimension rows = new edu.ucar.rap.fido.data.Dimension( "rows", 2 );
    edu.ucar.rap.fido.data.Dimension cols = new edu.ucar.rap.fido.data.Dimension( "cols", 2 );
    edu.ucar.rap.fido.data.Dimension fulllevels = new edu.ucar.rap.fido.data.Dimension( "fulllevels", 3 );
    edu.ucar.rap.fido.data.Dimension halflevels = new edu.ucar.rap.fido.data.Dimension( "halflevels", 2 );

    int [] timeData = { 60, 120 };
    double [][] latData = { { 29.0, 30.0 }, { 29.1, 30.1 } };
    double [][] lonData = { { 100.0, 101.0 }, { 100.1, 101.1 } };
    double [][][][] tempData = { { { { 50.0, 51.0 }, { 40, 41 } }, { { 48, 49 }, { 38, 39 } } },
                                 { { { 50.5, 51.5 }, { 40.5, 41.5 } }, { { 48.5, 49.5 }, { 38.5, 39.5 } } }
                               };
    double [][][][] uwindData = { { { { 5.0, 5.0 }, { 4, 4 } }, { { 4, 4 }, { 3, 3 } } },
                                 { { { 5.5, 5.5 }, { 4.5, 4.5 } }, { { 4.5, 4.5 }, { 3.5, 3.5 } } }
                                };
    double [][][][] vwindData = { { { { 5.0, 5.0 }, { 4, 4 } }, { { 4, 4 }, { 3, 3 } } },
                                 { { { 5.5, 5.5 }, { 4.5, 4.5 } }, { { 4.5, 4.5 }, { 3.5, 3.5 } } }
                               };
    double [][][][] wwindData = { { { { 30.0, 31.0 }, { 90, 91 } }, { { 8, 9 }, { 4, 2 } } },
                                 { { { 30.0, 31.5 }, { 90.5, 41.5 } }, { { 8.5, 4.5 }, { 0.5, 9.5 } } }
                               };

    ds.addDimension( time );
    ds.addDimension( rows );
    ds.addDimension( cols );
    ds.addDimension( fulllevels );
    ds.addDimension( halflevels );

    edu.ucar.rap.fido.data.Dimension [] dims = { rows, cols };
    edu.ucar.rap.fido.data.Variable lat = new edu.ucar.rap.fido.data.Variable( "latitude", dims );
    lat.setData( latData );
    lat.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "degrees_n" ) );
    lat.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "Degrees latitude" ) );

    edu.ucar.rap.fido.data.Variable lon = new edu.ucar.rap.fido.data.Variable( "longitude", dims );
    lon.setData( lonData );
    lon.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "degrees_e" ) );
    lon.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "Degrees longitude" ) );

    edu.ucar.rap.fido.data.Dimension [] dims2 = { time, halflevels, rows, cols };
    edu.ucar.rap.fido.data.Variable temp = new edu.ucar.rap.fido.data.Variable( "temperature", dims2 );
    temp.setData( tempData );
    temp.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "C" ) );
    temp.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "temperature" ) );
    edu.ucar.rap.fido.data.Variable uwind = new edu.ucar.rap.fido.data.Variable( "uwind", dims2 );
    uwind.setData( uwindData );
    uwind.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "m/s" ) );
    uwind.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "u wind component" ) );
    edu.ucar.rap.fido.data.Variable vwind = new edu.ucar.rap.fido.data.Variable( "vwind", dims2 );
    vwind.setData( vwindData );
    vwind.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "m/s" ) );
    vwind.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "v wind component" ) );

    edu.ucar.rap.fido.data.Dimension [] dims3 = { time, fulllevels, rows, cols };
    edu.ucar.rap.fido.data.Variable wwind = new edu.ucar.rap.fido.data.Variable( "wwind", dims3 );
    wwind.setData( wwindData );
    wwind.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "m/s" ) );
    wwind.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "w wind component" ) );

    edu.ucar.rap.fido.data.Dimension [] dims4 = { time };
    edu.ucar.rap.fido.data.Variable timeVar = new edu.ucar.rap.fido.data.Variable( "time", dims4 );
    timeVar.setData( timeData );
    timeVar.setAttribute( new edu.ucar.rap.fido.data.Attribute( "units", "seconds" ) );
    timeVar.setAttribute( new edu.ucar.rap.fido.data.Attribute( "description", "seconds from 01/01/1970" ) );


    ds.addVariable( lat );
    ds.addVariable( lon );
    ds.addVariable( temp );
    ds.addVariable( uwind );
    ds.addVariable( vwind );
    ds.addVariable( wwind );
    ds.addVariable( timeVar );

    NetCDFWriter writer = new NetCDFWriter();
    writer.writeFile( "mm5.cdf", ds );
  }
}


