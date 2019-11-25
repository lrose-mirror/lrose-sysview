// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.unit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import edu.ucar.rap.util.formula.FormulaException;
import edu.ucar.rap.util.formula.FormulaStruct;
import edu.ucar.rap.util.formula.Operator;

import edu.ucar.rap.util.log.RapLogLevel;

import java.util.logging.Logger;

/**
 * Implementation of FormulaStruct specifically for resolving formulas which define units,
 * such as "(kg * m)/s^2", "0.000001 * m^2", and so forth.  In this implementation, the
 * "leaf" nodes - those tree nodes wtih no children - represent Units ("kg", "m", etc.).
 * <p>
 * TODO: This class imports classes from a different util package (util.formula).
 * This is bad form and should be fixed ... somehow.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
   public class UnitFormulaStruct extends FormulaStruct
   {
     /**
      * The UnitManager from which to retrieve pre-defined Units.
      */
     private UnitManager _unitMgr;

     /**
      * The AtomicUnits represented by this UnitFormulaStruct's formula,
      * generated using AtomicUnits of all child UnitFormulaStructs, or
      * (if this is a leaf node) using the relevant Unit's AtomicUnits.
      */
     private List _aus = new ArrayList();

     /**
      * The Conversion represented by this UnitFormulaStruct's formula,
      * generated using Conversions of all child UnitFormulaStructs, or
      * (if this is a leaf node) using the relevant Unit's Conversion.
      */
     private Conversion _conversion;

     /**
      * This UnitType provides a convenient way to
      * compare this Struct's AtomicUnits with another's.
      */
     private UnitType _unitType = new UnitType();

     /**
      * Construct this UnitFormulaStruct with the given UnitManager.
      *
      * @param um
      */
     public UnitFormulaStruct( UnitManager um )
     {
       _unitMgr = um;
     }

     /**
      * Walk this UnitFormulaStruct's tree and call resolve on all nodes.
      * This will create and return a new Unit object defined by the conversion formula.
      *
      * @param input : null
      * @return Object : Unit representing the resolution of this node and all child nodes.
      */
     public Object resolve(Object input)
     throws FormulaException
     {
       // A FormulaStruct must have an Operator and children, or no Operator and no children.
       if( (getChildStructs().isEmpty() && null != getOperator()) ||
           (!getChildStructs().isEmpty() && null == getOperator())
         )
       {
         Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.SEVERE, "UnitFormulaStruct.resolve: invalid UnitFormulaStruct");
         throw new FormulaException("UnitFormulaStruct.resolve: invalid UnitFormulaStruct");
       }

       // This instance is a "leaf" (final) node in this FormulaStruct tree
       if( null == getOperator() )
       {
         setIsLeafNode(true);
         return retrieveUnit(); // Returns null if formula is a number rather than a variable
       }

       // This instance is a "branch", with children, in this FormulaStruct tree
       List childStructs = getChildStructs();
       UnitFormulaStruct thisChild = null;
       for( Iterator i = childStructs.iterator(); i.hasNext(); )
       {
         thisChild = (UnitFormulaStruct) i.next();
         thisChild.resolve(null);
       }

       // Now we can apply our Operator to the child Conversions and AtomicUnits.
       try
       {
         // FormulaException will be thrown;
         // ConversionException must be converted to a FormulaException, logged, thrown
         applyOperator();
       }
       catch( ConversionException e )
       {
          Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.DVLPR_WARNING,
                                                                  "UnitFormulaStruct.resolve: ConversionException generated="+e.getMessage());
         throw new FormulaException(e);
       }

       // Return a new Unit
       return new Unit( getAtomicUnits(), getConversion() );
     }

/*** GETTERS AND SETTERS *******************************************************/

     private void addAtomicUnit( AtomicUnit au )
     {
       _aus.add( au );
       _unitType.addAtomicType( au.getType() );
     }

     private AtomicUnit[] getAtomicUnits( )
     {
       return (AtomicUnit[]) _aus.toArray( new AtomicUnit[0] );
     }

     private Conversion getConversion()
     {
       return _conversion;
     }

     private UnitType getUnitType()
     {
       return _unitType;
     }

     /**
      * Store the submitted conversion - presumably retrieved from a Unit -
      * as this Struct's Conversion.
      *
      * @param c Conversion
      */
     public void setConversion( Conversion c )
     {
       _conversion = c;
     }

/*** APPLYING OPERATORS ********************************************************/

     /**
      * The rules for applying our Operator are as follows:
      *
      *               EXPONENT        MULTIPLY       DIVIDE          ADD              SUBTRACT
      *             --------------------------------------------------------------------------------------
      * Conversion  | apply exp.      multiply+      divide#         add scaling      subtract scaling
      *             | to Conversion   Conversions    Conversions     add translation  subtract translation
      *             |
      * AtomicUnits | apply exp.      adjust powers  adjust powers    N/A             N/A
      *             | to AUs          of AUs         of AUs
      *             --------------------------------------------------------------------------------------
      *              + Assumes one quantity is scalar-only - contains no translations
      *              # Assumes the divisor is scalar-only - contains no translations
      */
     private void applyOperator()
     throws ConversionException, FormulaException
     {
       if( getOperator().equals(Operator.EXPONENT) )
       {
         exponentOperations();
       }

       else if( getOperator().equals(Operator.MULTIPLY) )
       {
         multiplyOrDivide(true);
       }

       else if( getOperator().equals(Operator.DIVIDE) )
       {
         multiplyOrDivide(false);
       }

       else if( getOperator().equals(Operator.ADD) )
       {
         addOrSubtract(true);
       }

       else if( getOperator().equals(Operator.SUBTRACT) )
       {
         addOrSubtract(false);
       }
     }

     private void exponentOperations()
     throws ConversionException, FormulaException
     {
       List childStructs = getChildStructs();

       /************ HANDLE CONVERSIONS ************/

       // We can't handle exponential operations applied to more than one Conversion.
       // We are expecting something like (Unit)^2, not (Unit)^(Unit)^3.
       if( childStructs.size() != 2 )
       {
         Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.WARNING, "UnitFormulaStruct.exponentOperations: exponential operations require exactly one target and one exponent");
         throw new FormulaException("UnitFormulaStruct.exponentOperations: exponential operations require exactly one target and one exponent");
       }
       UnitFormulaStruct struct1 = (UnitFormulaStruct)childStructs.get(0);
       UnitFormulaStruct struct2 = (UnitFormulaStruct)childStructs.get(1);

       // First Conversion should represent the Unit to perform the exponential operation on
       Conversion unitConv = (Conversion) struct1.getConversion().clone();

       if( !(unitConv instanceof AffineConversion) ||
           ( (AffineConversion)unitConv ).getTransform().getTranslateX() != 0
         )
       {
          Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.DVLPR_WARNING,
                                                                  "UnitFormulaStruct.exponentOperations: Exponent being applied to Unit whose "+
                                                                  "Conversion is not a simple scalar.  Results unpredictable. ");
       }


       // Second Struct should represent the exponent.
       if(! struct2.isNumber() )
       {
         Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.WARNING, "UnitFormulaStruct.resolve: exponents must be numbers");
         throw new FormulaException("UnitFormulaStruct.exponentOperations: exponents must be numbers");
       }

       // Perform the exponential operation and set result as this Struct's Conversion
       double exponent = struct2.getNumber();
       for (double i = 0; i < (exponent - 1); i++)
       {
         unitConv.times(struct1.getConversion());
       }

       setConversion( unitConv );


       /************ HANDLE ATOMIC UNITS ************/

       // Adjust the power of the first Struct's AtomicUnits.
       AtomicUnit[] aus = struct1.getAtomicUnits();
       int power = 1;
       for( int i=0; i < aus.length; i++ )
       {;
         AtomicUnit newAU = (AtomicUnit) aus[i].clone();

         power = ( new Double(aus[i].getType().getPower() * exponent) ).intValue();
         newAU.getType().setPower( power );

         addAtomicUnit( newAU );
       }
     }

     private void multiplyOrDivide(boolean multiply)
     throws ConversionException, FormulaException
     {
       List childStructs = getChildStructs();

       // We can't handle dividing more than two Structs at once.  We expect
       // N/kg, or N/2, or 2/N ... not N/kg/2!
       if( !multiply && childStructs.size() != 2 )
       {
         Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.WARNING, "UnitFormulaStruct.multiplyOrDivide: division requires exactly one numerator and one denominator");
         throw new FormulaException("UnitFormulaStruct.multiplyOrDivide: division requires exactly one numerator and one denominator");
       }

       /************ HANDLE CONVERSIONS ************/

       // We simply multiple the Conversions together.
       UnitFormulaStruct thisStruct = null;
       Conversion thisConv = null;
       for( int i=0; i < childStructs.size(); i++ )
       {
         thisStruct = (UnitFormulaStruct) childStructs.get(i);

         // If thisStruct is a number, create a scalar conversion for it
         if( thisStruct.isNumber() )
         {
           thisConv = new AffineConversion( thisStruct.getNumber(), 0 );
         }
         else
         {
           thisConv = (Conversion) thisStruct.getConversion();
         }

         // First in list: set Conversion
         if( i==0 )
         {
           setConversion( (Conversion) thisConv.clone() );
         }
         // Later in list: multiply/divide existing Conversion by thisStruct's Conversion
         else
         {
          if (multiply)
           {
             getConversion().times(thisConv);
           }
           else
           {
             getConversion().dividedBy(thisConv);
           }
         }
       }

       /************ HANDLE ATOMIC UNITS ************/

       AtomicUnit[] thisAus = null;
       Map auTypeName2Power = new HashMap();
       Map auTypeName2AU = new HashMap();
       int thisPower = 1;
       int storedPower = 1;

       for( int j=0; j < childStructs.size(); j++ )
       {
         thisStruct = (UnitFormulaStruct) childStructs.get(j);
         thisAus = thisStruct.getAtomicUnits();

         // Loop through thisStruct's AtomicUnits
         for( int k=0; k < thisAus.length; k++ )
         {
           String typeName = thisAus[k].getType().getTypeName();
           thisPower = thisAus[k].getType().getPower();

           // If this is the denominator in a division operation, invert the AU's power
           if( !multiply && j != 0 )
           {
             thisPower = thisPower * -1;
           }

           // If we encountered this AtomicUnit in a previous childStruct...
           if( auTypeName2Power.containsKey(typeName) )
           {
             // Adjust the power
             storedPower = ( (Integer) auTypeName2Power.get(typeName) ).intValue();

             // NOTE: thisPower may have been inverted above
             thisPower = storedPower + thisPower;
             thisAus[k] = (AtomicUnit) auTypeName2AU.get(typeName);
           }

           // (Re-)Set power of AtomicUnit
           thisAus[k].getType().setPower( thisPower );
           auTypeName2Power.put(typeName, new Integer(thisPower));

           // (Re-)Add to Map of AUs
           auTypeName2AU.put(typeName, thisAus[k]);
         }
       }

       // Now Set AtomicUnits in this Struct.
       Map.Entry a = null;
       String typeName = null;
       AtomicUnit thisAu = null;
       for (Iterator iter = auTypeName2AU.entrySet().iterator(); iter.hasNext(); )
       {
         a = (Map.Entry) iter.next();
         typeName = (String) a.getKey();

         // Don't add AtomicUnits with power of zero
         if( ( (Integer) auTypeName2Power.get(typeName) ).intValue() == 0 )
         {
           continue;
         }

         thisAu = (AtomicUnit) a.getValue();
         addAtomicUnit( (AtomicUnit) thisAu.clone() );
       }
    }

     private void addOrSubtract(boolean add)
     throws ConversionException, FormulaException
     {
       List childStructs = getChildStructs();

       /************ HANDLE CONVERSIONS ************/

       AtomicUnit[] aus = null;
       UnitType firstUnitType = null;
       UnitType thisUnitType = null;
       UnitFormulaStruct thisStruct = null;
       double numbersTotal = 0;

       for( int i=0; i < childStructs.size(); i++ )
       {
         thisStruct = (UnitFormulaStruct) childStructs.get(i);
         thisUnitType = thisStruct.getUnitType();

         // Sum all numbers and add/subtract at the end
         if( thisStruct.isNumber() )
         {
           // Ensure that we are subtracting from a Unit, NOT from a number
           if( i==0 && !add )
           {
             Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.SEVERE, "UnitFormulaStruct.addOrSubtract: Cannot subtract a Unit from a number.");
             throw new FormulaException("UnitFormulaStruct.addOrSubtract: Cannot subtract a Unit from a number.");
           }

           numbersTotal += thisStruct.getNumber();
           continue;
         }

         // Ensure that the UnitTypes of (non-number) child Structs all match
         if (null == firstUnitType )
         {
           firstUnitType = thisUnitType;
         }
         else if(! firstUnitType.equals(thisUnitType) )
         {
           Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.SEVERE, "UnitFormulaStruct.addOrSubtract: Cannot add or subtract Units of different types.");
           throw new FormulaException("UnitFormulaStruct.addOrSubtract: Cannot add or subtract Units of different types.");
         }

         // Set AtomicUnits for thisStruct, if none exist yet
         if( null == aus )
         {
           aus = thisStruct.getAtomicUnits();
         }

         // Set Conversion for thisStruct, if none exists yet
         if( null == getConversion() )
         {
           setConversion( (Conversion) thisStruct.getConversion().clone() );
         }

         // Add/subtract thisStruct's Conversion to/from existing Conversion
         else
         {
           // Add
           if (add)
           {
             getConversion().plus(thisStruct.getConversion());
           }
           // Subtract
           else
           {
             getConversion().minus(thisStruct.getConversion());
           }
         }
       }

       // Now introduce numbers to Conversion (i.e. - translate Conversion)
       if( numbersTotal > 0 )
       {
         // Add
         if (add)
         {
           getConversion().plus(numbersTotal);
         }
         // Subtract
         else
         {
           getConversion().minus(numbersTotal);
         }
       }

       /************ HANDLE ATOMIC UNITS ************/
       // Set AtomicUnits
       for( int i=0; i < aus.length; i++ )
       {
         addAtomicUnit( (AtomicUnit) aus[i].clone() );
       }
     }

/*** UTILITY METHODS ***********************************************************/

     // Leaf nodes will retrieve the Unit from the UnitManager which corresponds
     // to this leaf's formula elements.  From this, a Conversion and AtomicUnits
     // can be extracted and set in this UnitFormulaStruct.
     private Unit retrieveUnit()
     throws FormulaException
     {
       String formula = stripParens( getFormula() );

       // The getFormula() string will be something like "kg", or "7"
       Unit unit = _unitMgr.getUnit( formula );

       // A null Unit means this formula is probably a number
       if( null == unit )
       {
         initNumber( formula );
         return null;
       }

       // Formula is a variable (not a number)
       AtomicUnit[] aus = unit.getAtomicUnits();
       for( int i=0; i < aus.length; i++ )
       {
         addAtomicUnit( (AtomicUnit) aus[i].clone() );
       }

       setConversion(unit.getConversion());

       return unit;
     }

     // Initialize this Struct as a number
     private void initNumber( String formula )
     throws FormulaException
     {
       setIsNumber(true);

       try
       {
         setNumber(Double.parseDouble(formula));
       }
       catch (NumberFormatException nfe)
       {
         Logger.getLogger(UnitFormulaStruct.class.getName()).log(RapLogLevel.SEVERE,
             "UnitFormulaStruct.initNumber: " + formula + " is neither a defined Unit nor a number");
         throw new FormulaException("UnitFormulaStruct.initNumber: " + formula +
                                    " is neither a defined Unit nor a number");
       }

       // Set Conversion to identity
       setConversion(new AffineConversion());
     }

     // Convert "(some string)" into "some string"
     private String stripParens(String s)
     {
       if( s.startsWith("(") )
       {
           s = s.substring( 1, s.length() - 1 );
       }

       return s;
     }

     public String toString()
     {
       return "UnitFormulaStruct:\n" + super.toString() +
              "isNumber="+isNumber() +
              "\nConversion="+getConversion() +
              "\nAtomicUnits="+_aus+"\n";
     }
}


