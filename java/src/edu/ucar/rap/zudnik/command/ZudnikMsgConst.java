// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.command;

/**
 * This class has the constants values related to Zudnik messaging
 *
 *
 * @author David Hahn
 * @date Wed Aug 15 11:30:24 MDT 2001
 * @version $Id: ZudnikMsgConst.java,v 1.5 2012/09/25 16:51:57 gaydos Exp $
 */
public class ZudnikMsgConst
{
  /** Zudnik PassThroughCommand constant */
  public static final String COMMAND_PASS_THROUGH      = "edu.ucar.rap.zudnik.command.PassThroughHandler";
  /** Zudnik CheckMonitorCommand constant */
  public static final String COMMAND_CHECK_MONITOR     = "edu.ucar.rap.zudnik.command.CheckMonitorHandler";
  /** Zudnik CriticalTimeCommand constant */
  public static final String COMMAND_GET_CRITICAL_TIME = "edu.ucar.rap.zudnik.command.CriticalTimeHandler";

  /** Zudnik Monitor messaging key */
  public static final String KEY_MONITOR            = "monitor";
  /** Zudnik critical file name messaging key */
  public static final String KEY_CRITICAL_FILE_NAME = "critical_file_name";
  /** Zudnik critical time messaging key */
  public static final String KEY_CRITICAL_TIME      = "critical_time";

  /** The unique ID for messages; gets incremented in method ZudnikMsgConst.getUniqueID */
  protected static int uniqueID = 0;


  /**
   * Create a unique id by incrementing uniqueID
   *
   * @return A unique id
   */
  public static final String getUniqueID()
  {
    return "" + uniqueID++;
  }
}


