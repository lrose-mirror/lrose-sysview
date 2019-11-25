// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Variable
//
//  $Id: Variable.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import java.io.Serializable;
import java.util.*;

/**
 *  This class represents a variable in a data set.
 */
public class Variable implements IDataConst, java.io.Serializable
{
  /**
   *  The variable name.
   */
  protected String name;

  /**
   *  The variable dimensions
   */
  protected Dimension [] dimensions;

  /**
   *  The data class type.  This is the class of the underlying primitive data type
   */
  protected Class type;

  /**
   *  The data.
   */
  protected Object data;

  /**
   *  The variable attributes.
   */
  protected HashMap attributes = new HashMap();

  /**
   *   Create a new Variable instance.
   */
  public Variable( String name, Dimension[] dims )
  {
    this.name = name;
    dimensions = dims;
  }

  /**
   * Create a new Variable instance, with a single dimension.
   * @param name String The variable name.
   * @param dim Dimension The dimension.
   */
  public Variable( String name, Dimension dim )
  {
    Dimension[] tempDims = { dim };
    this.name = name;
    dimensions = tempDims;
  }

  /**
   * Create a new Variable instance, with a single dimension.
   * @param name String The variable name.
   * @param dim Dimension The dimension.
   * @param data Serializable The data.
   */
  public Variable( String name, Dimension dim, Serializable data )
  {
    Dimension[] tempDims = { dim };
    dimensions = tempDims;
    this.name = name;
    dimensions = tempDims;
    this.data = data;
  }

  /**
   * Create a new Variable instance, with multiple dimensions.
   * @param name String The variable name.
   * @param dims Dimension[] The dimensions.
   * @param data Serializable The data.
   */
  public Variable( String name, Dimension[] dims, Serializable data )
  {
    this.name = name;
    dimensions = dims;
    this.data = data;
  }

  public String toString()
  {
    return getName();
  }

  /**
   *  Get the variable name.
   */
  public String getName()
  {
    return name;
  }

  /**
   *  Set the variable name.
   */
  public void setName( String newName )
  {
    name = newName;
  }

  /**
   *  set the data
   */
  public void setData( Serializable data )
  {
    this.data = data;
  }

  /**
   * set the dimensions
   */
  public void setDimensions( Dimension[] dims )
  {
    dimensions = dims;
  }

  /**
   *  Get the data.
   */
  public Object getData()
  {
    return data;
  }

  /**
   *  Get the class of the data.  Calls data.getClass() to get the class.
   *
   * @return Class
   */
  public Class getDataClass()
  {
    if( data != null )
    {
      return data.getClass();
    }
    return null;
  }

  /**
   *  Get the data type.
   * @return Class
   */
//  public Class getDataType()
//  {
//    return type;
//  }

//  public void setDataType( Class dataType )
//  {
//    type = dataType;
//  }

  /**
   *  Get the dimensions.
   */
  public Dimension [] getDimensions()
  {
    return dimensions;
  }

  /**
   *  Set an attribute for this variable.
   */
  public void setAttribute( Attribute att )
  {
    attributes.put( att.getName(), att );
  }

  /**
   *  Find an attribute by name.
   */
  public Attribute findAttribute( String name )
  {
    return (Attribute)attributes.get( name );
  }

  /**
   *  Get the attributes for this variable.
   */
  public Attribute [] getAttributes()
  {
    Attribute [] atts = new Attribute[ attributes.size() ];
    Iterator iter = attributes.keySet().iterator();
    int i = 0;
    while( iter.hasNext() )
    {
      String key = (String)iter.next();
      atts[ i++ ] = (Attribute)attributes.get( key );
    }
    return atts;
  }

  /**
   *  Set the units for this variable.
   */
  public void setUnits( String units )
  {
    Attribute att = new Attribute( IDataConst.ATTRIBUTE_UNITS, units );
    setAttribute( att );
  }

  /**
   *  Set the bad data value for this variable.
   */
  public void setBadValue( String badValue )
  {
    Attribute att = new Attribute( IDataConst.ATTRIBUTE_BAD_VALUE, badValue );
    setAttribute( att );
  }

  /**
   *  Set the description for this variable.
   */
  public void setDescription( String desc )
  {
    Attribute att = new Attribute( IDataConst.ATTRIBUTE_DESCRIPTION, desc );
    setAttribute( att );
  }

  /** Get the units attribute. */
  public Attribute getUnits()
  {
    return findAttribute( IDataConst.ATTRIBUTE_UNITS );
  }

  /** Get the bad value attribute. */
  public Attribute getBadValue()
  {
    return findAttribute( IDataConst.ATTRIBUTE_BAD_VALUE );
  }

  /** Get the description attribute. */
  public Attribute getDescription()
  {
    return findAttribute( IDataConst.ATTRIBUTE_DESCRIPTION );
  }
}


