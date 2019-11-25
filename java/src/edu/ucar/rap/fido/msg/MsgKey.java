// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:19 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgKey
//
//  $Id: MsgKey.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

/**
 *  This class represents keys in FIDO messages.
 */
public class MsgKey implements FIDOMsgConst, IMsgStringValue
{
  /** The message key. */
  private String key;

  public final static MsgKey COMMAND         = new MsgKey( KEY_COMMAND );
  public final static MsgKey ID              = new MsgKey( KEY_ID );
  public final static MsgKey CLIENT_NAME     = new MsgKey( KEY_CLIENT_NAME );
  public final static MsgKey DATA_TYPE       = new MsgKey( KEY_DATA_TYPE );
  public final static MsgKey DATA_CLASS      = new MsgKey( KEY_DATA_CLASS );
  public final static MsgKey DATA            = new MsgKey( KEY_DATA );
  public final static MsgKey FILE_NAME       = new MsgKey( KEY_FILE_NAME );
  public final static MsgKey FILE_DATA       = new MsgKey( KEY_FILE_DATA );
  public final static MsgKey FILE_FORMAT     = new MsgKey( KEY_FILE_FORMAT );
  public final static MsgKey CONSTRAINTS     = new MsgKey( KEY_CONSTRAINTS );
  public final static MsgKey DECORATORS      = new MsgKey( KEY_DECORATOR );
  public final static MsgKey LOG_LEVEL       = new MsgKey( KEY_LOG_LEVEL );
  public final static MsgKey FIDO_ERROR      = new MsgKey( KEY_FIDO_ERROR );
  public final static MsgKey DIR_NAME        = new MsgKey( KEY_DIR_NAME );
  public final static MsgKey DIR_LIST        = new MsgKey( KEY_DIR_LIST );
  public final static MsgKey FILENAME_FILTER = new MsgKey( KEY_FILENAME_FILTER );
  public final static MsgKey HOSTNAME        = new MsgKey( KEY_HOSTNAME );
  public final static MsgKey SITE_TYPE       = new MsgKey( KEY_SITE_TYPE );
  public final static MsgKey DB_DATATYPE     = new MsgKey( KEY_DB_DATATYPE );
  public final static MsgKey SUB_MSG         = new MsgKey( KEY_SUB_MSG );
  public final static MsgKey DATERANGE       = new MsgKey( KEY_DATERANGE );
  public final static MsgKey DATA_SOURCE     = new MsgKey( KEY_DATA_SOURCE );
  public final static MsgKey FIELDS          = new MsgKey( KEY_DATA_FIELDS );
  public final static MsgKey USER_DATA       = new MsgKey( KEY_USER_DATA );
  public final static MsgKey ALERT_UPDATE    = new MsgKey( KEY_ALERT_UPDATE );

  /**
   *   Create a new MsgKey instance.
   */
  public MsgKey( String key )
  {
    this.key = key;
  }

  /**
   *  Set the key.
   *  Do not use this method, the instances should be immutable.
   *
   *  @deprecated
   */
  public void setKey( String newKey )
  {
    this.key = newKey;
  }

  /**
   *  Get the key.
   */
  public String getKey()
  {
    return key;
  }

  /**
   *  Get a string representation of this message key.
   */
  public String toString()
  {
    return key;
  }

  /**
   *  Check to see if this MsgKey is equal to another.
   */
  public boolean equals( Object obj )
  {
    if( obj instanceof MsgKey )
    {
      return ((MsgKey)obj).key.equals( key );
    }
    return false;
  }

  /**
   *  Get a MsgKey from the key name.
   */
  public static MsgKey getMsgKey( String key )
  {
    MsgKey msgKey = null;
    if( key.equals( KEY_COMMAND ) )
    {
      msgKey = COMMAND;
    }
    else if( key.equals( KEY_ID ) )
    {
      msgKey = ID;
    }
    else if( key.equals( KEY_CLIENT_NAME ) )
    {
      msgKey = CLIENT_NAME;
    }
    else if( key.equals( KEY_DATA_TYPE ) )
    {
      msgKey = DATA_TYPE;
    }
    else if( key.equals( KEY_DATA_CLASS ) )
    {
      msgKey = DATA_CLASS;
    }
    else if( key.equals( KEY_DATA ) )
    {
      msgKey = DATA;
    }
    else if( key.equals( KEY_FILE_NAME ) )
    {
      msgKey = FILE_NAME;
    }
    else if( key.equals( KEY_FILE_DATA ) )
    {
      msgKey = FILE_DATA;
    }
    else if( key.equals( KEY_FILE_FORMAT ) )
    {
      msgKey = FILE_FORMAT;
    }
    else if( key.equals( KEY_CONSTRAINTS ) )
    {
      msgKey = CONSTRAINTS;
    }
    else if( key.equals( KEY_DECORATOR ) )
    {
      msgKey = DECORATORS;
    }
    else if( key.equals( KEY_LOG_LEVEL ) )
    {
      msgKey = LOG_LEVEL;
    }
    else if( key.equals( KEY_FIDO_ERROR ) )
    {
      msgKey = FIDO_ERROR;
    }
    else if( key.equals( KEY_DIR_NAME ) )
    {
      msgKey = DIR_NAME;
    }
    else if( key.equals( KEY_DIR_LIST ) )
    {
      msgKey = DIR_LIST;
    }
    else if( key.equals( KEY_FILENAME_FILTER ) )
    {
      msgKey = FILENAME_FILTER;
    }
    else if( key.equals( KEY_HOSTNAME ) )
    {
      msgKey = HOSTNAME;
    }
    else if( key.equals( KEY_SITE_TYPE ) )
    {
      msgKey = SITE_TYPE;
    }
    else if( key.equals( KEY_DB_DATATYPE ) )
    {
      msgKey = DB_DATATYPE;
    }
    else if( key.equals( KEY_SUB_MSG ) )
    {
      msgKey = SUB_MSG;
    }
    else if( key.equals( KEY_DATERANGE ) )
    {
      msgKey = DATERANGE;
    }
    else if( key.equals( KEY_DATA_SOURCE ) )
    {
      msgKey = DATA_SOURCE;
    }
    else if( key.equals( KEY_DATA_FIELDS ) )
    {
      msgKey = FIELDS;
    }
    return msgKey;
  }
}


