// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// TimeManager
//
// Mike Dixon
//
// Dec 2002
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.appcore;

import java.util.*;

public class TimeManager

{
    
    static private SimpleTimeZone _tz = new SimpleTimeZone(0, "UTC");

    static public long getTime() {
	Date date = new Date();
	return date.getTime();
    }
    
    static public Date getDate() {
	Date date = new Date();
	return date;
    }
    
    static public Calendar getCal() {
	return Calendar.getInstance(_tz);
    }
    
}
