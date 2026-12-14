/**
 * @author ptamisier
 * @version 2017/11/09
 * @description workaround for issue 
 */


function manageSDIAttachmentViewMode(a,c){

	if(typeof(sapphire)!="undefined"&&typeof(attachments)!="undefined"&&!attachments.lReadOnly){
		if(typeof(a)!="undefined"&&a.length>0){
			if(a.indexOf("rc?")==-1){
				a="rc?command=page&page="+a
			}
		}
		else{a="rc?command=page&page=AttachmentManager"}
		if(c){a+="&onclose=refresh"}
		var b=sapphire.util.propertyList.create();
		b.set("keyid1",submitdetail.keyid1.value);
		if(typeof(submitdetail.keyid2)!="undefined"){b.set("keyid2",submitdetail.keyid2.value)}
		if(typeof(submitdetail.keyid3)!="undefined"){b.set("keyid3",submitdetail.keyid3.value)}
		b.set("sdcid",submitdetail.sdcid.value);
		sapphire.lookup.util.openWindow("Attachments","Attachments",a,800,600,false,b,true)

	}
}
