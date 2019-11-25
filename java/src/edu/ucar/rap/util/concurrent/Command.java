// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.logging.Logger;
import java.util.*;

import edu.ucar.rap.util.log.LoggerUtils;
import edu.ucar.rap.util.log.RapLogLevel;
import edu.ucar.rap.util.time.DateUtil;

/**
 * A prioritized, cancellable Runnable
 *
 * @author margolis@ucar.edu
 * @version 1.0
 * @see edu.ucar.rap.util.concurrent.CommandExecutor
 * @see edu.ucar.rap.util.concurrent.CommandExecutorFactory
 */
public abstract class Command implements Runnable, Comparable
{
  private static final Logger _log = Logger.getLogger( Command.class.getName() );

  /**
   * Command priority: 1 is lowest, 3 is highest
   */
  public static final int LOW = 1;
  public static final int NORMAL = 2;
  public static final int HIGH = 3;

  /** Support for command's targets - who you will operate on */
  private List _targets = new ArrayList();

  private int _priority = NORMAL;

  /**
   * This flag indicates that an external actor requested to cancel this
   * command.  The "cancelled" state simply prevents _future_ execution of
   * the command; if the command is already running, setting this boolean
   * to 'true' does nothing.
   */
  private boolean _cancelled = false;

  public Command() {}

  public Command( List targets )
  {
    if( targets != null )
      _targets = targets;
  }

  /** Provide your own type safe addXYZTarget methods */
  protected void addTarget( Object target )
  {
    if( target != null )
      _targets.add( target );
  }

  /** Do NOT call this directly, and matter of fact, do NOT call run either.
   *  Use a CommandExecutor instead to queue up commands into a single
   *  threaded model.  OK to throw, since caught in run(), but you may want
   *  to catch and print out a better diagnostic ;-)
   */
  public abstract void execute();

  protected List getTargets()
  {
    return Collections.unmodifiableList( _targets );
  }

  /**
   * This flag indicates that an external actor requested to cancel this
   * command.  The "cancelled" state simply prevents _future_ execution of
   * the command; if the command is already running, setting this boolean
   * to 'true' does nothing.
   */
  public void cancel()
  {
    _cancelled = true;
  }

  /**
   * This flag indicates that an external actor requested to cancel this
   * command.  The "cancelled" state simply prevents _future_ execution of
   * the command.
   */
  public boolean isCancelled()
  {
    return _cancelled;
  }

  public int getPriority()
  {
    return _priority;
  }

  public void setPriority( int p )
  {
    if( p < LOW )
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "Priority '"+p+"' is less than the lowest priority '"+LOW+"'; " +
                                           "setting priority to '"+LOW+"'" );
      p = LOW;
    }

    else if( p > HIGH )
    {
      _log.log( RapLogLevel.DVLPR_WARNING, "Priority '"+p+"' is greater than the highest priority '"+HIGH+"'; " +
                                           "setting priority to '"+HIGH+"'" );
      p = HIGH;
    }

    _priority = p;
  }

  /** Provide your own type safe removeXYZTarget methods */
  protected boolean removeTarget( Object target )
  {
    if( target != null )
      return _targets.remove( target );

    return false;
  }

  /** Provide your own type safe addXYZTarget methods */
  public void removeAllTargets()
  {
    _targets.clear();
  }

  /**
   * Do NOT call this directly, and matter of fact, do NOT call execute either.
   * Use a CommandExecutor instead to queue up commands into a single
   * threaded model.  LEAVE this final, otherwise LOTS of things (like threads
   * and commands) will BREAK!!!
   */
  public final void run()
  {
    try
    {
      if( !isCancelled() )
        execute();
    }
    catch( Exception exc )
    {
      if( exc instanceof InterruptedException )
      {
        _log.warning( "Command "+getClass().getName()+" interrupted at "+
                      DateUtil.formatDate(System.currentTimeMillis()) );
      }
      else
      {
        LoggerUtils.logStackTrace( _log, new Exception("Command "+getClass().getName()+" failed to run: "+exc.getMessage()) );
      }
    }
  }

  public int compareTo(Object o)
  {
    if( !(o instanceof Command) )
      return 0;

    Command other = (Command) o;

    if( getPriority() < other.getPriority() )
      return -1;
    else if( getPriority() > other.getPriority() )
      return 1;
    else
      return 0;
  }
}


