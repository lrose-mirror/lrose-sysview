// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido2.client.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.util.db.DBLog;
import edu.ucar.rap.util.db.LogDBSetup;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import java.util.*;

public class TestFIDOProxy
{
  private static final String APP_NAME = "TestFIDOProxy";
  private static final String FILENAME_PREFIX = APP_NAME;

  private static class TestMsgHandler implements edu.ucar.rap.fido.client.IFIDOMsgHandler
  {
    public boolean handleMsg( Msg m )
    {
      DataSet ds = (DataSet)m.get( FIDOMsgConst.KEY_DATA );
      Iterator li = ds.getDataIterator();
      if( li != null )
      {
        while( li.hasNext() )
        {
          System.out.println( li.next() );
        }
      }
      return true;
    }
  }

  public TestFIDOProxy()
  {
  }

  /**
   * Configure logging from the environment/command line variables.
   */
  private static void initLogging()
  {
    String logToScreen = EnvironmentVariables.get( "LOG_TO_SCREEN", "true" );
    String logToFile = EnvironmentVariables.get( "LOG_TO_FILE", "true" );
    String logToDB = EnvironmentVariables.get( "LOG_TO_DB", "false" );
    String logLevel = EnvironmentVariables.get( "LOG_LEVEL", "INFO" );

    int severity = Severity.asInt( logLevel );
    Log.getInstance().setLogLevel( severity );

    boolean logToScreenB = true;
    boolean logToFileB = true;
    boolean logToDBB = false;
    try
    {
      logToScreenB =  new Boolean( logToScreen ).booleanValue();
      logToFileB = new Boolean( logToFile ).booleanValue();
      logToDBB = new Boolean( logToDB ).booleanValue();
    }
    catch( Throwable ignore ){}
    Log.getInstance().setLogToScreen( logToScreenB );
    Log.getInstance().setLogToFile( logToFileB );
    Log.getInstance().setLogToDB( logToDBB );
    Log.getInstance().setAppName( APP_NAME );
    Log.getInstance().setFileNamePrefix( FILENAME_PREFIX );
    Log.getInstance().setFilePath( EnvironmentVariables.get( "LOG_DIR", "." ) );
    if( logToDBB )
    {
      Log.getInstance().setDBLog( new DBLog( new LogDBSetup() ) );
    }
  }

  public static void main( String [] args )
  {
    edu.ucar.rap.xml.EnvironmentVariables.init();
    initLogging();
    Log.debug( "Logging initialized" );
    FIDORequest request = FIDORequestFactory.createGetDataRequest( DataType.SURFACE );
    request.addConstraint( new AgeConstraint( IDataConst.VAR_TIMESTAMP, Calendar.HOUR, 24 ) );
    request.setSiteCode( "DEN" );

    //FIDOResponse response = FIDOProxy.getInstance().sendRequest( request );
    request.finalizeMsg();
    Msg m = request.getMsg();
    TestMsgHandler handler = new TestMsgHandler();
    FIDOProxy.getInstance().sendMsg( m, handler );

    try
    {
      Thread.sleep( 5000 );
    }
    catch( InterruptedException ie )
    {

    }
  }
}
