// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:18:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/**
 * LambertException.java
 * @author  Carl Drews
 * Created on May 16, 2006
 *
 */

package edu.ucar.rap.euclid;

/**
 * This class merely provides a way to catch parameter errors
 * associated with the Lambert Conformal projection.
 */
public class LambertException extends Exception {

    public LambertException(String message) {
        super(message);
    }

}


