// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:12 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//
//
//  $Id: DataSetDecorator.java,v 1.22 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import java.lang.reflect.*;
import java.util.*;

/**
 *  This abstract class should be extended by classes that need to operate
 *  on data sets.
 */
public abstract class DataSetDecorator implements IDataSet, IDataSetDecorator
{
  public final static String DECORATOR_PACKAGE_NAME = "edu.ucar.rap.fido.decorator.";

  protected IDataSet component;
  protected HashMap params;

  /**
   *  Construct a new DataSetDecorator instance.
   *
   *  @param ds The data set.
   *  @param params The decorator parameters.
   */
  public DataSetDecorator( IDataSet ds, HashMap params )
  {
    component = ds;
    this.params = params;
  }

  /**
   * Return the data set
   * @return dataset
   */
  public DataSet getDataSet()
  {
    return component.getDataSet();
  }

  /**
   *  Decorate the data set.
   */
  public abstract void decorate( Msg response );

  /**
   *  Convienience method.
   */
  public final void postProcess()
  {
    Msg msg = new Msg( "Null id","NullCommand" );
    try
    {
      postProcess( msg );
    }
    catch( Throwable t )
    {
      Log.error( "Post process fail "+msg.KEY_COMMAND  , t);
    }
  }

  /**
   *  Process the decorators.
   */
  public final void postProcess( Msg response )
  {
    // Post process component first, this assures that the
    // decorators are processed in the order they were created.
    component.postProcess( response );
    // Concrete sub-classes must implement a decorate() method.
    decorate( response );
  }

  public List getVariables( String unitName )
  {
    return component.getVariables( unitName );
  }

  public int getNumVariables()
  {
    return component.getNumVariables();
  }

  public Variable getVariable( int i )
  {
    return component.getVariable( i );
  }

  public Variable findVariable( String varName )
  {
    return component.findVariable( varName );
  }

  public int getNumDimensions()
  {
    return component.getNumDimensions();
  }

  public Dimension getDimension( int i )
  {
    return component.getDimension( i );
  }

  public Dimension findDimension( String dimName )
  {
    return component.findDimension( dimName );
  }

  public String getDataType()
  {
    return component.getDataType();
  }

  /**
   * Convienience method for backwards compatability
   */
  public static void decorateDataSet( IDataSet dataSet, HashMap decorators )
  {
    Msg msg = new Msg("null id", "NullCommand" );
    try
    {
      decorateDataSet( dataSet, decorators, msg );
    }
    catch( Throwable t )
    {
      Log.error( "Null message problem"+msg.KEY_COMMAND, t);
    }
  }

  /**
   *  Create a set of decorators for a data set, and process them.
   */
  public static void decorateDataSet( IDataSet dataSet, HashMap decorators, Msg response )
  {
    try
    {
      ArrayList orderedDecorators = orderDecorators( decorators );
      IDataSet ids = dataSet;
      Iterator iter = orderedDecorators.iterator();
      while( iter.hasNext() )
      {
        String decoratorName = (String)iter.next();
        HashMap params = (HashMap)decorators.get( decoratorName );
        String className = DECORATOR_PACKAGE_NAME + decoratorName;
        Class decoratorClass = Class.forName( className );
        Constructor ctor = decoratorClass.getConstructor( new Class[] { IDataSet.class, HashMap.class } );
        DataSetDecorator decorator = (DataSetDecorator)ctor.newInstance( new Object[] { ids, params } );
        ids = decorator;
      }
      ids.postProcess( response );
    }
    catch( Throwable t )
    {
      response.error( "DataSetDecorator.decorateDataSet() - Cannot create DataSetDecorator",  t );
    }
  }

  /**
   *  Put a set of decorators in the proper execution order.
   *
   */
  protected static ArrayList orderDecorators( HashMap decorators )
  {
    ArrayList orderedDecorators = new ArrayList();

/*
    The following is a kludge to make sure the pseudo sounding decorator is run
    first before the other decorators. It is necessary for pseudo sounding decorator
    to be run before the *interpolators for the pseudo sounding generation.

    However, in the future we are going to have to figure out a more generic way
    of ordering decorators. -JCC 2003.05.09

    Field derivation also needs to be handled early on. -JCC 2003.11.8

    Doing unit conversion first, because it must run before derived fields in the
    case of wind chill.  -RTS 2003.12.16
    */

    HashMap decoratorsClone = (HashMap)(decorators.clone());

    Object o = decoratorsClone.remove( DataSetDecorator.DECORATOR_UNIT_CONVERSION );

    if( o != null )
    {
      orderedDecorators.add( DataSetDecorator.DECORATOR_UNIT_CONVERSION );
    }

    o = decoratorsClone.remove( DataSetDecorator.DECORATOR_DERIVED_FIELDS );

    if (o != null)
    {
      orderedDecorators.add( DataSetDecorator.DECORATOR_DERIVED_FIELDS );
    }

    o = decoratorsClone.remove( DataSetDecorator.DECORATOR_PSEUDO_SOUNDING );

    if (o != null)
    {
      orderedDecorators.add( DataSetDecorator.DECORATOR_PSEUDO_SOUNDING );
    }

    try
    {
      Iterator iter = decoratorsClone.keySet().iterator();
      while( iter.hasNext() )
      {
        String decoratorName = (String)iter.next();
        orderedDecorators.add( decoratorName );
      }

    }
    catch( Throwable t )
    {
      orderedDecorators = null;
    }

    return orderedDecorators;
  }

  public Iterator getDataIterator()
  {
    return component.getDataIterator();
  }

  public Iterator iterator()
  {
    return component.iterator();
  }
}


