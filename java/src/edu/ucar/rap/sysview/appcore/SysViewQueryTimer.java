// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewQueryTimer
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

//import java.util.logging.*;

/**
 * Class implementing a timer which regularly queries the data
 * mapper and the process mapper and updates the given SysViewDiagram
 * object with the current information.
 *
 * @author Nancy Rehak
 */

public class SysViewQueryTimer extends Thread
{
  /**
   * The logger for the class
   */

 // private static Logger _logger = Logger.getLogger(SysViewQueryTimer.class.getName());


  /**
   * Length of time (in msecs) to sleep between mapper queries.
   */

  private long _sleepMsecs;

  /**
   * Flag indicating if the timer is currently running.
   */

  //private boolean _running = false;

  /**
   * List of data sets and processes to update.
   */

  private SysViewDiagram _diagram;

  /**
   * Flag to indicate the thread should exit
   */

  private boolean _exit = false;

  /**
   * Creates the timer object.
   *
   * @param list          list of process and dataset objects to be
   *                        updated.
   * @param priority      priority for thread.
   * @param sleep_secs    number of seconds to sleep between mapper queries.
   */

  public SysViewQueryTimer(SysViewDiagram list,
                           int priority, long sleep_secs)
  {
    _diagram = list;


    //setPriority(priority);
    _sleepMsecs = sleep_secs * 1000;


  }


  /**
   * Tell the thread to exit
   */
  public void setExit(boolean flag) {
    _exit = flag;
  }

  /**
   * Method executed by the Java Virtual Machine to run this thread.
   */

  public void run()
  {
    while (true)
    {
      if (_exit) {
        return;
      }
      try
      {
        _diagram.queryMappers();
      } catch (Throwable t) {
        System.err.println("Caught exception in SysViewQueryTimer:"
                           + t.toString());
        t.printStackTrace();
      }
      if(_exit){
        return;
      }

      try
      {
        Thread.sleep(_sleepMsecs);
      }
      catch (InterruptedException e)
      {
        String msg = "Timer intrrupted";
        System.out.println(msg);
      //  _logger.log(Level.SEVERE,msg, e);
      }
    } // endwhile
  }


}


