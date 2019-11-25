# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
# ** Copyright UCAR (c) 1992 - 2012 
# ** University Corporation for Atmospheric Research(UCAR) 
# ** National Center for Atmospheric Research(NCAR) 
# ** Research Applications Laboratory(RAL) 
# ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
# ** 2012/9/5 16:18:4 
# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
###########################################################################
#
# Makefile for edu.ucar.rap.euclid package
#
# Nancy Rehak, RAP, NCAR, Boulder, Co, USA, 80307
#
# July 1998
#
###########################################################################

include $(RAP_MAKE_INC_DIR)/rap_make_macros

MODULE_TYPE = java_package

JAVA_SUBDIR = edu/ucar/rap/euclid

LOC_JAVA_CLASSPATH = ../../../../

JAVA_SRCS = \
	DoublePoint.java \
	Geometry.java \
	LatlonPoint.java \
	Pjg.java \
	PjgCalc.java \
	PjgFlatCalc.java \
	PjgLatlonCalc.java \
	PjgTypes.java \
	PointOutsideGridException.java \
	RTheta.java \
	Vector.java

#
# general targets
#

include $(RAP_MAKE_INC_DIR)/rap_make_java_targets

#
# local targets
#

depend: depend_generic

# DO NOT DELETE THIS LINE -- make depend depends on it.
