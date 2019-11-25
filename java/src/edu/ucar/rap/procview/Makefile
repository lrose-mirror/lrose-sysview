# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
# ** Copyright UCAR (c) 1992 - 2012 
# ** University Corporation for Atmospheric Research(UCAR) 
# ** National Center for Atmospheric Research(NCAR) 
# ** Research Applications Laboratory(RAL) 
# ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
# ** 2012/9/20 15:58:53 
# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
###########################################################################
#
# Makefile for edu.ucar.rap.procview package
#
# Nancy Rehak, RAP, NCAR, Boulder, Co, USA, 80307
#
# July 1998
#
###########################################################################

include $(RAP_MAKE_INC_DIR)/rap_make_macros

MODULE_TYPE = java_package

JAVA_SUBDIR = edu/ucar/rap/procview

JAVA_SRCS = \
	InvalidPriorityException.java \
	ProcviewObject.java \
	AddObjectPopup.java \
	ProcessObject.java \
	AddProcessPopup.java \
	ServerObject.java \
	AddServerPopup.java \
	AnnotationObject.java \
	AddAnnotationPopup.java \
	FlowLineObject.java \
	PolylineObject.java \
	DiagramObject.java \
	AddDiagramPopup.java \
	ProcviewQueryTimer.java \
	ProcviewDiagram.java \
	ProcviewCanvas.java \
	ProcviewFrame.java \
	ProcviewBaseFrame.java \
	ProcviewChildFrame.java 

#
# general targets
#

include $(RAP_MAKE_INC_DIR)/rap_make_java_targets

#
# local targets
#

depend: depend_generic

# DO NOT DELETE THIS LINE -- make depend depends on it.
