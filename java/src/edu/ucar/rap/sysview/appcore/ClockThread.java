// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ClockThread
 *
 * Version 1.0 
 *
 * 10 Jan 2001
 *
 */

package edu.ucar.rap.sysview.appcore;
import edu.ucar.rap.sysview.params.Parameters;

import java.lang.*;
import java.lang.reflect.*;

import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.Vector;

/**
 * ClockThread is a Thread class which sleeps between repeated executions of
 * methods on a specified object. The timing of executions should not be 
 * impacted by the load on the machine. Execution time should be accurate to 
 * within 1 second.
 *
 * @version     1.0 10 Jan 2001
 * @author      Arnaud Dumont
 */
public class ClockThread extends Thread {

  private Object _target;
  private Object[] _args = null;
  private String _methodName;
  private Method _method;
  private Vector _execTimes;
  private static int SECOND = 1000;        // milliseconds per second
  private static int MINUTE = SECOND * 60; // milliseconds per minute
  private static int HOUR   = MINUTE * 60; // milliseconds per hour
  private static int DAY    = HOUR * 24;   // milliseconds per hour
  private boolean _done = false;

  /**
   * Creates a new ClockThread with the given properties. This thread is not
   * actually enabled until its run() method is invoked.
   * @param  target      the Object who's method will be invoked
   * @param  methodName  the String name of the method to be invoked
   * @param  args        the Object containing the arguments to the method
   * @param  execTimes   the Vector of milliseconds past the hour at which 
   *                     to execute the method
   */
  public ClockThread (Object target, String methodName, Object args,
                      Vector execTimes) {
    super();
    _target = target;
    _methodName = methodName;
    _execTimes = new Vector();

    // Verify and set the target Object, Method, and args.
    if (_target == null) {
      return;
    }

    Class targetClass = _target.getClass(); 
    Class[] argClasses = new Class[0];

    if(args != null) {
      int argNum = Array.getLength(args);
      _args      = new Object[argNum];
      argClasses = new Class[argNum];
      for (int i = 0; i < argNum; i++) {
        _args[i] = Array.get(args,i);
        argClasses[i] = _args[i].getClass();
      } 
    }

    try {
      _method = targetClass.getMethod(_methodName, argClasses);
    }
    catch (NoSuchMethodException e) {
      System.err.println("Error finding method: " + _methodName + e);
      return;
    }

    // Sort the execution times chronologically.
    Enumeration times = execTimes.elements();
    int i, raw, sorted;
    while (times.hasMoreElements()) {
      raw = ((Integer) times.nextElement()).intValue() * MINUTE;
      for (i = 0; i < _execTimes.size(); i++) {
        sorted = ((Integer) _execTimes.elementAt(i)).intValue();
        if (raw < sorted) {
          _execTimes.insertElementAt(new Integer(raw), i);
          break;
        }
      }
      if (i == _execTimes.size()) {
        _execTimes.addElement(new Integer(raw));
      }
    }

  }

  /**
   * Starts the ClockThread.
   */
  public void run() {
    
    if (Parameters.getInstance().debug.getValue()) {
      System.err.println("Starting ClockThread, methodName: " + _methodName);
    }

    if (_target == null || _method == null) {
      return;
    }
        
    // initialize the next scheduled dump time
    
    long now = TimeManager.getTime();
    long nextTriggerTime = _getNextTriggerTime(now);

    // continuous loop
    
    while (true) {

      if (_done) {
	if (Parameters.getInstance().debug.getValue()) {
	  System.err.println("ClockThread done, run returning: " + _methodName);
	}
        return;
      }

      // get time now

      now = TimeManager.getTime();

      // have we passed the trigger time?
      
      if (now >= nextTriggerTime) {

        // register with procmap

        ProcmapReg.getInstance().autoRegister("Clock thread invoking method");

        // invoke the required method
        
        _invokeMethod();
	    
        // compute the next trigger time
	    
        nextTriggerTime = _getNextTriggerTime(nextTriggerTime);
	    
      } else {
        
	// System.err.println("XXXX Time to next trigger (secs): " +
	// (nextTriggerTime - now) / SECOND);
        
        ProcmapReg.getInstance().autoRegister("Zzzzzz ....");

        // sleep a second
        
        _sleep(SECOND);
          
      }
        
    } // while

  } // run

  /**
   * stop the thread
   */
  public void setDone() {
    if (Parameters.getInstance().debug.getValue()) {
      System.err.println("ClockThread setDone(), methodName: " + _methodName);
    }
    _done = true;
  }
        
  private void _invokeMethod() {

    if (Parameters.getInstance().debug.getValue()) {
      System.err.println("ClockThread invoking method: " + _methodName);
    }

    try {
      _method.invoke(_target, _args);
    } catch (IllegalAccessException e) {
      System.err.println("Error invoking: " + _methodName 
                         + " in ClockThread. " + e);
      e.printStackTrace();
    } catch (InvocationTargetException e) {
      System.err.println("Error invoking: " + _methodName 
                         + " in ClockThread. " + e + ": "
                         + e.getTargetException().getMessage());
      e.getTargetException().printStackTrace();
    }
  } // _invokeMethod()

  // get next time
  
  private long _getNextTriggerTime(long prevTriggerTime) {
    
    if (_execTimes.size() < 1) {
      System.err.println("ERROR - ClockThread._getNextTriggerTime");
      System.err.println("  Execution time array has zero length");
      return -1;
    }
    
    long now = TimeManager.getTime();
    // printTime("11 now in getNext: ", now);
    
    // check that at least a second between triggers
    
    if (now - prevTriggerTime < SECOND) {
      now += SECOND;
    }
    // printTime("22 now in getNext: ", now);

    long startThisHour = (now / HOUR) * HOUR;
    // printTime("22 startThisHour: ", startThisHour);
	
    long minDiff = DAY;
    long nextTrigger = startThisHour +
      ((Integer) _execTimes.elementAt(0)).intValue() + HOUR;
    // printTime("22 nextTrigger: ", nextTrigger);
    
    for (int i = 0; i < _execTimes.size(); i++) {
      long dtime = ((Integer) _execTimes.elementAt(i)).intValue();
      long ttime = startThisHour + dtime;
      if (ttime < now) {
        ttime += HOUR;
      }
      long diff = ttime - now;
      if (diff < minDiff) {
        nextTrigger = ttime;
        minDiff = diff;
      }
    }

    if (Parameters.getInstance().debug.getValue()) {
      System.err.print("ClockThread, method: " + _methodName);
      printTime(", next trigger time", nextTrigger);
    }

    return nextTrigger;
    
  } // _getNextTime

  ///////////////////////////////////
  // sleep method
  
  private void _sleep(int msecs) {
    
    Thread t = Thread.currentThread();
    try {
      t.sleep(msecs);
    } catch (InterruptedException e) {
    }
    
  }

  // time print
  
  private void printTime(String label, long ttime) {
    Calendar cal = Calendar.getInstance();
    cal.setTime(new Date(ttime));
    String dateStr = new
      String(NFormat.i4.format(cal.get(Calendar.YEAR)) +
             "/" +
             NFormat.i2.format(cal.get(Calendar.MONTH) + 1) +
             "/" + 
             NFormat.i2.format(cal.get(Calendar.DAY_OF_MONTH)));
    
    String timeStr = new
      String(NFormat.i2.format(cal.get(Calendar.HOUR_OF_DAY)) +
             ":" +
             NFormat.i2.format(cal.get(Calendar.MINUTE)) +
             ":" + 
             NFormat.i2.format(cal.get(Calendar.SECOND)));
    System.err.println(label + ": " + dateStr + " " + timeStr);
  }
    
}






