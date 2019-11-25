// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * MonitoredObject
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.*;
import edu.ucar.rap.sysview.extensions.IMapInfoConst;

public abstract class MonitoredObject extends SysViewObject implements IMapInfoConst
{

  private static Logger _logger =
    Logger.getLogger(MonitoredObject.class.getName());

  protected QueryStrategy strategy = null;

  protected TreeMap configurableInfo = new TreeMap();

  /**
   * The object which holds all of the state information for this object.
   */
  protected SysViewStatus _status   = null;

  /**
   * Link to additional information, added to the web dump
   */
  protected String _infoLink = new String("");

  public MonitoredObject(DiagramObject parent, int location_x, int location_y)
  {
    super(parent, location_x, location_y);
    if( ! ( this instanceof DiagramObject ))
    {
      setQueryStrategy();
    }
  }

  public String getHost()
  {
    return null;
  }

  private void setQueryStrategy()
  {
    if( this instanceof ProcessObject )
    {
      strategy = new ProcMapQueryStrategy();
    }
    if( this instanceof DatasetObject )
    {
      strategy = new DataMapQueryStrategy();
    }
  }

  public QueryStrategy getQueryStrategy()
  {
    return strategy;
  }

  public TreeMap getConfigurableInfo()
  {
    return configurableInfo;
  }

  protected void addConfigurableInfo( String key, Object value )
  {
    configurableInfo.put( key, value );
  }

  public void setEnabled(boolean state)
  {
    _status.setEnabled(state);
  }

  public int getStatus()
  {
    return(_status.getStatus());
  }

  public void updateStatus(Vector statusInfo)
  {
    _status.updateStatus(statusInfo);
  }

  public boolean isEnabled()
  {
    return _status.isEnabled();
  }

  public String getRawStatusString()
  {
    return _status.getRawStatusString();
  }

  public String getStatusString()
  {
    return _status.getStatusString();
  }

  public Color getStatusColor()
  {
    return _status.getStatusColor();
  }

  public int getDiagramStatus()
  {
    return(_status.getDiagramStatus());
  }

  public void setPriority(String priority) throws InvalidPriorityException
  {
    _status.setPriority( priority );
    configurableInfo.put( KEY_PRIORITY, _status.getPriorityString() );
  }

  public TreeMap getStatusInfo()
  {
    return _status.getStatusInfo();
  }

  public void setStatusInfo( TreeMap info )
  {
    _status.setStatusInfo( info );
  }

  public int getPriority()
  {
      return _status.getPriority();
  }

  public void setPriority(int priority)
  {
      try {
        _status.setPriority(priority);
        configurableInfo.put( KEY_PRIORITY, _status.getPriorityString() );
      } catch (InvalidPriorityException e) {
        _logger.log(Level.WARNING, "MonitoredObject.setPriority Invalid Priority assignment: " + priority, e);
      }
  }

  public String getPriorityString()
  {
      return(_status.getPriorityString());
  }

  /**
   * Set the informational hyperlink which appears when this diagram is
   * dumped to the web.
   *
   * @param infoLink  a String url to use or an empty string to clear
   */
  public void setInfoLink(String infoLink) {
    if (infoLink == null) {
      _infoLink = new String("");
    } else {
      _infoLink = infoLink;
    }
  }

  /**
   * Get the informational hyperlink which appears when this diagram is
   * dumped to the web.
   *
   * @return the string representing a url (may be relative) or an empty string
   */
  public String getInfoLink() {
    return _infoLink;
  }
}






