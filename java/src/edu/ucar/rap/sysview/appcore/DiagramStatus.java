// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DiagramStatus
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.io.IOException;
import java.util.Date;
import java.util.Enumeration;
import java.util.Vector;
import java.util.Hashtable;
import java.util.logging.*;
import edu.ucar.rap.sysview.extensions.*;

/**
 * DiagramStatus is a derived class for handling status and priority for
 * DiagramObjects. This class implements the abstract behavior of the
 * SysViewStatus class to provide Diagram-specific behavior.
 *
 * @version     1.0 25 Jan 2001
 * @author      Arnaud Dumont
 */
public class DiagramStatus extends SysViewStatus {

  /**
   * Diagram whose status this object represents
   */
  private DiagramObject _diagram;
  private Hashtable queryStrategiesToHostMap = new Hashtable();
  private static Logger _logger = Logger.getLogger(DiagramStatus.class.getName());

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Default no-args constructor should never be called.
   */
  private DiagramStatus() {}

  /**
   * Constructor which sets the diagram to which this status refers
   */
  public DiagramStatus(DiagramObject diagram) {
    this._diagram = diagram;
  }

  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Sets the object's status to enabled or disabled, depending on the value of
   * the boolean argument. Also descends the object tree, resetting all children
   * of this diagram.
   *
   * @param  state  a boolean value where:
   *         true sets the object's status to STATUS_DOWN (default)
   *         false sets the object's status to STATUS_DISABLED
   */
  public void setEnabled(boolean state) {
    _graphicStatus = (state)?STATUS_DOWN:STATUS_DISABLED;
    // Loop through all children of this diagram and disable them
    Enumeration child_enum = _diagram.getChildren();
    while (child_enum.hasMoreElements()) {
      SysViewObject obj = (SysViewObject)child_enum.nextElement();
      obj.setEnabled(state);
    }
  }

  /**
   * Gets the status of this SysViewStatus used to determine the status of its
   * parent diagram. In the case of DiagramStatus, this is simply the graphic
   * status.
   *
   * @return  the int value of the object's status, one of the following:
   * @see edu.ucar.rap.sysview.appcore.SysViewStatus#STATUS_OK
   * @see edu.ucar.rap.sysview.appcore.SysViewStatus#STATUS_IMPAIRED
   * @see edu.ucar.rap.sysview.appcore.SysViewStatus#STATUS_DISABLED
   * @see edu.ucar.rap.sysview.appcore.SysViewStatus#STATUS_DOWN
   */
  public int getDiagramStatus() {
    return _graphicStatus;
  }

  public void queryStatus() {

    // Loop through all children of this diagram and call updateStatus() on
    // each diagram to force it to update its children
    Enumeration child_enum = _diagram.getChildren();
    while (child_enum.hasMoreElements()) {
      Object obj = child_enum.nextElement();
      if (obj instanceof DiagramObject) {
        ((DiagramObject)obj).updateStatus();
      }
    }

    // Build the queryStrategiesToHostMap
    child_enum = _diagram.getChildren();
    Vector configInfos = new Vector();
    while (child_enum.hasMoreElements()) {
      Object obj = child_enum.nextElement();
      if ((obj instanceof MonitoredObject)  && !(obj instanceof DiagramObject) ) {
        // If the object is disabled, don't waste time getting its
        // current status.
        if (!((MonitoredObject)obj).isEnabled())
            continue;

        QueryStrategy strategy = ((MonitoredObject)obj).getQueryStrategy();
        Class queryType = strategy.getClass();
        Vector hosts = (Vector)queryStrategiesToHostMap.get( queryType );
        if( hosts == null )
        {
          hosts = new Vector();
          queryStrategiesToHostMap.put( queryType, hosts );
        }
        hosts.addElement( ((MonitoredObject)obj).getHost() );
        configInfos.addElement( ((MonitoredObject)obj).getConfigurableInfo() );
      }
    }

    Hashtable statusMap = new Hashtable();

    // Gather all the configurable infos in previous loop
    // Now have Vector of TreeMaps
    // Pass this to executeQuery, below

    // Call executeQuery once for each type of QueryStrategy
    Vector statusInfoList = null;
    Enumeration strategyEnum = queryStrategiesToHostMap.keys();
    while( strategyEnum.hasMoreElements() )
    {
      try
      {
        Class strategyType = (Class) strategyEnum.nextElement();
        java.lang.reflect.Method m = strategyType.getMethod( "executeQuery", new Class[] { Vector.class, Vector.class } );
        statusInfoList = (Vector) m.invoke( strategyType,
                         new Object[] { queryStrategiesToHostMap.get( strategyType ), configInfos } );
        statusMap.put( strategyType, statusInfoList );

      }
      catch( Throwable t )
      {
        _logger.log(Level.WARNING, "DiagramStatus.queryStatus: can't execute query : ", t );
      }
    }

    // Now that we have done all of the queries, we can update...
    child_enum = _diagram.getChildren();
    while (child_enum.hasMoreElements()) {
      Object obj = child_enum.nextElement();
      if (obj instanceof MonitoredObject && ! ( obj instanceof DiagramObject ) )
      {
        QueryStrategy strategy = ((MonitoredObject)obj).getQueryStrategy();
        ((MonitoredObject)obj).updateStatus( (Vector)statusMap.get( strategy.getClass() ) );
      }
    }

    // Set this diagram's status
    updateStatus(null);

    _diagram.setLastQueryTime(new Date());
    _diagram.updateImage();
  }

  /**
   * Sets the status based on the states of this diagram's children
   *
   * @param  info  a null Object
   */
  public void updateStatus(Vector unused)
  {
    // If this diagram is disabled, there is no need to update its status
    if (!isEnabled()) {
      return;
    }

    // Start off with the diagram in an OK state
    _graphicStatus = STATUS_OK;

    // Loop over all children and adjust the diagram status as necessary
    Enumeration child_enum = _diagram.getChildren();
    SysViewObject object;
    int priority;
    int status;
    childLoop: while (child_enum.hasMoreElements()) {
      object = (SysViewObject)child_enum.nextElement();
      priority = object.getPriority();
      // If the object has no priority, it is stateless. Continue
      if (priority == PRIORITY_NONE) {
        continue;
      }
      status = object.getDiagramStatus();
      // If the object's status is OK or disabled, continue
      if (status == STATUS_OK || status == STATUS_DISABLED) {
        continue;
      }
      // Otherwise, check the child's priority and status
      // and degrade the diagram's status as necessary
      switch (priority) {
        case PRIORITY_LOW:
//           if (status == STATUS_DOWN) {
//             _graphicStatus = STATUS_IMPAIRED;
//           }
          break;

        case PRIORITY_MEDIUM:
          if (status == STATUS_IMPAIRED ||
              status == STATUS_DOWN) {
            _graphicStatus = STATUS_IMPAIRED;
          }
          break;

        case PRIORITY_HIGH:
          if (status == STATUS_IMPAIRED) {
            _graphicStatus = STATUS_IMPAIRED;
          } else if (status == STATUS_DOWN) {
            _graphicStatus = STATUS_DOWN;
            break childLoop;
          }
          break;

        case PRIORITY_EXTREME :
          if (status == STATUS_IMPAIRED ||
              status == STATUS_DOWN) {
            _graphicStatus = STATUS_DOWN;
            break childLoop;
          }
          break;

        default:
          _logger.warning("DiagramStatus.updateStatus: unknown priority : " + priority);

      }
    }
  }

  /**
   * See: updateStatus()
   */
  protected void setGraphicStatus()
  {
  }
}






