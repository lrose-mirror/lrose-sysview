// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:51:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.Severity.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Severity constants for logging.

package edu.ucar.rap.util.log;

public final class Severity
{
  private Severity() {}

  public final static int FATAL = 0;
  public final static int ERROR = 1;
  public final static int WARNING = 2;
  public final static int INFO = 3;
  public final static int DEBUG = 4;
  public final static int VERBOSE_DEBUG = 5;
  public final static int TEST = 6;

  public static String asText( int in )
  {
    String rc = null;
    switch( in )
    {
    case FATAL:
      rc = "FATAL:";
      break;
    case ERROR:
      rc = "ERROR:";
      break;
    case WARNING:
      rc = "WARNING:";
      break;
    case INFO:
      rc = "INFO:";
      break;
    case DEBUG:
      rc = "DEBUG:";
      break;
    case VERBOSE_DEBUG:
      rc = "VERBOSE_DEBUG:";
      break;
   case TEST:
      rc = "TEST:";
      break;
    }
    return rc;
  }

  public static int asInt( String in )
  {
    int rc = INFO;
    String logLevel = in.trim().toUpperCase();
    if( logLevel.indexOf( "FATAL" ) != -1 )
    {
      rc = FATAL;
    }
    else if( logLevel.indexOf( "ERROR" ) != -1 )
    {
      rc = ERROR;
    }
    else if( logLevel.indexOf( "WARNING" ) != -1 )
    {
      rc = WARNING;
    }
    else if( logLevel.indexOf( "INFO" ) != -1 )
    {
      rc = INFO;
    }
    else if(( logLevel.indexOf( "DEBUG" ) != -1 ) && ( logLevel.indexOf( "VERBOSE" ) == -1 ))
    {
      rc = DEBUG;
    }
    else if( logLevel.indexOf( "VERBOSE" ) != -1 )
    {
      rc = VERBOSE_DEBUG;
    }
    else if( logLevel.indexOf( "TEST" ) != -1 )
    {
      rc = TEST;
    }
    return rc;

  }
}


