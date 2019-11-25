// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ServerSettingsConst
//
//  $Id: IServerSettingsConst.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

/**
 *  This interface defines the constant server setting names.
 */
public interface IServerSettingsConst
{
  /** The pollmeister sleep time for database polls. */
  static final String POLLMEISTER_SLEEP_TIME_DB_NAME      = "pollmeister-sleep-time-db";
  static final String POLLMEISTER_SLEEP_TIME_DB_DEFAULT   = "10";

  /** The pollmeister sleep time for file polls. */
  static final String POLLMEISTER_SLEEP_TIME_FILE_NAME    = "pollmeister-sleep-time-file";
  static final String POLLMEISTER_SLEEP_TIME_FILE_DEFAULT = "60";

  /** The minimum number of pollmeister threads. */
  static final String POLLMEISTER_MIN_THREADS_NAME        = "pollmeister-min-threads";
  static final String POLLMEISTER_MIN_THREADS_DEFAULT     = "1";

  /** The maximum number of pollmeister threads. */
  static final String POLLMEISTER_MAX_THREADS_NAME        = "pollmeister-max-threads";
  static final String POLLMEISTER_MAX_THREADS_DEFAULT     = "5";

  /** The minimum number of message threads. */
  static final String MESSAGES_MIN_THREADS_NAME           = "messages-min-threads";
  static final String MESSAGES_MIN_THREADS_DEFAULT        = "1";

  /** The maximum number of message threads. */
  static final String MESSAGES_MAX_THREADS_NAME           = "messages-max-threads";
  static final String MESSAGES_MAX_THREADS_DEFAULT        = "20";
}


