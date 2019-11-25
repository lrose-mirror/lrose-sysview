// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.file;
import java.io.*;
//import ucar.nc2.*;
//import ucar.ma2.*;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.msg.FIDOMsgConst;
import visad.FlatField;

public class NetCDFFileReader implements IFileReader
{
  /**
   *
   */
  public void readFile( Msg request, Msg response )
  {
    String fileName = "";

    try {
      fileName = (String)request.get( FIDOMsgConst.KEY_FILE_NAME );
      response.put( FIDOMsgConst.KEY_FILE_NAME, fileName );
//      NetcdfFile netcdfFile = new NetcdfFile( fileName );
//      Variable varAlt = netcdfFile.findVariable( "alt" );
//      Variable varLon = netcdfFile.findVariable( "lon" );
//      Variable varLat = netcdfFile.findVariable( "lat" );
//      Array alt = varAlt.read();
//      Array lon = varLon.read();
//      Array lat = varLat.read();
      Log.debug( "Start visad netcdf read" );
      FlatField data = (FlatField) new visad.data.netcdf.Plain().open( fileName );
      Log.debug( "Start visad FlatField write" );
      FileOutputStream fis = new FileOutputStream( "visad.FlatField.data" );
      ObjectOutputStream oos = new ObjectOutputStream( fis );
      oos.writeObject( data );
      oos.flush();
      oos.close();
      Log.debug( "Finish visad FlatField write" );
      response.put( FIDOMsgConst.KEY_DATA, data );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_VISAD_DATA );
    }
//    catch ( FileNotFoundException fnfe )
//    {
//      response.error( "1", "File not found: " + fileName, ExceptionToString.toString( fnfe ) );
//    }
//    catch ( IOException ioe )
//    {
//      response.error( "1", "Could not read file: " + fileName, ExceptionToString.toString( ioe ) );
//    }
    catch ( Throwable t )
    {
      response.error( "Unexpected error reading file: " + fileName, t  );
    }
  }
}


