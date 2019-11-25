// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

/**
 *  This class represents a dimension for a data set or variable.
 */
public class Dimension implements java.io.Serializable
{
  /** This hack will hopefully clear up the serialization problems with this class. */
  static final long serialVersionUID = -8658179831994319068L;

  public static final int DIM_LEN_UNLIMITED = -1;
  public static final int DIM_LEN_VARIABLE = -2;

  /**
   *  The dimension name.
   */
  private String name;

  /**
   *  The dimension length.
   */
  private int length;

  /**
   *  Create a new Dimension instance, of length 0.
   */
  public Dimension(String name)
  {
    this.name = name;
    length = 0;
  }

  /**
   *   Create a new Dimension instance.
   */
  public Dimension(String name, int length)
  {
    this.name = name;
    this.length = length;
  }

  /** Get a string representation of the dimension. */
  public String toString()
  {
    String lenStr = "" + length;
    if( length == DIM_LEN_UNLIMITED ) lenStr = "UNLIMITED";
    if( length == DIM_LEN_VARIABLE ) lenStr = "VARIABLE";
    return name + ": " + lenStr;
  }

  /**
   *  Get the dimension name.
   */
  public String getName()
  {
    return name;
  }

  /**
   *  Set the dimension name.
   */
  public void setName(String newName)
  {
    name = newName;
  }

  /**
   *  Set the dimension length.
   */
  public void setLength(int newLength)
  {
    length = newLength;
  }

  /**
   *  Get the dimension length.
   */
  public int getLength()
  {
    return length;
  }
}


