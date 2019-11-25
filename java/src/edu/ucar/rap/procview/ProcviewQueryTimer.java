// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.util.Date;


/**************************************************************
 * Class implementing a timer which regularly queries the server
 * mapper and the process mapper and updates the given ProcviewDiagram
 * object with the current information.
 *
 * @author Nancy Rehak
 */

public class ProcviewQueryTimer implements Runnable
{
  /**
   * The thread used to implement the timer.
   */

  private Thread _thread;

  /**
   * Length of time (in msecs) to sleep between mapper queries.
   */

  private long _sleepMsecs;

  /**
   * Flag indicating if the timer is currently running.
   */

  private boolean _running = false;

  /**
   * List of servers and processes to update.
   */

  private ProcviewDiagram _diagram;

  /*************************
   * Creates the timer object.
   *
   * @param list          list of process and server objects to be
   *                        updated.
   * @param priority      priority for thread.
   * @param sleep_secs    number of seconds to sleep between mapper queries.
   */

  public ProcviewQueryTimer(ProcviewDiagram list,
                            int priority, long sleep_secs)
  {
    _diagram = list;

    _thread = new Thread(this);
    _thread.setPriority(priority);
    _sleepMsecs = sleep_secs * 1000;

    _thread.start();
  }


  /**************************
   * Method executed by the Java Virtual Machine to run this thread.
   */

  public void run()
  {
    while (true)
    {
      if (_running)
      {
        _diagram.queryMappers();

        _diagram.repaint();
	
      }

      try
      {
        Thread.sleep(_sleepMsecs);
      }
      catch (InterruptedException e)
      {
        System.out.println("Timer interrupted");
      }
    } // endwhile
  }


  /***************************
   * Stops execution of this thread in a way that the thread can be
   * restarted.
   */

  public void stop()
  {
     _running = false;
  }


  /****************************
   * Starts execution of the thread.
   */

  public void start()
  {
    _running = true;
  }

}  // end of class ProcviewQueryTimer
