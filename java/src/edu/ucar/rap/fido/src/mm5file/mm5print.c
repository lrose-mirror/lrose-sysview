/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:37:53 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5print.c
 *
 *  
 *  $Id: mm5print.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>

#include <mm5file.h>


/*
 *  Print out the big header.
 */
void MM5PrintBigHeader(MM5DataFile *mm5file)
{
  char buf[1024];
  
  assert(mm5file != NULL);

  fprintf(stdout, "START BIG HEADER\n");

  if (mm5file->mm5_bigheader) {
    int i, j;
    MM5BigHeader *bh = mm5file->mm5_bigheader;

    for (i = 0; i < MM5_BH_NUM_INT; i++) {
      for (j = 0; j < MM5_BH_NUM_SECTIONS; j++) {
	if (bh->bhi[i][j] == -999) {
	  continue;
	} else {
	  memcpy(buf, bh->bhic[i][j], MM5_BH_DESC_SIZE);
	  buf[MM5_BH_DESC_SIZE] = 0;
	  fprintf(stdout, "\tbhi[%d][%d] = %d\t\t%s\n",
		  i,j,bh->bhi[i][j], buf);
	}
      }
    }
    for (i = 0; i < MM5_BH_NUM_REAL; i++) {
      for (j = 0; j < MM5_BH_NUM_SECTIONS; j++) {
	if (bh->bhr[i][j] == -999.0f) {
	  continue;
	} else {
	  memcpy(buf, bh->bhrc[i][j], MM5_BH_DESC_SIZE);
	  buf[MM5_BH_DESC_SIZE] = 0;
	  fprintf(stdout, "\tbhr[%d][%d] = %f\t\t%s\n",
		  i,j,bh->bhr[i][j], buf);
	}
      }
    }
  } else {

    fprintf(stdout, "<null>\n");
  }

  fprintf(stdout, "END BIG HEADER\n");
}



/*
 *  Print out the sub header.
 */
void MM5PrintSubHeader(MM5DataFile *mm5file)
{
  int i;
  MM5SubHeader *subheader;
  char buf[1024];
  
  assert(mm5file != NULL && mm5file->mm5_subheader != NULL);

  subheader = MM5GetSubHeader(mm5file);
  
  fprintf(stdout, "START SUB HEADER\n");

  fprintf(stdout, "\tnDim: %d\n", subheader->ndim);
  fprintf(stdout, "\tstartIndex:");
  for (i = 0; i < MM5_SH_INDEX_SIZE; i++)
    fprintf(stdout, " %d", subheader->startindex[i]);
  fprintf(stdout, "\n");
  fprintf(stdout, "\tendIndex:");
  for (i = 0; i < MM5_SH_INDEX_SIZE; i++)
    fprintf(stdout, " %d", subheader->endindex[i]);
  fprintf(stdout, "\n");
  fprintf(stdout, "\txtime: %f\n", subheader->xtime);

  memcpy(buf, subheader->staggering, MM5_SH_STAGGERING_SIZE);
  buf[MM5_SH_STAGGERING_SIZE] = 0;
  fprintf(stdout, "\tstaggering: %s\n", buf);
	
  memcpy(buf, subheader->ordering, MM5_SH_ORDERING_SIZE);
  buf[MM5_SH_ORDERING_SIZE] = 0;
  fprintf(stdout, "\tordering: %s\n", buf);
	
  memcpy(buf, subheader->currentdate, MM5_SH_CURRENT_DATE_SIZE);
  buf[MM5_SH_CURRENT_DATE_SIZE] = 0;
  fprintf(stdout, "\tcurrent date: %s\n", buf);
	
  memcpy(buf, subheader->name, MM5_SH_NAME_SIZE);
  buf[MM5_SH_NAME_SIZE] = 0;
  fprintf(stdout, "\tname: %s\n", buf);
	
  memcpy(buf, subheader->unit, MM5_SH_UNIT_SIZE);
  buf[MM5_SH_UNIT_SIZE] = 0;
  fprintf(stdout, "\tunit: %s\n", buf);
	
  memcpy(buf, subheader->description, MM5_SH_DESCRIPTION_SIZE);
  buf[MM5_SH_DESCRIPTION_SIZE] = 0;
  fprintf(stdout, "\tdescription: %s\n", buf);
	
  fprintf(stdout, "END SUB HEADER\n");
}


void MM5PrintField(MM5DataFile *mm5file)
{
  MM5Field *currentField;
  int len;
  int i;
  float *data;
  assert(mm5file != NULL);

  currentField = &(mm5file->fields[mm5file->mm5_currentfield - 1]);

  fprintf(stdout, "Field Name: %s", currentField->name);
  len = currentField->endindex0 *
    currentField->endindex1 *
    currentField->endindex2 *
    currentField->endindex3;


  data = currentField->fdata;

  for (i = 0; i < len; i++)
    fprintf(stdout, " %f", data[i]);
  fprintf(stdout, "\n");

}


