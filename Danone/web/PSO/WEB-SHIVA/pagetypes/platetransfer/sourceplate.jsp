<%@ page import="java.math.*" %>
<%@ page language="java"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<sapphire:page>
<html>
<head>
<link rel="STYLESHEET" type="text/css" href="WEB-LIFESCI/pages/PlateTransfer/stylesheets/style.css" media="screen"></link>
<script language="JavaScript" src="WEB-LIFESCI/pages/PlateTransfer/scripts/adhoctransfer.js"></script>
</head>
<body class="ptFrame" onkeypress="doKeyPress();">

<form id='sourceform' name='sourceform'>
<center>
<table cellspacing='0' width='230'>
<tr height="28">
    <td></td>
</tr>
<%!
    // Global Variables
    String sKeyID1;

    String sMarkedWells;
    String sMarkedWellInfo;
    String saMarkedWells[];
    String saMarkedWellInfo[];

    String saKeyid1[];
    String sPlateList;
    String sPlateID;
    String sShowPlateID;
    String sWellIDs;
    String sRow;
    String sCol;
    String sTotalContent;
    String sPlateLayoutHTML;
    String sMarkedWellImage; //G.S 02/02/2004
    String sFilledWellImage;
    String sEmptyWellImage;
    String sUnusableWellImage;
    String sLocContentID; // hold the locataion content id (e.g. sample id)
    String sLocKeyID1List;
    String sStatus;
    String saSPWellIDs[];
    String saRow[];
    String saCol[];
    String saTotalContent[];
    String saLocKeyID[];
    String saLocContentID[];
    String sSrcHolderTypeID;
    boolean lSelectUnavalable;
    int iTotalRow;
    int iTotalCol;

    // Function - gets the holdertypeid dataset:
    sapphire.util.DataSet getPlateHTypeData(sapphire.accessor.QueryProcessor qpQueryProc,
                                            String sTheKeyID){
        String sTheSQL = "";

        sTheSQL = "select p.s_plateid, w.s_platewellid, h.s_holdertypeid, z.zonetype, " +
                        "h.nummetarows, h.nummetacols, h.numrows, h.numcols, h.holdersdcid, h.locationsdcid, " +
                        "w.metarow, w.metacol, w.rowval, w.colval, w.totalcontent, w.totalcontentunits " +
                        "from s_holdertype h, s_holderzone z, s_plate p, s_platewell w " +
                        "where p.s_plateid = '" + sTheKeyID + "' " +
                        "and h.s_holdertypeid = p.holdertypeid " +
                        "and p.s_plateid = w.plateid " +
                        "and w.holderzoneid = z.s_holderzoneid " +
                        "and h.s_holdertypeid = z.holdertypeid " +
                        "order by TO_NUMBER(w.metarow), TO_NUMBER(w.metacol), w.rowval, TO_NUMBER(w.colval) ";
        System.out.println("Plate Selection = " + sTheSQL);
        return qpQueryProc.getSqlDataSet(sTheSQL);
    }

    // Function - gets the location content dataset:
    sapphire.util.DataSet getPlateLConentData(sapphire.accessor.QueryProcessor qpQueryProc,
                                                      String sTheWellID){
        String sTheSQL = "";
        sTheSQL =  "select c.s_loccontentid, c.locsdcid, c.lockeyid1, c.contsdcid, c.contkeyid1, " +
                   "c.amount, c.amountunits, c.transferamount, c.transferunits, c.contentstatus " +
                   "from s_loccontent c, s_platewell w where c.locsdcid='PlateWell' and " +
                   "c.lockeyid1=w.s_platewellid and s_platewellid in (" + sTheWellID + ") " +
                   "order by TO_NUMBER(w.metarow), TO_NUMBER(w.metacol), w.rowval, TO_NUMBER(w.colval) ";
        System.out.println("debug - " + sTheSQL);
        return qpQueryProc.getSqlDataSet(sTheSQL);
    }

    // Function build well, row and column lists:
    void createDataLists(sapphire.util.DataSet dsWellData){
        int iIndex = 0;

        for (iIndex = 0; iIndex < dsWellData.getRowCount(); iIndex++ ){ // loop through wells and get ids
            if (iIndex > 0){
                sWellIDs      += ";";
                sRow          += ";";
                sCol          += ";";
                sTotalContent += ";";
            }
            sWellIDs      += dsWellData.getValue(iIndex, "s_platewellid");
            sRow          += dsWellData.getValue(iIndex, "rowval" );
            sCol          += dsWellData.getValue(iIndex, "colval" );
            sTotalContent += (( dsWellData.getBigDecimal( iIndex, "totalcontent", new BigDecimal(0)) ).doubleValue());
        } // end if for
    }

    // Function creates location content string lists (i.e. loc key id and cont key id)
    void createLocContentList(sapphire.accessor.QueryProcessor qpQuery){
        String sTempWellID  = "";
        sapphire.util.DataSet dsCont;
        int iIndex = 0;

        for (iIndex = 0; iIndex < saSPWellIDs.length; iIndex++){
            if (sTempWellID.length() > 0 ){
                sTempWellID += ",";
            }
            sTempWellID += "'" + saSPWellIDs[iIndex] + "'";
        }

        dsCont = getPlateLConentData(qpQuery, sTempWellID);

        if (dsCont.getRowCount() > 0){ // i.e. if container data..
            for (iIndex = 0; iIndex < dsCont.getRowCount(); iIndex++ ){ // loop through and get container data
                if (iIndex == 0){
                    sLocKeyID1List  = dsCont.getValue(iIndex, "lockeyid1");
                    sLocContentID   = dsCont.getValue(iIndex, "s_loccontentid");
                }
                else{
                    sLocKeyID1List  += ";" + dsCont.getValue(iIndex, "lockeyid1");
                    sLocContentID   += ";" + dsCont.getValue(iIndex, "s_loccontentid");
                }
            }
        }
        System.out.println("debug - " + sLocKeyID1List);
    }

    // Function build the initial html for the plate:
    String buildInitialPlateHTML(String sStyle){
        String sTempPlateLayoutHTML;
        int iIndex = 0;

        // Add main table start and plate title:
        sTempPlateLayoutHTML = "<table id=\"" + sPlateID + "_table\" class=\"plateHolder\" cellspacing=\"0\" cellpadding=\"8\"><tr><td>" +
                           "<span title=\"Highlight Plate\" name=\"" + sPlateID +
                           "_plate\" id=\"" + sPlateID +
                           "_plate\" onmouseover=\"mouseEnterText()\" onmouseout=\"mouseLeaveText()\" " +
                           "u_totalsrccols=\"" + iTotalCol + "\" u_totalsrcrows=\"" + iTotalRow + "\" " +
                           "onClick=\"highLightPlate()\">" + sShowPlateID + "</span>" +
                           "<table cellpadding=\"0\" cellspacing=\"0\"><tr><td " + sStyle + ">&nbsp;</td>";

        // Add Top row of Numbers:
        for (iIndex = 0; iIndex < iTotalCol; iIndex++){
            sTempPlateLayoutHTML += "<td align=\"center\" " + sStyle + "><span title=\"Select Column " + saCol[iIndex] +
                                "\" id=\"" + sPlateID + "_" + saCol[iIndex] + "\" col=\"" + saCol[iIndex] +
                                "\" onmouseover=\"mouseEnterText()\" onmouseout=\"mouseLeaveText()\" " +
                                "u_totalsrcrows=\"" + iTotalRow + "\" "+
                                "onClick=\"highLightCol()\">" + saCol[iIndex] + "</span></td>";
        }

        sTempPlateLayoutHTML += "</tr>"; // end previous row

        return sTempPlateLayoutHTML;
    }

    // Function builds plate html:
    String buildPlateHTML(){
        String sTempPlateLayoutHTML;
        int iHorizontal     = 0;
        int iVertical       = 0;
        int iColCount       = 1;
        int iRowCount       = 1;
        int iCount          = 0;
        int iWidth          = 28; // The diameter of the well
        int iSecIndex       = 0;
        int iIndex          = 0;
        int iTirIndex       = 0;
        int iMarkerIndex    = 0;
        String sWellImage   = "";
        String sTmpLocKeyID = "";
        String[] saTmpLoc;
        String sStyle       = "style=\"font-size:10pt\"";
        String sMarkedHint  = "";
        String sMarker      = "N";

        if (iTotalRow > 12){
            iWidth = 14; // if the rows is greater than 12 then half the width to fit
            sStyle = "style=\"font-size:5pt\"";
        }

        sTempPlateLayoutHTML = buildInitialPlateHTML(sStyle); // build initial html

        // Loop through rows:
        for (iIndex = 0; iIndex < iTotalRow; iIndex++){

            iColCount = 1;
            sTempPlateLayoutHTML += "<tr>";

            String sWellID = "";

            //System.out.println("Src Debug Well ID List   - " + sWellIDs);
            //System.out.println("Src Debug Loc Keyid List - " + sLocKeyID1List);

            //System.out.println("Src Debug LocConID Length - " + saLocContentID.length);
            //System.out.println("Src Debug Total Content Length  - " + saTotalContent.length);


            // Loop through columns for each row:
            for (iSecIndex = 0; iSecIndex < iTotalCol; iSecIndex++ ){
                sWellID     = saSPWellIDs[iCount];
                sMarkedHint = ""; // reset
                sMarker     = "N";

                // Assign the correct image for the type of Well:
                if ( containsString(sLocKeyID1List, sWellID) ) { // i.e. the id is found so filled
                    if (Double.valueOf(saTotalContent[iCount]).doubleValue() > 0.0){

                        if (containsString(sMarkedWells, sWellID)){
                            for (iMarkerIndex = 0; iMarkerIndex < saMarkedWells.length; iMarkerIndex++){
                                if (saMarkedWells[iMarkerIndex].equalsIgnoreCase(sWellID)){
                                    sMarkedHint =  saMarkedWellInfo[iMarkerIndex];

                                    break;
                                }
                            }
                            sWellImage = sMarkedWellImage;
                            sMarker    = "Y";
                        }
                        else{
                            sWellImage = sFilledWellImage;
                        }
                        sStatus    = "yellow";

                    }
                    else{
                        sWellImage = sUnusableWellImage;
                        if (lSelectUnavalable){
                            sStatus = "yellow";
                        }
                        else{
                            sStatus = "unusable";
                        }
                    }

                    // Below gets the location content id:
                    sTmpLocKeyID = "";
                    saTmpLoc = sLocKeyID1List.split(";");
                    for (iTirIndex = 0; iTirIndex < saTmpLoc.length; iTirIndex++){
                        if (sWellID.equalsIgnoreCase(saTmpLoc[iTirIndex])){
                            sTmpLocKeyID = saLocContentID[iTirIndex];
                        }
                    }

                } else {
                    sTmpLocKeyID = "";
                    sWellImage = sEmptyWellImage;
                    sStatus    = "empty";
                }

                // Add in the column text (i.e. a---f---etc)
                if (iSecIndex == 0) {
                    sTempPlateLayoutHTML += "<td align=\"left\" " + sStyle + "><span id=\"" +
                            sPlateID + "_" + iRowCount + "\" row=\"" + iRowCount + "\" " +
                            "\" onmouseover=\"mouseEnterText()\" onmouseout=\"mouseLeaveText()\" " +
                            "u_totalsrccols=\"" + iTotalCol + "\" "+
                            "onClick=\"highLightRow()\">" + saRow[iCount] +
                            "</span>&nbsp;</td>";
                }

                iVertical = iSecIndex * iTotalRow + iIndex; // vertical index = the current col x the total rows + the current row
                sTempPlateLayoutHTML += "<td class=\"well\"><img id=\"" + sPlateID + "\" hindex=\"" + iHorizontal +
                        "\" vindex=\"" + iVertical + "\" colid=\"" + sPlateID + iColCount + "\" col=\"" +
                        iColCount + "\" rowid=\"" + sPlateID + iRowCount + "\" row=\"" + iRowCount +
                        "\" content=\"" + saTotalContent[iCount] + "\" u_loccontentid=\"" + sTmpLocKeyID +
                        "\" src=\"" + sWellImage + "\" u_status=\"" + sStatus +
                        "\" alt=\"" + sWellID + " " + sMarkedHint + "\" u_wellid=\"" + sWellID +
                        "\" onMouseDown=\"doSelectWell()\" " +
                        "onMouseOver=\"mouseEnterWell(this, 'sourceinfo')\" onMouseOut=\"mouseLeaveWell(this, 'sourceinfo')\" width='" +
                        iWidth +"' u_marker='" + sMarker + "'></td>\n";
                iHorizontal++;
                iColCount++;
                iCount++;
            }
            iRowCount++;
            sTempPlateLayoutHTML += "</tr>";
        }

        sTempPlateLayoutHTML += "</table></td></tr></table>";

        return sTempPlateLayoutHTML;
    }

    private boolean containsString(String sTheString, String sTheSubString){
        String saTheStringArray[] = sTheString.split(";");
        int iIndex = 0;

        for (iIndex = 0; iIndex < saTheStringArray.length; iIndex++){
            if (saTheStringArray[iIndex].equalsIgnoreCase(sTheSubString)){
                return true;
            }
        }

        return false;
    }
%>

<%
    int iKeyIndex = 0;

    // Set/Reset Global Variables
    sKeyID1            = pageinfo.getProperty("keyid1");

    sMarkedWells       = pageinfo.getProperty( "markedwells" ); // used for tasks
    sMarkedWellInfo    = pageinfo.getProperty( "markedwellinfo" ); // used for tasks
    System.out.println(sMarkedWells);
    System.out.println(sMarkedWellInfo);

    lSelectUnavalable  = pageinfo.getProperty("selectun").equalsIgnoreCase("y");
    sPlateList         = "";
    sFilledWellImage   = "WEB-LIFESCI/pages/PlateTransfer/images/well28yellow.gif";
    sMarkedWellImage   = "WEB-LIFESCI/pages/PlateTransfer/images/well28marked.gif";
    sEmptyWellImage    = "WEB-LIFESCI/pages/PlateTransfer/images/well28empty.gif";
    sUnusableWellImage = "WEB-LIFESCI/pages/PlateTransfer/images/well28unusable.gif";

    if (sKeyID1.length() > 0){ // i.e. if a keyid is passed
        saKeyid1 = sKeyID1.split(";"); // split multiple keyids

        // extra for tasks
        if (sMarkedWells.length() > 0){
            saMarkedWells = sMarkedWells.split(";");
            if (sMarkedWellInfo.length() > 0){
                saMarkedWellInfo = sMarkedWellInfo.split(";");
            }
        }
        for (iKeyIndex = 0; iKeyIndex < saKeyid1.length; iKeyIndex++){ // loop through all keyids

            // Set/Reset Global Variables
            sPlateID          = "";
            sShowPlateID      = "";
            sWellIDs          = "";
            sRow              = "";
            sCol              = "";
            sTotalContent     = "";
            sPlateLayoutHTML  = "";
            sLocKeyID1List    = "";
            sLocContentID     = "";
            iTotalRow         = 0;
            iTotalCol         = 0;
            sStatus           = "empty";

            sapphire.accessor.QueryProcessor qpQuery;
            sapphire.util.DataSet dsWellData;
            int iTotalWells = 0;

            qpQuery = new sapphire.accessor.QueryProcessor(application.getInitParameter("nameserverlist"), pageinfo.getConnectionid());

            dsWellData = getPlateHTypeData(qpQuery, saKeyid1[iKeyIndex]);
            iTotalWells = dsWellData.getRowCount();

            if (iTotalWells > 0){ // i.e. if data was retrieved

                iTotalRow = dsWellData.getInt( 0, "numrows");
                iTotalCol = dsWellData.getInt( 0, "numcols");

                sSrcHolderTypeID = dsWellData.getValue(0, "s_holdertypeid"); // get the source plates holdertypeid :)

                // Build string lists of rows. wells, columns ect
                createDataLists(dsWellData);

                sPlateID     = saKeyid1[iKeyIndex].replace( '-', '0' );

                // Build list of plate ids that will be used to build js array for view only pages:
                if (sPlateList == ""){
                    sPlateList  += "'" + sPlateID + "'";
                }
                else{
                    sPlateList  += ", '" + sPlateID + "'";
                }
                // -----

                sShowPlateID = saKeyid1[iKeyIndex];

                saSPWellIDs  = sWellIDs.split(";");

                createLocContentList(qpQuery); // Build list of data from loc content table

                // Convert all strings of data to arrays:
                saRow          = sRow.split(";");
                saCol          = sCol.split(";");
                saTotalContent = sTotalContent.split(";");
                saLocContentID = sLocContentID.split(";");
                // ----------------

                sPlateLayoutHTML = buildPlateHTML();
            }
            out.println("<tr><td><div id='source" + iKeyIndex + "'>" + sPlateLayoutHTML + "</div></td></tr>");
        } // end of primary for
    } // end of primary if
%>
</table>
</center>
</form>

<script>
    saSrcPlateList = new Array(<%=sPlateList%>); // stores a js array of plates used in source frame
    sSrcHolderType = "<%=sSrcHolderTypeID%>"; // store the source plates holder type
</script>

</body>
</head>
</html>
</sapphire:page>
