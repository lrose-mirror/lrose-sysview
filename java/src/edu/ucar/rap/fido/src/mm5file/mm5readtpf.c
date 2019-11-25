/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:39:2 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5readtpf.c
 *
 *
 *
 *  $Id: mm5readtpf.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>
#include <string.h>

#include <mm5file.h>

/*
 *  Read the next time period, and store the fields named in fieldnames.
 *
 *  Returns 1 if successful, 0 otherwise.
 *
 */
int MM5ReadNextTimePeriodFields(MM5DataFile *mm5file, const char *fieldnames[],
				int numfields)
{
  int headerFlag;
  int i;
  int fieldread;
  MM5SubHeader *subheader;
  
  assert(mm5file != NULL);
  
  //  Clear out the field from the previous time period
  MM5ClearFields(mm5file);

  //  Skip 4 bytes of junk
  MM5SkipBytes(mm5file, 4);

  do {
    if (MM5ReadInteger(mm5file, &headerFlag)) {
      
      switch (headerFlag) {
      case MM5_FLAG_BIG_HEADER:
	MM5SkipBytes(mm5file, 8);

	MM5ReadBigHeader(mm5file);

	if (mm5debug) 
	  MM5PrintBigHeader(mm5file);
	  
	MM5SkipBytes(mm5file, 8);
	break;

      case MM5_FLAG_SUB_HEADER:
	MM5SkipBytes(mm5file, 8);
	
	subheader = MM5ReadSubHeader(mm5file);

	MM5AddVarStats(mm5file);

	//  Print out field info from subheader
	//	if (mm5file->mm5_currenttimeperiod == 0)
	//	  fprintf(stderr, "%.*s | %.*s | %.*s\n",
	//		  MM5_SH_NAME_SIZE, subheader->name,
	//		  MM5_SH_UNIT_SIZE, subheader->unit,
	//		  MM5_SH_DESCRIPTION_SIZE, subheader->description);

	//  Check to see if this is a desired field
	fieldread = 0;
	for (i = 0; i < numfields; i++) {
	  if (strncmp(fieldnames[i], subheader->name, MM5_SH_NAME_SIZE) == 0) {
	    if (mm5debug)
	      MM5PrintSubHeader(mm5file);
	    MM5ReadField(mm5file);
	    if (mm5debug > 1)
	      MM5PrintField(mm5file);
	    fieldread = 1;
	    break;
	  }
	}
	if (!fieldread) {
	  MM5SkipBytes(mm5file,
		       (mm5file->mm5_subheader->endindex[0] *
			mm5file->mm5_subheader->endindex[1] *
			mm5file->mm5_subheader->endindex[2] *
			mm5file->mm5_subheader->endindex[3] *
			sizeof(float)) + 8);
	}

	MM5SkipBytes(mm5file, 8);
	break;

      case MM5_FLAG_EOT:
	MM5SkipBytes(mm5file, 4);
	break;

      default:

	fprintf(stderr, "Unknown flag: %d\n", headerFlag);
	return 0;
      }
      
    } else {
      return 0;
    }

  } while (headerFlag != MM5_FLAG_EOT);

  mm5file->mm5_currenttimeperiod++;
  return 1;


}


