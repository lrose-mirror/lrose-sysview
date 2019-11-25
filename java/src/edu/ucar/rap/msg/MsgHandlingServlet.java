// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.util.log.Severity;
import edu.ucar.rap.xml.EnvironmentVariables;

//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//
/**
 *  Servlet to handle Messages
 *
 * @author <A HREF="mailto:fisherh@ucar.edu"> Hank Fisher</a>
 *
 * @version 0.8
 *
 */
//~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~//

public class MsgHandlingServlet extends HttpServlet
{
  static
  {
    EnvironmentVariables.init();
    configureLogging();
  }

  private static void configureLogging()
  {
    String logToScreen = EnvironmentVariables.get("LOG_TO_SCREEN", "true" );
    String logToFile = EnvironmentVariables.get("LOG_TO_FILE", "false" );
    String logToDB = EnvironmentVariables.get("LOG_TO_DB", "false" );
    String logLevel = EnvironmentVariables.get("LOG_LEVEL", "INFO" );

    int severity = Severity.asInt( logLevel );
    Log.getInstance().setLogLevel( severity );

    boolean logToScreenB = true;
    boolean logToFileB = false;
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
    Log.getInstance().setAppName( "MsgHandlingServlet" );
    Log.getInstance().setFileNamePrefix( "MsgHandlingSerlvet" );
    Log.getInstance().setFilePath( EnvironmentVariables.get("LOG_DIR", "." ) );
    Log.getInstance().setLogToDB( logToDBB );
//    Log.getInstance().setDBLog( new DBLog( new LogDBSetup() ) );
  }


  public void init( ServletConfig config )
  throws ServletException
  {
    super.init( config );
  }

  /**
   *  This method implements the GET request for the MsgHandlingServlet,
   *  by writing a short HTML page to the response.
   *
   *  This is a good way to test that the servlet is operational from
   *  a browser.
   *
   * @param req The request.
   * @param res The response.
   * @throws ServletException
   * @throws IOException
   */
  public void doGet( HttpServletRequest req, HttpServletResponse res )
      throws ServletException, IOException
  {
    res.setContentType( "text/html" );
    PrintWriter writer = res.getWriter();
    Log.info( "MsgHandlingServlet: Handling GET request." );
    writer.println( "<HTML><HEAD><TITLE>MsgHandlingServlet</TITLE></HEAD><BODY bgcolor=\"#FFFFFF\">" );
    writer.println( "<H1>MsgHandlingServlet</H1>" );
    writer.println( "<H2>You have successfully reached the servlet.</H2>" );
    writer.println( "</BODY></HTML>" );
    writer.close();
  }

  public synchronized void doPost( HttpServletRequest req,
                                   HttpServletResponse res )
  throws ServletException, IOException
  {
    Msg request = null;
    Msg response = null;
    edu.ucar.rap.msg.command.ICommand cmd = null;
    boolean commandSuccess = true;

    String cmdName = "";
    try
    {
      // Read a Msg from the request's input stream
      ObjectInputStream ois = new ObjectInputStream( req.getInputStream() );
      request = (Msg) ois.readObject();
      ois.close();

      // Make a new Response Msg
      Log.info( "MsgHandlingServlet Received Request : " + request );
      //System.out.println( "MsgHandlingServlet Received Request : "+request );
      response = request.createResponse();

      // Create the appropriate Command
      cmdName = (String)request.get( Msg.KEY_COMMAND );
      Class cmdClass = Class.forName( cmdName );    // Used to be + "Handler"!!! It is not that anymore!  Use the entire class name for the command!!!
      cmd = (edu.ucar.rap.msg.command.ICommand)cmdClass.newInstance();

      // Do it !!!
      Log.debug( "MsgHandlingServlet Processing Request : "+request );
      commandSuccess = cmd.handleCommand( request, response );
    }
    catch( Throwable t )
    {
      commandSuccess = false;
      Log.error( "MsgHandlingServlet.doPost() Unable to handle command: " + cmdName, t );
      if( response == null )
      {
        response = new Msg( "-1", (String)request.get( Msg.KEY_COMMAND ) );
      }
      response.error( "UNABLE TO HANDLE COMMAND " + cmdName,  t  );
//      response.put( Msg.KEY_ERROR_DESCRIPTION, "UNABLE TO HANDLE COMMAND" );
//      response.put( Msg.KEY_ERROR_EXCEPTION, ExceptionToString.toString( t ) );
//      response.put( Msg.KEY_ERROR_SEVERITY, Msg.VALUE_SEVERITY_ERROR );
    }

    // Send the reply back to the client
    try
    {
      response.put( Msg.KEY_COMMAND_SUCCESS, new Boolean( commandSuccess ) );

      ObjectOutputStream oos = new ObjectOutputStream( res.getOutputStream() );
      oos.writeObject( response );
      oos.close();

      Log.info( "MsgHandlingServlet Reply : Success = (" + commandSuccess + ") : " + response );

      return;
    }
    catch( Throwable t )
    {
      Log.error( "MsgHandlingServlet... UNABLE TO SEND REPLY !!!", t );
    }
  }
}


