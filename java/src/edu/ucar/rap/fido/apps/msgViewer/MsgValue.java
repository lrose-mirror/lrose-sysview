// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgValue
//
//  $Id: MsgValue.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

/**
 *  This class holds a message value, for a JTable cell.
 */
public class MsgValue
{
  /**  The actual value in the message. */
  private Object value;

  /**
   *  Create a new MsgValue instance.
   */
  public MsgValue( Object value )
  {
    this.value = value;
  }

  /**
   *  Get the value.
   */
  public Object getValue()
  {
    return value;
  }

  /**
   *  Set the value.
   */
  public void setValue( Object value )
  {
    this.value = value;
  }

  /**
   *  Get a string representation of the MsgValue.
   */
  public String toString()
  {
    String str = "MsgValue: (" + value.getClass().getName() + ") = " + value;
    return str;
  }
}


