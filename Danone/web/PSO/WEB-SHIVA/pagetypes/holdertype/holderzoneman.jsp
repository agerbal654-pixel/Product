<%@ page import="sapphire.xml.PropertyList,sapphire.xml.PropertyListCollection"%>
<%@ page import="java.util.*,java.math.*,sapphire.xml.PropertyList,sapphire.xml.PropertyListCollection"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<!--
 *  Copyright (c) 2003 LabVantage. All rights reserved.<BR>
 *
 *  $Author: dsoares $
 *
 *  $Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-SHIVA/pagetypes/holdertype/holderzoneman.jsp,v $
 *  $Revision: 1.1.1.1 $
 *  $Date: 2021/07/30 07:15:02 $
 *  $State: Exp $
 *
 *  $Id: holderzoneman.jsp,v 1.1.1.1 2021/07/30 07:15:02 dsoares Exp $
 *
 *  Owner:  Henry Zhuang
 *  Purpose:
-->

<sapphire:page layout="${layout.objectname}">

<%
sapphire.accessor.QueryProcessor qp = pageinfo.getQueryProcessor();
sapphire.accessor.ActionProcessor ap = pageinfo.getActionProcessor();
sapphire.util.DataSet ds = null;

String mode = pageinfo.getProperty("mode");

if (mode.equalsIgnoreCase("doit")){
	String errormsg = "", sql = "";
	String actionFlag = pageinfo.getProperty("actflag");
	String holdertypeid = "", holderzoneid = "", holderzonedesc = "",
            zonetype = "", oldcontkeyid1 = "", oldlockeyid1 = "", alllocid = "";

	java.util.HashMap properties = new java.util.HashMap(request.getParameterMap());
	if ( properties != null ) {
		holdertypeid = pageinfo.getProperty( "holdertypeid" );
		zonetype = pageinfo.getProperty( "newzonetype" );

        sql = "select zonetype from s_holderzone where holdertypeid='"
                + holdertypeid + "' and zonetype='" + zonetype + "'";
		ds = qp.getSqlDataSet( sql );
		if (ds.getRowCount() > 0 ) {
			errormsg = "Zone type, <font color=red>" + zonetype + "</font>, for Holder Type, <font color=red>"
                    + holdertypeid + "</font>, is in database, please choose a different one!!!";
		} else {
			java.util.Set keys = properties.keySet();
			if ( actionFlag.equals( "NewZone" ) ) {
				try {
					sapphire.util.ActionBlock ab = new sapphire.util.ActionBlock();
					ab.setAction( "addHolderZone", "AddSDI", "1" );
					ab.setActionProperty( "addHolderZone", "sdcid", "HolderZone" );
					for ( java.util.Iterator iterator = keys.iterator(); iterator.hasNext(); ) {
						String propertyid = (String)iterator.next();
						if ( propertyid.length() > 0) {
							ab.setActionProperty( "addHolderZone", propertyid, pageinfo.getProperty( propertyid ) );
						}
					}
					ab.setActionProperty( "addHolderZone", "zonetype", pageinfo.getProperty( "newzonetype" ) );
					ap.processActionBlock( ab );
				    holderzoneid = ab.getActionProperty( "addHolderZone", "newkeyid1" );
				} catch ( sapphire.accessor.ActionException ae ) {
					errormsg = "Failed to process the login.<br>" + ap.getErrorStack( "<br>" );
				}
			} else if ( actionFlag.equals( "EditZone" ) ) {
				holderzoneid = pageinfo.getProperty( "holderzone" );
				holderzonedesc = pageinfo.getProperty( "editzonedesc" );
                sql = "select s_holderzoneid from s_holderzone where holdertypeid='"
                        + holdertypeid + "' and zonetype='All locations'";
				ds = qp.getSqlDataSet( sql );
				alllocid = ds.getValue( 0, "s_holderzoneid" );
				try  {
					sapphire.util.ActionBlock ab = new sapphire.util.ActionBlock();
					ab.setAction( "editHolderZone", "EditSDI", "1" );
					ab.setActionProperty( "editHolderZone", "sdcid", "HolderZone" );
					ab.setActionProperty( "editHolderZone", "keyid1", holderzoneid );
					ab.setActionProperty( "editHolderZone", "holderzonedesc", holderzonedesc );
					ap.processActionBlock( ab );
				} catch ( sapphire.accessor.ActionException ae ) {
				}

				ds = qp.getSqlDataSet( "select s_holderlocid from s_holderloc where holderzoneid='" + holderzoneid + "'" );
				for ( int i = 0; i < ds.getRowCount(); i++ ) {
					oldlockeyid1 += ds.getValue( i, "s_holderlocid" ) + ";";
				}
				oldlockeyid1 = oldlockeyid1.substring(0, oldlockeyid1.length()-1);

				try  {
					sapphire.util.ActionBlock ab = new sapphire.util.ActionBlock();
					ab.setAction( "editHolderLoc", "EditSDI", "1" );
					ab.setActionProperty( "editHolderLoc", "sdcid", "HolderLoc" );
					ab.setActionProperty( "editHolderLoc", "keyid1", oldlockeyid1 );
					ab.setActionProperty( "editHolderLoc", "holderzoneid", alllocid );
					ap.processActionBlock( ab );
				} catch ( sapphire.accessor.ActionException ae ) {
				}

	      	}

	      	String lockeyid1 = pageinfo.getProperty( "lockeyid1" );
			try  {
				sapphire.util.ActionBlock ab = new sapphire.util.ActionBlock();
				ab.setAction( "editHolderLoc", "EditSDI", "1" );
				ab.setActionProperty( "editHolderLoc", "sdcid", "HolderLoc" );
				ab.setActionProperty( "editHolderLoc", "keyid1", lockeyid1 );
				ab.setActionProperty( "editHolderLoc", "holderzoneid", holderzoneid );
				ap.processActionBlock( ab );
			} catch ( sapphire.accessor.ActionException ae ) {
                out.println("editHolderLoc Failed!");
			}
		}
    } else {
    }
} else {
}
%>

<%!
    class StandardButtonProps {
        private String buttonText;
        private String action;
        private String imagePath;
        public  StandardButtonProps( String buttonText, String action, String imagePath ) {
            this.buttonText = buttonText;
            this.action = action;
            this.imagePath = imagePath;
        }
        public String getText() {
            return this.buttonText;
        }
        public String getAction() {
            return this.action;
        }
        public String getImagePath() {
            return this.imagePath;
        }
        public void setButtonText( String buttonText ) {
            this.buttonText = buttonText;
        }
        public void setAction( String action ) {
            this.action = action;
        }
        public void setImagePath( String imagePath ) {
            this.imagePath = imagePath;
        }
        public String toString() {
            return "ButtonText: "+this.buttonText+"  Action: "+this.action+" ImagePath: "+this.imagePath;
        }
    }

    StandardButtonProps addButton = new StandardButtonProps("Add","addSDI","WEB-LIFESCI/pagetypes/list/images/add.gif");
    StandardButtonProps editButton = new StandardButtonProps("Edit","editSDI","WEB-LIFESCI/pagetypes/list/images/edit.gif");
    StandardButtonProps copyButton = new StandardButtonProps("Copy","copySDI","WEB-LIFESCI/pagetypes/list/images/copy.gif");
    StandardButtonProps viewButton = new StandardButtonProps("View","viewSDI","WEB-LIFESCI/pagetypes/list/images/view.gif");
    StandardButtonProps deleteButton = new StandardButtonProps("Delete","deleteSDI","WEB-LIFESCI/pagetypes/list/images/delete.gif");

    HashMap standardButtons = new HashMap();

    {
        standardButtons.put("Add",addButton);
        standardButtons.put("Edit",editButton);
        standardButtons.put("Copy",copyButton);
        standardButtons.put("View",viewButton);
        standardButtons.put("Delete",deleteButton);
    }

    StandardButtonProps standardButtonProps;
    String standardButtonType;
    String standardButtonText;
    String standardButtonAction;
    String standardButtonImage;
    String standardButtonTarget;
%>


<!-- -->
<sapphire:pagecontent name="operations">
    <c:if test="${not empty advancedtoolbar}">
        <c:set target="${advancedtoolbar}" property="rendermode" value="operation"/>
        <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar" />
    </c:if>
</sapphire:pagecontent>
<!-- -->

<sapphire:pagecontent name="content">
    <script>
        var pagedataPage = '<c:out value="${pagedata.page}"/>';
        var returnToListPage = '<c:out value="${pagedata.returntolistpage}"/>';
    </script>
<table border="0" cellspacing="0" cellpadding="0" width="100%" height="50">
<tr  class="pagebuttonsection" height="22">
<td colspan="2">
    <table border="0" cellpadding="0" cellspacing="0" width="100%">
        <tr>
            <td colspan="2" align="left" valign="top">
                <table border=0  width=100%><!--wrapper table-->
                    <!-- page title -->
                    <tr height=30>
                    <td valign=top width=10%>
                        <table border=0 cellspacing=0 cellpadding=0 width=100%><!--title and showsearch table-->
                            <tr height=30><td class=layout_pagetitle nowrap><c:out value="${pagedata.title}"/></td></tr>
                        </table>
                    </td>

                    <td>
                        <c:if test="${not empty advancedtoolbar}">
                        <table><tr><td>
                            <c:set target="${advancedtoolbar}" property="rendermode" value="button"/>
                            <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar" />
                         </td></tr></table>
                        </c:if>
                    </td>
                    <td width="*">&nbsp; </td>
                    </tr>
                </table>
            </td>
        </tr>
    </table>
</td>
</tr>
</table>


<script language="JavaScript" src="WEB-LIFESCI/scripts/hti.js"></script>

<%
String keyid1 = pageinfo.getProperty( "keyid1" );
String pfix = "well";
String bcolor = "WEB-LIFESCI/images/" + pfix + "bg.gif";
%>

<script language="javascript">
well96 = new Image; well96.src = "WEB-LIFESCI/images/well_96.gif";
wellh96 = new Image; wellh96.src = "WEB-LIFESCI/images/well_96_sel.gif";
welld96 = new Image; welld96.src = "WEB-LIFESCI/images/well_96_dis.gif";
well384 = new Image; well384.src = "WEB-LIFESCI/images/well_384.gif";
wellh384 = new Image; wellh384.src = "WEB-LIFESCI/images/well_384_sel.gif";
welld384 = new Image; welld384.src = "WEB-LIFESCI/images/well_384_dis.gif";
//well1536 = new Image; well1536.src = "WEB-LIFESCI/images/well_1536.gif";
//wellh1536 = new Image; wellh1536.src = "WEB-LIFESCI/images/well_1536_sel.gif";
//welld1536 = new Image; welld1536.src = "WEB-LIFESCI/images/well_1536_dis.gif";
well1536 = new Image; well1536.src = "WEB-LIFESCI/images/well_384.gif";
wellh1536 = new Image; wellh1536.src = "WEB-LIFESCI/images/well_384_sel.gif";
welld1536 = new Image; welld1536.src = "WEB-LIFESCI/images/well_384_dis.gif";
lane20 = new Image; lane20.src = "WEB-LIFESCI/images/lane_20.gif";
laneh20 = new Image; laneh20.src = "WEB-LIFESCI/images/lane_20_sel.gif";
laned20 = new Image; laned20.src = "WEB-LIFESCI/images/lane_20_dis.gif";

/*
spot4 = new Image; spot4.src = "WEB-LIFESCI/images/spot_4.gif";
spoth4 = new Image; spoth4.src = "WEB-LIFESCI/images/spot_4_sel.gif";
spotd4 = new Image; spotd4.src = "WEB-LIFESCI/images/spot_4_dis.gif";
*/

spot4 = new Image; spot4.src = "WEB-LIFESCI/images/well_384.gif";
spoth4 = new Image; spoth4.src = "WEB-LIFESCI/images/well_384_sel.gif";
spotd4 = new Image; spotd4.src = "WEB-LIFESCI/images/well_384_dis.gif";


var pfix = "<%=pfix%>";
var bcolor = "WEB-LIFESCI/images/" + pfix + "bg.gif";
var count = 0;
var edit = 0;

function glowA(x,y) { x.src=eval(y+'.src'); }
function glowB(x,y) { document.images[x].src=eval(y+'.src'); }
function selectRowCol(rc,RC,n,img) {
    for ( i=0; i<n; i++ ) {
        if ( newzonediv.style.display == "block" )
            if ( eval('document.loc' + i + '.' + RC ) == rc )
                if ( eval('document.loc' + i + '.zonetype') == 'All locations' )
                    if (eval("document.loc" + i + ".src") == eval(pfix + img + ".src"))
                        eval("glowB('loc" + i +"', '" + pfix + "h" + img + "')");
                    else
                        eval("glowB('loc" + i +"', '" + pfix + img + "')");
    }
}

function init(zc,lc,img) {
    if (zc == null || zc == "" ) {
    } else {
        getInfo(zc,lc,img);
    }
}

function getInfo(x,n,img) {
    editbuttondiv.style.display = "block";
    showHolderZone(eval( 'itemadd.zonetype' + x + '.value' ), n,img);
    document.all( "holderzonediv" ).innerHTML = eval( 'itemadd.holderzone' + x + '.value' );
    document.all( "zonetypediv" ).innerHTML = eval( 'itemadd.zonetype' + x + '.value' );
    document.all( "zonedescdiv" ).innerHTML = eval( 'itemadd.holderzonedesc' + x + '.value' );
    if ( document.all( "zonedescdiv" ).innerHTML == "" ) document.all( "zonedescdiv" ).innerHTML = "&nbsp;";
    itemadd.holderzone.value = eval( 'itemadd.holderzone' + x + '.value' );
}

function setLocation(obj,img) {
    if ( newzonediv.style.display == "block" ) {
        if ( obj.zonetype == 'All locations' || obj.src != eval(pfix + "d" + img + ".src") ) {
            if ( obj.src == eval(pfix + img + '.src') ) {
                glowA(obj, pfix + "h" + img);
            } else {
                glowA(obj, pfix + img);
            }
        } else {
            alert('This location has been used by other zone!');
        }
    }
}

function getLocation(n,img,act) {
    var loc = 0;
    var msg = "";
    var page = "";
    page = "HolderZoneCreate";

    if ( act == "new" && itemadd.newzonetype.value == "" ) {
        msg = "There is no zone type available!";
    }

    var lockeyid1 = "";
    for ( var i=0; i<n; i++) {
        if (eval("document.loc" + i + ".src") == eval(pfix + "h" + img + ".src")) {
            if (lockeyid1.length>0) lockeyid1 += ";";
            lockeyid1 += eval("document.loc" + i + ".locid");
            loc++;
        }
    }
    itemadd.lockeyid1.value = lockeyid1;

    if ( loc == 0 ) {
        msg = "Please select locations for new holder zone!";
    }

    if ( msg.length > 0 ) {
        alert( msg );
        return;
    } else {
        itemadd.action = "rc?command=page&page=" + page;
        itemadd.submit();
    }
}

function showHolderZone(zone,n,img) {
    resetAll( n, img );
    for ( var i=0; i<n; i++) {
        if (eval('document.loc' + i + '.zonetype') == zone) {
            eval("glowB('loc" + i +"', '" + pfix + "h" + img + "')");
        }
    }
}

function resetAll(n,img) {
    for ( var i=0; i<n; i++ ) {
        if ( eval('document.loc' + i + '.zonetype') == "All locations" ) {
            eval("glowB('loc" + i +"', '" + pfix + img + "')");
        } else {
            eval("glowB('loc" + i +"', '" + pfix + "d" + img + "')");
        }
    }
    document.all( "holderzonediv" ).innerHTML = "&nbsp;";
    document.all( "zonetypediv" ).innerHTML = "&nbsp;";
    document.all( "zonedescdiv" ).innerHTML = "&nbsp;";
    itemadd.reset();
}

function changeDiv(div) {
    if ( showzonediv.style.display == "block" && div == "add" ) {
        showzonediv.style.display = "none";
        newzonediv.style.display = "block";
     viewbuttondiv.style.display = "block";
     addbuttondiv.style.display = "none";
        newzonetypediv.style.display = "block";
        newzonedescdiv.style.display = "block";
        editzonetypediv.style.display = "none";
        editzonedescdiv.style.display = "none";
        createbuttondiv.style.display = "block";
        savebuttondiv.style.display = "none";
    } else if ( showzonediv.style.display == "block" && div == "edit" ) {
        showzonediv.style.display = "none";
        newzonediv.style.display = "block";
     viewbuttondiv.style.display = "block";
     addbuttondiv.style.display = "none";
        newzonetypediv.style.display = "none";
        newzonedescdiv.style.display = "none";
        editzonetypediv.style.display = "block";
        editzonedescdiv.style.display = "block";
        createbuttondiv.style.display = "none";
        savebuttondiv.style.display = "block";
        editCurrZone();
    } else if ( newzonediv.style.display == "block" && div == "view" ) {
        showzonediv.style.display = "block";
        newzonediv.style.display = "none";
    viewbuttondiv.style.display = "none";
    addbuttondiv.style.display = "block";
    }
    editbuttondiv.style.display = "none";
}

function editCurrZone() {
    document.all( "editzonetypediv" ).innerHTML = "<input type='text' name='editzonetype' readonly style='background-color:#DDDDDD' value='" + document.all( "zonetypediv" ).innerHTML + "'>";
    document.all( "editzonedescdiv" ).innerHTML = "<input type='text' name='editzonedesc' maxlength='80' value='" + document.all( "zonedescdiv" ).innerHTML + "'>";
}
</script>


<%
String imgsize = "", selectunits = "";
int mri = 0;
int mci = 0;
int ri = 0;
int ci = 0;
int loccount = 0;
String holdersdcid = "";
String locsdcid = "";

sapphire.util.DataSet ds0 = qp.getSqlDataSet( "select unitsid from units order by unitsid" );
for ( int i = 0; i < ds0.getRowCount(); i++ ) {
    selectunits += ds0.getValue( i, "unitsid" ) + ",";
}

sapphire.util.DataSet ds1 = qp.getSqlDataSet( "select nummetarows, nummetacols, numrows, numcols, loccount, holdersdcid, maxamount, maxamountunits, locationsdcid from s_holdertype where s_holdertypeid='" + keyid1 + "' " );

mri = ds1.getInt( 0, "nummetarows" );
mci = ds1.getInt( 0, "nummetacols" );
ri = ds1.getInt( 0, "numrows" );
ci = ds1.getInt( 0, "numcols" );
loccount = ds1.getInt( 0, "loccount" );
holdersdcid = ds1.getValue( 0, "holdersdcid" );
locsdcid = ds1.getValue( 0, "locationsdcid" );
if ( pfix.equals( "well" ) ) {
    if ( loccount <= 96 ) {
        imgsize = "96";
    } else if ( loccount > 384 ) {
        //imgsize = "1536";
		imgsize = "384";
	} else {
        imgsize = "384";
    }
} else if ( pfix.equals( "lane" ) ) {
    imgsize = "20";
} else if ( pfix.equals( "spot" ) ) {
    //imgsize = "4";
	imgsize="384";
}
%>

<table border="0" cellpadding="0" cellspacing="5"><tr><td valign="top">
<sapphire:tab id="maintform" width="100" bodywidth="*" highlight="true" expanded="true" expandable="true" text="Holder Type: ${pagedata.keyid1}">

<form id="itemadd" name="itemadd" method="post" action="rc?command=page&page=HolderZoneCreate">
<input type="hidden" name="mode" >
<input type="hidden" name="returntolistpage" value='<c:out value="${pagedata.returntolistpage}"/>' >
<input type="hidden" name="actflag" >
<input type="hidden" name="param0" value="<%=pfix%>">
<input type="hidden" name="keyid1" id="keyid1" value="<%=keyid1%>">
<input type="hidden" name="holdertypeid" id="holdertypeid" value="<%=keyid1%>">
<input type="hidden" name="lockeyid1" value="">

<table border="0" cellpadding="0" cellspacing="0"><tr><td valign="top">

<table border="0" cellpadding="0" cellspacing="2">

<%
out.println( "<tr><td>" );
if ( mri > 1 || mci > 1 ) {
    out.println( "<table border='0' cellpadding='0' cellspacing='10' background='" + bcolor + "' bgcolor='#D6D3CE'><tr><td>" );
    out.println( "<table border='0' cellpadding='0' cellspacing='4'>" );
    out.println( "<tr><td>&nbsp</td>" );
    for ( int i = 1; i<=mci; i++ ) {
        out.println( "<td class=\"font" + imgsize + "\"><center><font color=#000000><b>Meta Column: " + String.valueOf( i ) + "</font></center></td>" );
    }
    out.println( "</tr>" );

    String sHolderZoneID = "", sZoneType = "", sHolderLocID = "", row = "";
    String metarowvalue = "0", metacolvalue = "0", colvalue = "0";
    int rowcount = 0, iCol, startCol = 1, endCol = ci;// , metarow = 0, metacol = 0, col = 0
    sapphire.util.DataSet ds2 = qp.getSqlDataSet( "select z.s_holderzoneid, z.zonetype, l.s_holderlocid, l.metarow, l.metacol, l.rowval, l.colval from s_holderzone z, s_holderloc l where z.holdertypeid='" + keyid1 + "' and l.holderzoneid=z.s_holderzoneid order by l.metarow, l.metacol, l.rowval, TO_NUMBER(l.colval)" );
    for ( int i = 0; i < ds2.getRowCount(); i++ ) {
        sHolderZoneID = ds2.getValue( i, "s_holderzoneid" );
        sZoneType = ds2.getValue( i, "zonetype" );
        sHolderLocID = ds2.getValue( i, "s_holderlocid" );
        metarowvalue = ds2.getValue( i, "metarow" );
        metacolvalue = ds2.getValue( i, "metacol" );
        row = ds2.getValue( i, "rowval" );
        colvalue = ds2.getValue( i, "colval" );
	Integer col = new Integer(colvalue);
	Integer metarow = new Integer(metarowvalue);
        Integer metacol = new Integer(metacolvalue);
        if ( metacol.intValue() == 1 && col.intValue() == 1 && rowcount % ri == 0 ) {
            out.println( "<tr><td class=\"font" + imgsize + "\"><font color=#000000><b>" + metarow + "</font></td><td><table border='0' cellpadding='0' cellspacing='0'>" );
        } else if ( col.intValue() == 1 && rowcount % ri == 0 ) {
            out.println( "<td><table border='0' cellpadding='0' cellspacing='0'>" );
        }

        if ( col.intValue() == 1 && rowcount % ri == 0 ) {
            out.println( "<tr><td>&nbsp</td>" );
            for ( int j = 1; j<=ci; j++ ) {
                out.println( "<td class=\"font" + imgsize + "\"><a STYLE=\"text-decoration:none\" href=\"#\" onClick=\"selectRowCol('" + String.valueOf( j ) + "','col'," + String.valueOf(mri*mci*ri*ci) + ",'" + imgsize + "')\"><font color=#000000><b>" + String.valueOf( j ) + "</font></a></td>" );
            }
            out.println( "</tr" );
        }

        if( col.intValue() == startCol ) {
            out.println( "<tr><td class=\"font" + imgsize + "\"><a STYLE=\"text-decoration:none\" href=\"#\" onClick=\"selectRowCol('" + row + "','row'," + String.valueOf(mri*mci*ri*ci) + ",'" + imgsize + "')\"><font color=#000000><b>" + row + "</font></a></td>" );
            rowcount++;
        }

        String newzonetype = "";
        sapphire.util.DataSet ds5 = qp.getSqlDataSet( "select z.zonetype from s_holderzone z, s_holderloc l where l.s_holderlocid='" + sHolderLocID + "' and l.holderzoneid=z.s_holderzoneid" );
        if ( ds5.getRowCount()>0 ) {
            newzonetype = ds5.getValue( 0, "zonetype" );
        } else {
            //newzonetype = "All locations";
        }

        String sMsg = "";

        if ( newzonetype.equals( "All locations" ) ) {
            out.println( "<td><img name='" + row + String.valueOf( col ) + "' id='loc" + String.valueOf( i ) + "' alt='" + row + String.valueOf( col ) + "' class='" + row + String.valueOf( col ) + "' zonetype='" + newzonetype + "' mrow='" + String.valueOf( metarow ) + "' mcol='" + String.valueOf( metacol ) + "' row='" + row + "' col='" + String.valueOf( col ) + "' onClick='setLocation(this,\"" + imgsize + "\")' locid='" + sHolderLocID + "' datacols='3' contentcols='2' src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + ".gif'/></td>" );
        } else {
            out.println( "<td><img name='" + row + String.valueOf( col ) + "' id='loc" + String.valueOf( i ) + "' alt='" + row + String.valueOf( col ) + "' class='" + row + String.valueOf( col ) + "' zonetype='" + newzonetype + "' mrow='" + String.valueOf( metarow ) + "' mcol='" + String.valueOf( metacol ) + "' row='" + row + "' col='" + String.valueOf( col ) + "' onClick='setLocation(this,\"" + imgsize + "\")' locid='" + sHolderLocID + "' datacols='3' contentcols='2' src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + "_dis.gif'/></td>" );
        }
        if( col.intValue() == endCol ) {
            out.println( "</tr>" );
        }


        if ( metacol.intValue() == mci && col.intValue() == ci && rowcount % ri == 0) {
            out.println( "</table></td></tr>" );
        } else if ( col.intValue() == ci && rowcount % ri == 0) {
            out.println( "</table></td>" );
        }
    }
    out.println( "</table></td></tr></table>" );

} else {


  out.println( "<table border='0' cellpadding='0' cellspacing='10' background='" + bcolor + "' bgcolor='#D6D3CE'><tr><td>" );
  out.println( "<table border='0' cellpadding='0' cellspacing='0'>" );

  out.println( "<tr><td>&nbsp</td>" );
  for ( int i = 1; i<=ci; i++ ) {
  	if (ci == 96){
    	out.println( "<td class=\"font" + imgsize + "\"><a STYLE=\"text-decoration:none\" href=\"#\" onClick=\"selectRowCol('" + String.valueOf( i ) + "','col'," + String.valueOf(mri*mci*ri*ci) + ",'" + imgsize + "')\"><font color=#000000>&nbsp&nbsp<b>" + String.valueOf( i ) + "<b></font></a></td>" );
	}
	else {
		out.println( "<td class=\"font" + imgsize + "\"><a STYLE=\"text-decoration:none\" href=\"#\" onClick=\"selectRowCol('" + String.valueOf( i ) + "','col'," + String.valueOf(mri*mci*ri*ci) + ",'" + imgsize + "')\"><font color=#000000><b>" + String.valueOf( i ) + "<b></font></a></td>" );
	}
  }
  out.println( "</tr" );

  String sHolderZoneID = "", sZoneType = "", sHolderLocID = "", row = "" ;
  String metarowvalue = "0", metacolvalue = "0", colvalue="0";
  int  iCol, startCol = 1, endCol = ci;//, col = 0, metarow = 0, metacol = 0;

  sapphire.util.DataSet ds2 = qp.getSqlDataSet( "select z.s_holderzoneid, z.zonetype, l.s_holderlocid, l.metarow, l.metacol, l.rowval, l.colval from s_holderzone z, s_holderloc l where z.holdertypeid='" + keyid1 + "' and l.holderzoneid=z.s_holderzoneid order by l.metarow, l.metacol, l.rowval, TO_NUMBER(l.colval)" );

  for ( int i = 0; i < ds2.getRowCount(); i++ ) {

    sHolderZoneID = ds2.getValue( i, "s_holderzoneid" );
    sZoneType = ds2.getValue( i, "zonetype" );
    sHolderLocID = ds2.getValue( i, "s_holderlocid" );
    metarowvalue = ds2.getValue( i, "metarow" );
    metacolvalue = ds2.getValue( i, "metacol" );
    row = ds2.getValue( i, "rowval" );
    colvalue = ds2.getValue( i, "colval" );
    Integer col = new Integer(colvalue);
    Integer metarow = new Integer(metarowvalue);
    Integer metacol = new Integer(metacolvalue);
    if( col.intValue() == startCol ) {
      out.println( "<tr><td class=\"font" + imgsize + "\"><a STYLE=\"text-decoration:none\" href=\"#\" onClick=\"selectRowCol('" + row + "','row'," + String.valueOf(mri*mci*ri*ci) + ",'" + imgsize + "')\"><font color=#000000><b>" + row + "</b></font></a></td>" );
    }

    String newzonetype = "";
    sapphire.util.DataSet ds5 = qp.getSqlDataSet( "select z.zonetype from s_holderzone z, s_holderloc l where l.s_holderlocid='" + sHolderLocID + "' and l.holderzoneid=z.s_holderzoneid" );
    if ( ds5.getRowCount()>0 ) {
      newzonetype = ds5.getValue( 0, "zonetype" );
    } else {
      //newzonetype = "All locations";
    }

    String sMsg = "";

    if ( newzonetype.equals( "All locations" ) ) {
      out.println( "<td><img name='" + row + String.valueOf( col ) + "' id='loc" + String.valueOf( i ) + "' alt='" + row + String.valueOf( col ) + "' class='" + row + String.valueOf( col ) + "' zonetype='" + newzonetype + "' mrow='" + String.valueOf( metarow ) + "' mcol='" + String.valueOf( metacol ) + "' row='" + row + "' col='" + String.valueOf( col ) + "' onClick='setLocation(this,\"" + imgsize + "\")' locid='" + sHolderLocID + "' datacols='3' contentcols='2' src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + ".gif'/></td>" );
    } else {
      out.println( "<td><img name='" + row + String.valueOf( col ) + "' id='loc" + String.valueOf( i ) + "' alt='" + row + String.valueOf( col ) + "' class='" + row + String.valueOf( col ) + "' zonetype='" + newzonetype + "' mrow='" + String.valueOf( metarow ) + "' mcol='" + String.valueOf( metacol ) + "' row='" + row + "' col='" + String.valueOf( col ) + "' onClick='setLocation(this,\"" + imgsize + "\")' locid='" + sHolderLocID + "' datacols='3' contentcols='2' src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + "_dis.gif'/></td>" );
    }
    //out.println("Col Value = " + col + " End Col = " + endCol);
    if( col.intValue() == endCol ) {
      out.println( "</tr>" );
    }
  
  }

  out.println( "</table></td></tr></table>" );


 }

  out.println( "</td></tr><tr><td background=" + bcolor + " bgcolor=#D6D3CE valign=top><img src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + ".gif'/ border=0>&nbsp;Available&nbsp;" );
  out.println( "<img src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + "_sel.gif'/ border=0>&nbsp;Selected&nbsp;" );
  out.println( "<img src='WEB-LIFESCI/images/" + pfix + "_" + imgsize + "_dis.gif'/ border=0>&nbsp;Occupied" );
  out.println( "</td></tr></table>" );

%>

  </td><td valign="top">

  <table id="loctable" border="0" cellpadding="2" cellspacing="0" width="300">
    <tr>
      <td>

<%

  String zonetypes = "";
  int zonecount = 0;

  sapphire.util.DataSet ds3 = qp.getSqlDataSet( "select s_holderzoneid, holderzonedesc, zonetype from s_holderzone where lower(holdertypeid) = lower('" + keyid1 + "') and not zonetype='All locations' order by s_holderzoneid" );
  for ( int z = 0; z < ds3.getRowCount(); z++ ) {

    String zid = "", zdesc = "", ztype = "", requiredstr = "";

    // Get the holder Zone info
    zid = ds3.getValue( z, "s_holderzoneid" );
    zdesc = ds3.getValue( z, "holderzonedesc" );
    ztype = ds3.getValue( z, "zonetype" );
    if ( zdesc == null ) zdesc = "";
    zonetypes += "<input type='hidden' name='holderzone" + z + "' value='" + zid + "'>";
    zonetypes += "<input type='hidden' name='holderzonedesc" + z + "' value='" + zdesc + "'>";
    zonetypes += "<input type='hidden' name='zonetype" + z + "' value='" + ztype + "'>";
    zonetypes += "<a href='#' onClick='getInfo(" + z + ", " + loccount + ", " + imgsize + ")'>" + ztype + "</a>  ";
  }
  zonecount = ds3.getRowCount();
%>

      <input type="hidden" name="holderzone" value="">
    </td>
  </tr>
  <tr>
    <td>

<div id="showzonediv" style="display:block">
<table border="0" cellpadding="0" cellspacing="0" width="300">
  <tr>
    <td><b>View Holder Zone:<br>&nbsp;<br></b></td>
  </tr>
  <tr>
    <td><%=zonetypes%><br>&nbsp;<br></td>
  </tr>
</table>
<table id="loctable" border="1" bordercolor="#B0C4DE" cellpadding="2" cellspacing="0" width="300">
  <tr>
    <td height="28%" width="75" bgcolor="#B0C4DE">Holder Zone:</td>
    <td height="28%" width="200"><div id="holderzonediv">&nbsp;</div></td>
  </tr>
  <tr>
    <td height="28%" bgcolor="#B0C4DE">Description:</td>
    <td height="28%"><div id="zonedescdiv">&nbsp;</div></td>
  </tr>
  <tr>
    <td height="28%" bgcolor="#B0C4DE">Zone Type:</td>
    <td height="28%"><div id="zonetypediv">&nbsp;</div></td>
  </tr>
</table>
<p>&nbsp;<P>
<!--
<table border="0">
	<tr valign="top">
	    <td><sapphire:button id="Edit Zone" text="Edit Zone" img="WEB-LIFESCI/images/save.gif" action="editZone();" /></td>
	</tr>
</table>
-->
</div>

<div id="newzonediv" style="display:none">
<!-- new zone input form begin -->
<table border="0" cellpadding="0" cellspacing="0" width="300">
  <tr>
    <td><b>Add Holder Zone:<br>&nbsp;<br></b></td>
  </tr>
</table>
<table border="0" cellpadding="0" cellspacing="0" width="300">
  <tr>
    <td align="right" valign="top">Zone Type &nbsp;</td>
    <td>

      <div id="newzonetypediv" style="display:block">
      <select name="newzonetype" >
        <sapphire:reftype reftypeid="ZoneType" selected="Blanks">
        <sapphire:reftyperow>
        <script>
        var match = 0;
        var zonetype = '<sapphire:reftypevalue />';
        for (i=0; i<<%=zonecount%>; i++) {
          if ( eval('itemadd.zonetype' + i + '.value') == zonetype ) { match++; }
        }
        if ( zonetype == 'All locations' ) { match++; }
        if ( match == 0 ) {
          document.write("<option value='<sapphire:reftypevalue />' <sapphire:reftypeselected />> <sapphire:reftypevalue /> </option>");
        }
        </script>
        </sapphire:reftyperow>
        </sapphire:reftype>
      </select>
      </div>

      <div id="editzonetypediv" style="display:none">
      &nbsp;
      </div>

    </td>
  </tr>
  <tr>
    <td align="right" valign="top">Description &nbsp;</td>
    <td>
      <div id="newzonedescdiv" style="display:block"><input type="text" name="holderzonedesc" maxlength="80" value=""></div>
      <div id="editzonedescdiv">&nbsp;</div>
    </td>
  </tr>
  <tr>
    <td colspan="2">
    <p>&nbsp;<P>
		<div id="createbuttondiv" style="display:none">
		<table border="0">
		<tr valign="top">
		<td><sapphire:button id="Create" text="Create" img="WEB-LIFESCI/images/save.gif" action="createZone();" /></td>
		<td><sapphire:button id="Reset" text="Reset" img="WEB-LIFESCI/images/save.gif" action="resetZone();" /></td>
		</tr>
		</table>
		</div>

		<div id="savebuttondiv" style="display:none">
		<table border="0">
		<tr valign="top">
		<td><sapphire:button id="Save" text="Save" img="WEB-LIFESCI/images/save.gif" action="saveAll();" /></td>
		<td><sapphire:button id="Reset" text="Reset" img="WEB-LIFESCI/images/save.gif" action="cancelAll();" /></td>
		</tr>
		</table>
		</div>

    </td>
  </tr>
</table>
<!-- new zone input form end -->
</div>


    <td>
  </tr>
</table>

</td></tr></table>


<div id="viewbuttondiv" style="display:none">
<table border="0">
  <tr valign="top">
    <td>

	<sapphire:button id="View Zone" text="View Zone" img="WEB-LIFESCI/images/save.gif" action="viewZone()" />

    </td>
  </tr>
</table>
</div>

<table border="0">
<tr valign="top">
<td>
	<div id="addbuttondiv" style="display:block">
	<table border="0">
	<tr valign="top">
	<td><sapphire:button id="Add Zone" text="Add Zone" img="WEB-LIFESCI/images/save.gif" action="addZone()" /></td>
	</tr>
	</table>
	</div>
</td><td>
	<div id="editbuttondiv" style="display:none">
	<table border="0">
	<tr valign="top">
	<td><sapphire:button id="Edit Zone" text="Edit Zone" img="WEB-LIFESCI/images/save.gif" action="editZone();" /></td>
	</tr>
	</table>
	</div>
</td>
</tr>
</table>


</form>

</sapphire:tab>
</td></tr></table>

<script language="javascript">

function addZone(){
	resetAll(<%=loccount%>,'<%=imgsize%>');changeDiv('add');
}
function editZone(){
	changeDiv('edit');
}
function viewZone(){
	resetAll(<%=loccount%>,'<%=imgsize%>');changeDiv('view');
}
function createZone(){
	itemadd.mode.value = "doit";
	itemadd.actflag.value = "NewZone";
	getLocation(<%=loccount%>, '<%=imgsize%>', 'new');
}
function resetZone(){
	resetAll(<%=loccount%>,'<%=imgsize%>');
}
function saveAll(){
	document.itemadd.mode.value="doit";
	document.itemadd.actflag.value = "EditZone";
	getLocation(<%=loccount%>, '<%=imgsize%>', 'edit');
}
function cancelAll(){
	resetAll(<%=loccount%>,'<%=imgsize%>'); changeDiv('view');
}

</script>

</sapphire:pagecontent>
</sapphire:page>
