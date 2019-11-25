// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SocketServer
//
//  $Id: SocketServer.java,v 1.10 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.fido.server.config.XMLConfigFile;
import edu.ucar.rap.fido2.task.NotifyCompletionHandler;
import edu.ucar.rap.fido2.task.Task;
import edu.ucar.rap.fido2.task.TaskCompletionHandler;
import edu.ucar.rap.util.misc.ThreadPool;
import edu.ucar.rap.xml.EnvironmentVariables;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 *  This class implements a server which listens on a socket for
 *  FIDO requests.
 */
public class SocketServer implements Runnable
{
  /** The logger for this class. */
  private static final Logger logger = Logger.getLogger( SocketServer.class.getPackage().getName() );

  /** Environment variable which will contain the server port. */
  public static final String ENV_FIDO_SERVER_PORT = "FIDO_PORT";

  /** The default server port. */
  public static final int DEFAULT_PORT = 4556;

  /** Application name, used in log messages. */
  private static final String APP_NAME = "FIDOSocketServer";

  /** The file name prefix for log files. */
  //private static final String FILENAME_PREFIX = APP_NAME;

  /** The property name for the XML configuration file. */
  protected static final String FIDO_XML_CONFIG_PROPERTY = "fido.config";

  /** The minimum number of threads available for servicing requests.  This is
   *  the amount of threads the server will start with. */
  private static final int MIN_THREADS = 5;

  /** The maximum number of threads available for servicing requests. */
  private static final int MAX_THREADS = 50;

  /** The initiator, which reads requests from the queue.*/
  private Initiator initiator = new Initiator();

  /** The proactor, which handles completed events. */
  private Proactor proactor = new Proactor();

  /** The server port. */
  private int port = DEFAULT_PORT;

  /** The server socket. */
  private ServerSocket serverSocket;

  /** Flag indicating whether to stop the server. */
  private boolean stop = false;

  /** The scheduler for task scheduling. */
  private Scheduler scheduler;

  /** The thread pool for waiting on tasks. */
  private ThreadPool threadPool;

  /**
   *  This task implements the runnable for handling a task.
   */
  class TaskThread implements Runnable
  {
    /** The task for this thread to handle. */
    private Task task;

    /** The socket which will receive the task output. */
    private Socket socket;

    /**
     *  Create a new TaskThread instance.
     */
    public TaskThread( Task task, Socket socket )
    {
      this.task = task;
      this.socket = socket;
    }

    /**
     *  Handle the task.  This method puts the task on the task queue, and then
     *  waits until task completion.  Then it sends the task output back to the
     *  client, and closes the client socket.
     */
    public void run()
    {
      TaskCompletionHandler handler = new NotifyCompletionHandler();
      task.setCompletionHandler( handler );

      synchronized( task )
      {
        InputQueue.getQueue().enqueue( task );
        try
        {
          //  Wait here until the task is finished.  The completion handler will notify when the
          //  task has completed.
          task.wait();
        }
        catch( InterruptedException ie )
        {
          logger.log( Level.WARNING, "Unexpected exception.", ie );
        }
      }

      Object output = task.getOutput();

      try
      {
        ObjectOutputStream ostream = new ObjectOutputStream( socket.
            getOutputStream() );
        ostream.writeObject( output );
      }
      catch( IOException ioe )
      {
        logger.log( Level.SEVERE, "Couldn't send task output back to client.", ioe );
      }
      finally
      {
        //  Always close the socket after completion.
        try
        {
          socket.close();
        }
        catch( IOException ioe )
        {
          logger.log( Level.SEVERE, "Couldn't close socket.", ioe );
        }
      }
    }
  }

  /**
   *  Create a new SocketServer instance.
   */
  public SocketServer()
  {
    //  Initialize the thread pool...
    try
    {
      threadPool = new ThreadPool( MIN_THREADS, MAX_THREADS );
    }
    catch( Exception e )
    {
      logger.log( Level.SEVERE, "Couldn't create thread pool.", e );
    }
  }

  /**
   *  Create a new SocketServer listening on the given port.
   *
   * @param port
   */
  public SocketServer( int port )
  {
    this.port = port;
  }

  /** Get the server port. */
  public int getPort()
  {
    return port;
  }

  /**
   *  Attempt to open the server socket.
   */
  private boolean openSocket()
  {
    boolean retval = false;
    //  Open the socket.
    try
    {
      serverSocket = new ServerSocket( getPort() );
      retval = true;
      logger.log( Level.INFO, APP_NAME + " listening on port " + getPort() );
    }
    catch( IOException ioe )
    {
      logger.log( Level.SEVERE, "Couldn't open server socket for port " + getPort(), ioe );
    }
    return retval;
  }

  /**
   *  Run the server.
   */
  public void run()
  {
    try
    {
      initiator.startInitiator();
      proactor.startProactor();

      if( openSocket() )
      {
        logger.log( Level.INFO, APP_NAME + " started." );
      }
      else
      {
        stop = true;
      }

      //
      //  Keep listening until told to stop.
      //
      while( !stop )
      {
        try
        {
          Socket socket = serverSocket.accept();
          ObjectInputStream istream = new ObjectInputStream( socket.
              getInputStream() );
          Object input = null;
          try
          {
            input = istream.readObject();
          }
          catch( IOException ioe )
          {
            logger.log( Level.SEVERE, "Socket error.", ioe );
            if( socket.isClosed() )
            {
              logger.finer( "Socket was closed during previous error." );
            }
            else
            {
              logger.finer( "Socket was not closed during previous error." );
            }
          }
          Task task = new Task( input );
          Runnable runnable = new TaskThread( task, socket );
          if( threadPool != null )
          {
            threadPool.queue( runnable );
          }
          else
          {
            Thread t = new Thread( runnable );
            t.start();
          }
        }
        catch( ClassNotFoundException cnfe )
        {
          logger.log( Level.SEVERE, "Error reading from socket.", cnfe );
        }
        catch( IOException ioe )
        {
          logger.log( Level.SEVERE, "Socket error.", ioe );
        }
      }
    }
    catch( Exception ex )
    {
      logger.log( Level.SEVERE, "Unexpected error.", ex );
    }
    finally
    {
      initiator.stopInitiator();
      proactor.stopProactor();
    }

    logger.log( Level.INFO, "SocketServer exiting." );
    //Log.info( "SocketServer exiting." );
  }

  /**
   * Configure logging from the environment/command line variables.
   */
//  private void initLogging()
//  {
//    String logToScreen = EnvironmentVariables.get( "LOG_TO_SCREEN", "true" );
//    String logToFile = EnvironmentVariables.get( "LOG_TO_FILE", "true" );
//    String logToDB = EnvironmentVariables.get( "LOG_TO_DB", "false" );
//    String logLevel = EnvironmentVariables.get( "LOG_LEVEL", "INFO" );
//
//    int severity = Severity.asInt( logLevel );
//    Log.getInstance().setLogLevel( severity );
//
//    boolean logToScreenB = true;
//    boolean logToFileB = true;
//    boolean logToDBB = false;
//    try
//    {
//      logToScreenB = new Boolean( logToScreen ).booleanValue();
//      logToFileB = new Boolean( logToFile ).booleanValue();
//      logToDBB = new Boolean( logToDB ).booleanValue();
//    }
//    catch( Throwable ignore )
//    {}
//    Log.getInstance().setLogToScreen( logToScreenB );
//    Log.getInstance().setLogToFile( logToFileB );
//    Log.getInstance().setLogToDB( logToDBB );
//    Log.getInstance().setAppName( APP_NAME );
//    Log.getInstance().setFileNamePrefix( FILENAME_PREFIX );
//    Log.getInstance().setFilePath( EnvironmentVariables.get( "LOG_DIR", "." ) );
//    if( logToDBB )
//    {
//      Log.getInstance().setDB( new edu.ucar.rap.util.log.LogDBSetup() );
//    }
//  }

  /**
   *  Configure the server from an XML file.  The name of the config file
   *  is specified in the fido.config property.
   */
  private void configure()
  {
    String xmlConfigFilename = System.getProperty( FIDO_XML_CONFIG_PROPERTY );
    if( xmlConfigFilename == null )
    {
      System.out.println(
          "No configuration specified.  FIDO running with default configuration." );
    }
    else
    {
      System.out.println( "Starting FIDO server with configuration: " +
                          xmlConfigFilename );
      XMLConfigFile configFile = new XMLConfigFile( xmlConfigFilename );
      configFile.configure( true );
    }
  }

  /**
   *  Initialize the server.
   */
  public void init()
  {
    logger.log( Level.INFO, "Initializing server." );
    configure();

    // Create a scheduler for the initiator...
    //
    // For now the scheduler will be a simple thread pool scheduler
    // with 4 threads.
    try
    {
      scheduler = new ThreadPoolScheduler( 4 );
      initiator.setScheduler( scheduler );
    }
    catch( Exception e )
    {
      logger.log( Level.SEVERE, "Couldn't create thread pool scheduler.", e );
    }
  }

  /**
   *  Run the socket server.
   *
   * @param args
   */
  public static void main( String[] args )
  {
    logger.log( Level.INFO, "Starting server." );
    try
    {
      EnvironmentVariables.init( args );

      //  Get the port number from the environment variables, if it is not there then
      //  use the default port number.
      int port = DEFAULT_PORT;
      String portString = EnvironmentVariables.get( ENV_FIDO_SERVER_PORT );
      if( portString != null )
      {
        try
        {
          port = Integer.valueOf( portString ).intValue();
        }
        catch( NumberFormatException nfe )
        {
          logger.log( Level.WARNING, "FIDO_PORT must be an integer.  Using default port "
                      + DEFAULT_PORT + "." );
        }
      }

      SocketServer server = new SocketServer( port );
      server.init();
      server.run();
    }
    catch( Throwable t )
    {
      //  Exceptions should not reach here, this is an unrecoverable error.
      logger.log( Level.SEVERE, "Unexpected exception.", t );
    }
    logger.log( Level.INFO, "Exiting server." );
  }
}


