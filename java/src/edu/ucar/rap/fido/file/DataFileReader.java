// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DataFileReader
//
//  $Id: DataFileReader.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;

import java.io.*;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.fido.msg.FIDOMsgConst;

/**
 *  This class reads a file as binary data.
 */
public class DataFileReader implements IFileReader
{

  public void readFile( Msg request, Msg response )
  {
    String strFilename = null;

    try {
      //  KEY_FILE_NAME is guaranteed to be here, but KEY_DIR_NAME is optional
      strFilename = (String)request.get( FIDOMsgConst.KEY_FILE_NAME );
      String strDirectory = (String)request.get( FIDOMsgConst.KEY_DIR_NAME );

      File file = null;

      if( strDirectory != null )
      {
        file = new File( strDirectory, strFilename );
      }
      else
      {
        file = new File( strFilename );
      }

      FileInputStream fis = new FileInputStream( file );
      BufferedInputStream bis = new BufferedInputStream( fis );
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      byte [] buf = new byte[1024];
      int howmany;
      while ((howmany = bis.read(buf)) > 0)
      {
        output.write(buf, 0, howmany);
      }
      bis.close();
      output.flush();
      byte [] data = output.toByteArray();

      response.put( FIDOMsgConst.KEY_FILE_DATA, data );
      response.put( FIDOMsgConst.KEY_DATA_CLASS, FIDOMsgConst.VALUE_DATA_CLASS_BYTE_ARRAY );
    }
    catch ( FileNotFoundException fnfe )
    {
      response.error( "File not found: " + strFilename, fnfe  );
    }
    catch ( IOException ioe )
    {
      response.error( "Could not read file: " + strFilename,  ioe  );
    }
    catch ( Throwable t )
    {
      response.error( "Unexpected error reading file: " + strFilename,  t );
    }

  }
}


