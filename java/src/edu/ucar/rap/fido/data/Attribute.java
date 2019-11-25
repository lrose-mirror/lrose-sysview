// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

/**
 *  This class represents an attribute for a data set or a variable.  An
 *  attribute is just a name value pair.
 */
public class Attribute implements java.io.Serializable
{

  /**
   *  The attribute name.
   */
  private String name;

  /**
   *  The attribute value.
   */
  private Object value;

  /**
   *  Create a new Attribute instance.
   */
  public Attribute(String name, Object value)
  {
    this.name = name;
    this.value = value;
  }

  /**
   *  Create a new Attribute instance.
   */
  public Attribute(String name, String value)
  {
    this.name = name;
    this.value = value;
  }

  /**
   *  Get the attribute name.
   */
  public String getName()
  {
    return name;
  }

  /**
   *  Set the attribute name.
   */
  public void setName(String newName)
  {
    name = newName;
  }

  /**
   *  Set the attribute value.
   */
  public void setValue( Object newValue )
  {
    value = newValue;
  }

  /**
   *  Get the attribute value.
   */
  public Object getValue()
  {
    return value;
  }

}


