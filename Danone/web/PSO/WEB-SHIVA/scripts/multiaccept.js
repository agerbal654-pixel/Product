// definition des variables globales
var elementid;
var columnid;
var typesdi;
/*
   Function fnOpenLookupWin(elementid, columnid, typesdi, url, windowName, width, height, options)
   Permet d'initialiser les parametres pour appeller la fenetre de lookup
   
     Parametres:   
            columnid = nom de la colonne qui recevra la valeur
            SelectedValue = valeur renvoy�
     
*/
function fnOpenLookupWin(elementid_, columnid_, typesdi_, url, windowName, width, height, options) {
    if ( (typeof(elementid_) == "undefined" || typesdi_.lentgh < 3) ||
         (typeof(columnid_) == "undefined" || typesdi_.lentgh < 3) ||
         (typeof(typesdi_) == "undefined" || typesdi_.lentgh < 3) ||
         (typeof(url) == "undefined" || typesdi_.lentgh < 3))
        return alert("A mandatory parameter is missing for fnOpenLookupWin !!");
    elementid = elementid_;
    columnid = columnid_;
    typesdi = typesdi_; 
    fnOpenWindow(url, windowName, width, height, options);
}

function sdiaccept(SelectedValue) {
   if (typeof(window.opener.typesdi) == "undefined" ||
       typeof(window.opener.elementid) == "undefined" ||
       typeof(window.opener.columnid) == "undefined")
     return alert("A mandatory parameter in the parent window was not defined !!");
   
   if (window.opener.typesdi == "detail")
     sdiitemdetailaccept(window.opener.elementid, window.opener.columnid, SelectedValue);
   else if (window.opener.typesdi == "link")
     linkedsdiaccept(window.opener.elementid, window.opener.columnid, SelectedValue);
}

function sdiitemdetailaccept(elementid, columnid, SelectedValue)     // exemple d'appel detailaccept('u_strainid','[keycolid1]')
/*
   Permet de rajouter des �l�ment sur une fenetre appelante 
   dans un �l�ment detailmaint a partir d'une fenetre de 
   lookup sans avoir besoin de refermer � chaque fois 
   la fenetre de lookup
   
     Parametres:   
            elementid = nom du block dans la fenetre appelante
            columnid = nom de la colonne qui recevra la valeur
            SelectedValue = valeur renvoy�
     
*/
{      
		eval('var k=window.opener.a2_'+elementid+'.length;');		
		window.opener.insertNewItem_sdiitem( elementid );
		window.opener.document.getElementById(elementid+'_'+columnid+'_'+k).value = SelectedValue;
		sapphire.events.fireEvent(window.opener.document.getElementById(elementid+'_'+columnid+'_'+k),"onchange");
    	//window.opener.document.getElementById(elementid+'_'+columnid+'_'+k).fireEvent( "onchange" );
}

function linkedsdiaccept(elementid, columnid, SelectedValue)     // appel sdilinkedaccept('u_strainid','[keycolid1]')
/*
   Permet de rajouter des �l�ment sur une fenetre appelante 
   dans un �l�ment linkedsdimaint a partir d'une fenetre de 
   lookup sans avoir besoin de refermer � chaque fois 
   la fenetre de lookup
   
     Parametres:   
            elementid = nom du block dans la fenetre appelante
            columnid = nom de la colonne qui recevra la valeur
            SelectedValue = valeur renvoy�
                     
*/
{      
		eval('var k=window.opener.a2_'+elementid+'.length;');
	   window.opener.insertNewItem_linkedsdi( elementid );	
		window.opener.document.getElementById(elementid+'_'+columnid+'_'+k).value = SelectedValue;
    	//window.opener.document.getElementById(elementid+'_'+columnid+'_'+k).fireEvent( "onchange" );
    	sapphire.events.fireEvent(window.opener.document.getElementById(elementid+'_'+columnid+'_'+k),"onchange");
}