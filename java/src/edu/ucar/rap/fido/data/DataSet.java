// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:34:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.data;

import java.util.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;

/**
 *  This class holds data.  The data model is designed to be very similar
 *  to the NetCDF model.  The data set consists of global attributes, dimensions
 *  and variables, and each variable can have its own attributes and
 *  dimensions.
 */
public class DataSet implements java.io.Serializable, IDataSet
{
  /**
   *  The data type for the data in the data set.
   */
  protected String dataType = null;

  /**
   *  The global attributes for this data set.
   */
  protected ArrayList attributes = new ArrayList();

  /**
   *  The dimensions in this data set.
   */
  protected ArrayList dimensions = new ArrayList();

  /**
   *  The variables in this data set.
   */
  protected ArrayList variables = new ArrayList();

  /**
   *  Flag indicating whether this data set contains meta data.
   */
  protected boolean isMetaData = false;

  /**
   *  Create a new DataSet instance.
   */
  public DataSet()
  {
  }

  /**
   *  Create a new DataSet instance.
   *
   * @param dataType String The data type for the data in the data set.
   */
  public DataSet( String dataType )
  {
    this.dataType = dataType;
  }

  public DataSet getDataSet()
  {
    return this;
  }

  public void postProcess( Msg response )
  {
    // No-op - but perhaps I have a decorator?
  }

  public void postProcess( )
  {
    // No-op - but perhaps I have a decorator?
  }

  /**
   *  Set the data type.
   */
  public void setDataType( String dataType )
  {
    this.dataType = dataType;
  }

  /**
   *  Get the data type.
   */
  public String getDataType()
  {
    return dataType;
  }

  /**
   *  Set whether this data set is meta data.
   */
  public void setMetaData( boolean isMetaData )
  {
    this.isMetaData = isMetaData;
  }

  /**
   *  Determine if this data set is meta data.
   */
  public boolean isMetaData()
  {
    return isMetaData;
  }

  /**
   *  Add a new dimension to the data set.
   *
   *  @param dim The new dimension.
   */
  public void addDimension( Dimension dim )
  {
    dimensions.add( dim );
  }

  /**
   *  Add a new dimension to the data set.
   *
   *  @param name The name of the dimension.
   *  @param length The length of the dimension.
   */
  public void addDimension( String name, int length )
  {
    Dimension dim = new Dimension( name, length );
    addDimension( dim );
  }

  /**
   *  Add an attribute.
   */
  public void addAttribute( Attribute att )
  {
    attributes.add( att );
  }

  /**
   *  Add an attribute.
   */
  public void addAttribute( String name, String value )
  {
    Attribute att = new Attribute( name, value );
    addAttribute( att );
  }

  /**
   *  Add a variable.
   */
  public void addVariable( Variable var )
  {
    variables.add( var );
  }

  /**
   *  Add a variable.
   */
  public void addVariable( String name, Dimension [] dims )
  {
    Variable var = new Variable( name, dims );
    addVariable( var );
  }

  /**
   * Inserts var into the specific position in the ArrayList
   * @param var
   * @param index
   */
  public void insertVariable( Variable var, int index )
  {
    variables.add( index, var );
  }

  /**
   * Creates a variable out of name and dims and inserts it into
   * index position into the ArrayList.
   * @param name
   * @param dims
   * @param index
   */
  public void insertVariable( String name, Dimension [] dims, int index )
  {
    Variable var = new Variable( name, dims );
    insertVariable( var, index );
  }

  /**
   *   Find a variable by name.
   */
  public Variable findVariable( String name )
  {
    for ( int i=0; i < variables.size(); i++ )
    {
      Variable v = (Variable) variables.get( i );
      if ( v != null && name.equals( v.getName() ) )
      {
        return v;
      }
    }
    return null;
  }

  /**
   *  Get the number of variables for this variable.
   */
  public int getNumVariables()
  {
    return variables.size();
  }

  /**
   *  Get a variable.
   */
  public Variable getVariable( int i )
  {
    return (Variable)variables.get( i );
  }

  /**
   *   Find a dimension by name.
   */
  public Dimension findDimension( String name )
  {
    for ( int i=0; i < dimensions.size(); i++ )
    {
      Dimension d = (Dimension) dimensions.get( i );
      if ( name.equals( d.getName() ) )
      {
        return d;
      }
    }
    return null;
  }

  /**
   *   Deletes a dimension by name.
   */
  public void deleteDimension( String name )
  {
    for ( int i=0; i < dimensions.size(); i++ )
    {
      Dimension d = (Dimension) dimensions.get( i );
      if ( name.equals( d.getName() ) )
      {
        dimensions.remove(i);
      }
    }
  }


  /**
   *   Deletes a Variable by name.
   */
  public void deleteVariable( String name )
  {
    for ( int i=0; i < variables.size(); i++ )
    {
      Variable v = (Variable) variables.get( i );
      if ( v!=null && name.equals( v.getName() ) )
      {
        variables.remove(i);
      }
    }
  }

  /**
   *  Get the number of dimensions for this variable.
   */
  public int getNumDimensions()
  {
    return dimensions.size();
  }

  /**
   *  Get a dimension.
   */
  public Dimension getDimension( int i )
  {
    return (Dimension)dimensions.get( i );
  }

  /**
   *  Find an attribute by name.
   */
  public Attribute findAttribute( String name )
  {
    for( int i = 0; i < attributes.size(); i++ )
    {
      Attribute att = (Attribute) attributes.get( i );
      if( name.equals( att.getName() ) )
      {
        return att;
      }
    }
    return null;
  }

  /**
   *  Get the number of attributes for this variable.
   */
  public int getNumAttributes()
  {
    return attributes.size();
  }

  /**
   *  Get an attribute.
   */
  public Attribute getAttribute( int i )
  {
    return (Attribute)attributes.get( i );
  }

  public Iterator getDataIterator()
  {
    String iteratorClassName = "edu.ucar.rap.fido.data." + getDataType() + "Iterator";
    IDataIterator iterator = null;
    try {
      Class itClass = Class.forName( iteratorClassName );
      iterator = (IDataIterator) itClass.newInstance();
      iterator.setDataSet( this );
    }
    catch (Throwable t)
    {
      Log.error( "Can't load iterator: " + iteratorClassName, t );
    }

    return iterator;
  }

  /**
   *  Get an iterator for this data set.
   */
  public Iterator iterator()
  {
    DataSetAdapterIterator iterator = new DataSetAdapterIterator();
    iterator.setDataSet( this );
    return iterator;
  }

  /**
   *  Get the variables.
   */
  public List getVariables( String unitName )
  {
    ArrayList varsWithSpecifiedUnits = new ArrayList();

    Iterator e = variables.iterator();
    while( e.hasNext() )
    {
      Variable variable = (Variable) e.next();
      Attribute attr = variable.getUnits();
      if( attr != null )
      if( attr.getValue().equals( unitName ) )
      {
        varsWithSpecifiedUnits.add( variable );
      }
    }
    return varsWithSpecifiedUnits;
  }

  public String toString()
  {
    StringBuffer sb = new StringBuffer();

    //  Print out dimensions and attributes
    int i;
    int numDim = getNumDimensions();
    sb.append( "Dimensions\n" );
    for( i = 0; i < numDim; i++ )
    {
      Dimension dim = getDimension( i );
      sb.append( "  " + dim + "\n" );
    }

    sb.append( "Variables:\n" );
    int numVar = getNumVariables();
    for( i = 0; i < numVar; i++ )
    {
      Variable var = getVariable( i );
      Dimension [] dimensions = var.getDimensions();
      //Class varClass = var.getDataClass();
      sb.append( "  " + var.getName() + "( " );
      for( int j = 0; j < dimensions.length; j++ )
      {
        if( j != 0 )
        {
          sb.append( ", " );
        }
        sb.append( dimensions[ j ].getName() );
      }
      sb.append( " )\n" );
      Attribute [] attributes = var.getAttributes();
      for( int k = 0; k < attributes.length; k++ )
      {
        sb.append( "    " + attributes[ k ].getName() + ": " + attributes[ k ].getValue() + "\n" );
      }
    }
    sb.append( "\n" );
    return sb.toString();
  }

}


