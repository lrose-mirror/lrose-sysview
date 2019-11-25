// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgHandlerRMITest
//
//  $Id: MsgHandlerRMITest.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.test.server;

import java.io.*;
import java.rmi.*;
import junit.framework.TestCase;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;

/**
 *
 */
public class MsgHandlerRMITest extends TestCase
{
  private static final String RMI_HOST = "localhost";

  private static final String strDirectory = "/WSMR/ext_obs/goesir";
  private static final String strFilename = "ir20010724.1415.cdf";
  private static final int dataFileSize = 363008;

  //  If true, print out the responses
  private boolean verbose = false;

  // The filename filter must be serializable...
  private class MyFilenameFilter implements FilenameFilter, Serializable
  {
    public boolean accept( File dir, String name )
    {
      if( name.indexOf( "20010724.1415" ) != -1 )
      {
        return true;
      }
      return false;
    }
  };

  private FilenameFilter filenameFilter = new MyFilenameFilter();

  private IMsgHandlerRMI mh = null;

  public MsgHandlerRMITest( String name )
  {
    super( name );
  }

  public void setUp()
  {
    try {
      //  Get the RMI message handler
       mh = (IMsgHandlerRMI)Naming.lookup( "//" + RMI_HOST + "/" + IMsgHandlerRMI.SERVICE_NAME );
    }
    catch ( Throwable t )
    {
      t.printStackTrace();
    }

  }

  public void testDirList()
  {
    if( verbose )
    {
      System.out.println( "Testing DirList command...");
    }
    String [] fileList1 = null;
    String [] fileList2 = null;
    String [] fileList3 = null;

    try
    {
      assertTrue( "RMI Lookup failed.", mh != null );

      //  Create the DIR_LIST message
      Msg m = new Msg( "TestDirList", FIDOMsgConst.COMMAND_DIR_LIST );
      m.put( FIDOMsgConst.KEY_DIR_NAME, strDirectory );

      //  Get a directory listing with no filter
      Msg response = mh.handleMsg( m );
      fileList1 = (String [])response.get( FIDOMsgConst.KEY_DIR_LIST );

      if( verbose )
      {
        System.out.println( "No Filter:" );
        for (int i = 0; i < fileList1.length; i++)
        {
          System.out.println( fileList1[ i ] );
        }
      }

      //  Get a directory listing with a String filter
      String strFilenameFilter = ".cdf";
      m.put( FIDOMsgConst.KEY_FILENAME_FILTER, strFilenameFilter );
      response = mh.handleMsg( m );
      fileList2 = (String [])response.get( FIDOMsgConst.KEY_DIR_LIST );

      if( verbose )
      {
        System.out.println( "String Filter:" );
        for (int i = 0; i < fileList2.length; i++)
        {
          System.out.println( fileList2[ i ] );
        }
      }

      //  Get a directory listing with a Serializable FilenameFilter
      m.put( FIDOMsgConst.KEY_FILENAME_FILTER, filenameFilter );
      response = mh.handleMsg( m );
      fileList3 = (String [])response.get( FIDOMsgConst.KEY_DIR_LIST );

      if( verbose )
      {
        System.out.println( "java.io.FilenameFilter Filter:" );
        for (int i = 0; i < fileList3.length; i++)
        {
          System.out.println( fileList3[ i ] );
        }
      }

      String assertMsg = "Check contents of '" + strDirectory + "' on " + RMI_HOST;
      assertTrue( assertMsg, fileList1.length == 28 );
      assertTrue( assertMsg, fileList2.length == 26 );
      assertTrue( assertMsg, fileList3.length == 1 );
    }
    catch ( Throwable t )
    {
      t.printStackTrace();
      assertTrue( "RMI Error: " + t.getMessage(), false );
    }
  }

  public void testGetFile()
  {
    if( verbose )
    {
      System.out.println( "Testing GetFile command...");
    }
    try
    {
      Msg m = new Msg( "TestGetFile", FIDOMsgConst.COMMAND_GET_FILE );
      m.put( FIDOMsgConst.KEY_FILE_NAME, strFilename );
      m.put( FIDOMsgConst.KEY_DIR_NAME, strDirectory );
      Msg response = mh.handleMsg( m );

      String dataClass = (String)response.get( FIDOMsgConst.KEY_DATA_CLASS );
      if( verbose )
      {
        System.out.println( "DataClass = " + dataClass );
      }
      assertTrue( dataClass.equals( FIDOMsgConst.VALUE_DATA_CLASS_BYTE_ARRAY ) );

      byte [] data = (byte [])response.get( FIDOMsgConst.KEY_FILE_DATA );
      int size = data.length;
      if( verbose )
      {
        System.out.println( "File size = " + size );
      }
      assertTrue( size == dataFileSize );

    }
    catch ( Throwable t )
    {
      t.printStackTrace();
      assertTrue( "RMI Error: " + t.getMessage(), false );
    }

  }

  public void testGetLatestFilename()
  {
    if( verbose )
    {
      System.out.println( "Testing GetLatestFilename command..." );
    }

    try
    {
      Msg m = new Msg( "TestGetLatestFilename", FIDOMsgConst.COMMAND_GET_LATEST_FILENAME );
      m.put( FIDOMsgConst.KEY_DIR_NAME, strDirectory );
      Msg response = mh.handleMsg( m );
      String latestFilename = (String)response.get( FIDOMsgConst.KEY_FILE_NAME );
      assertTrue( latestFilename.equals( "junk2" ) );

      m.put( FIDOMsgConst.KEY_FILENAME_FILTER, ".cdf" );
      response = mh.handleMsg( m );
      latestFilename = (String)response.get( FIDOMsgConst.KEY_FILE_NAME );
      assertTrue( latestFilename.equals( "ir20010724.1645.cdf" ) );
    }
    catch( Throwable t )
    {
      t.printStackTrace();
      assertTrue( false );
    }
  }
}


