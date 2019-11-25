// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.output;

import java.util.*;

/**
 *
 * @author David Hahn
 * @date Thu May 31 14:16:51 MDT 2001
 * @version $Id: CompositeOutput.java,v 1.17 2012/09/25 16:51:57 gaydos Exp $
 */
public class CompositeOutput extends edu.ucar.rap.zudnik.output.Output
{
    /**
     * A collection of the output objects to select
     */
    protected Vector output;


    /**
     *
     */
    public CompositeOutput( )
    {
        output = new Vector();

        //output.addElement(new RapFddaOutput());
        //output.addElement(new DpgFddaOutput());
        //output.addElement(new YpgFddaOutput());
        //output.addElement(new DtraFddaOutput());
        //output.addElement(new GlobalDatabaseOutput());
        //output.addElement(new GenericOutput());
        //output.addElement(new IngestOutput());
        //output.addElement(new NoaaPortOutput());
        //output.addElement(new ApplicationErrorOutput());
        //output.addElement(new TestOutput());
        //output.addElement(new WsmrDacInputDataOutput());
    }


    /**
     * Create the output for this module
     *
     * @param monitors A list of monitors that have been checked
     */
    public void createOutput( Vector monitors )
    {
        for( int i = 0; i < output.size(); i++ )
        {
            Output o = (Output) output.elementAt(i);

            o.createOutput(monitors);
        }
    }
}


