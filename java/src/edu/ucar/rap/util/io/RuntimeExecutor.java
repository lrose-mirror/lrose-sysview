// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import java.io.*;

import java.util.logging.Logger;

/**
 * Enables calling a shell script from Java.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class RuntimeExecutor
{
  private static final Logger _log = Logger.getLogger(RuntimeExecutor.class.getName());

  /**
   * Because some command-line apps dump non-error messages (such as copyright info) to the
   * to the STD ERROR stream, this boolean allows callers to determine whether to inspect
   * this error stream when determining if errors occurred.  The default is false - do not
   * inspect the error stream.
   */
//  boolean _inspectStdError = false;

  public RuntimeExecutor() {}

  public String execute( String shellCommand, int maxWaitSecs )
  throws Exception
  {
    return execute( shellCommand, maxWaitSecs, 0 );
  }
  public String execute( String shellCommand, int maxWaitSecs, int okExitCode )
  throws Exception
  {
    return execute( shellCommand, maxWaitSecs, null, okExitCode );
  }
  public String execute( String shellCommand, int maxWaitSecs, File targetOutputFile )
  throws Exception
  {
   return execute( shellCommand, maxWaitSecs, targetOutputFile, 0 );
  }

  /**
   * Executes the submitted space-delimited shellCommand string - equivalent to the text contents of a
   * shell script.  Returns when maxWaitSecs has passed or until the script completes, whichever comes
   * first.  If maxWaitSecs is < 0, waits indefinitely until the script completes.  If targetOutputFile
   * is not null, prints command output to that File.  Returns a String containing any text output from
   * the command. If the RuntimeExecutor fails, or the called command fails, or the generated exit code
   * is not the submitted okExitCode, throws an Exception.
   *
   * @param shellCommand String
   * @param maxWaitSecs int
   * @param targetOutputFile File
   * @param okExitCode int
   * @return String
   * @throws Exception
   */
  public String execute( String shellCommand, int maxWaitSecs, File targetOutputFile, int okExitCode )
  throws Exception
  {
    FileOutputStream fos = null;
    try
    {
      if( targetOutputFile != null )
        fos = new FileOutputStream( targetOutputFile );

      // Execute the shell command
      Process proc = Runtime.getRuntime().exec( shellCommand );

      // Start gobbling any output
      StreamDigester errorDigester = new StreamDigester( proc.getErrorStream() );
      StreamDigester outputDigester = new StreamDigester( proc.getInputStream(), fos );

      errorDigester.start();
      outputDigester.start();

      // Wait for results
      int exitVal = -2;
      long waitTime = 0;
      long start = System.currentTimeMillis();
      while( exitVal < 0 && waitTime < maxWaitSecs )
      {
        try
        {
          // NOTE: We do not use proc.waitFor(), because waitFor() will potentially wait forever
          exitVal = proc.exitValue();
        }
        catch( IllegalThreadStateException itse )
        {
          // Process has not yet exited
          Thread.sleep( 50 );
        }
        finally
        {
          waitTime = ( (System.currentTimeMillis()-start) / 1000 );
        }
      }

      if( exitVal != -2 && exitVal != okExitCode )
        throw new Exception( shellCommand+"\n"+errorDigester.getMessage() );

      String ret = null;
      if( exitVal == -2 )
      {
        ret = "Command not completed ["+maxWaitSecs+"-second timeout exceeded]";
      }
      else
      {
        String digesterMsg = outputDigester.getMessage();
        ret = ( digesterMsg != null ) ?
                digesterMsg :
                "Command completed [exit value "+exitVal+"]";
      }

      return ret;
    }
    finally
    {
      if( fos != null )
      {
        fos.flush();
        fos.close();
      }
    }
  }

  ///////////////////////////// INNER CLASSES /////////////////////////////
  private class StreamDigester extends Thread
  {
    private InputStream _is;
    private OutputStream _os;

    private StringBuffer _msgBuffer = new StringBuffer();

    public StreamDigester( InputStream is )
    {
      this( is, null );
    }
    public StreamDigester( InputStream is, OutputStream redirect )
    {
      _is = is;
      _os = redirect;
    }

    public String getMessage()
    {
      return ( _msgBuffer.length() > 0 ) ?
               _msgBuffer.toString() : null;
    }

    public void run()
    {
      PrintWriter pw = null;
      try
      {
        if( _os != null )
          pw = new PrintWriter( _os );

        InputStreamReader isr = new InputStreamReader( _is );
        BufferedReader br = new BufferedReader(isr);
        String line = null;
        while ( (line = br.readLine()) != null)
        {
          if( pw != null )
            pw.println( line );

          _msgBuffer.append( line + System.getProperty("line.separator") );
        }
      }
      catch( IOException ioe )
      {
        _log.severe( "RuntimeExecutor.StreamDigester: "+ioe.getMessage() );
        ioe.printStackTrace();
      }
      finally
      {
        if( pw != null )
          pw.flush();
      }
    }
  }
  /////////////////////////// END INNER CLASSES ///////////////////////////
}


