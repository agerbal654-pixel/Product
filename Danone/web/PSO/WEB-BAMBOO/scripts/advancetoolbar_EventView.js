
/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
ToEventList : $Date: 2021/07/30 07:15:00 $

This script alows users to return to the event list page

}


*/




function ToEventList() {

  var statut = eval("document.maint_iframe.sdiedit.pr0_status.value");

  var samplepointid = sapphire.page.request.data.point;
  var equipmentid = sapphire.page.request.data.equipment;

  if ( typeof(sapphire.page.request.data.point) != 'undefined' || typeof(sapphire.page.request.data.equipment) != 'undefined' ){

    if( typeof(sapphire.page.request.data.equipment) == 'undefined' ){

      if (statut != 'Closed')
        parent.navigateTo('rc?command=page&page=EventList&queryid=SamplePointsEvents&param2=SamplePoint&param1='+ samplepointid);
      if (statut == 'Closed')
        parent.navigateTo('rc?command=page&page=EventList2&queryid=SamplePointsEvents&param2=SamplePoint&param1='+ samplepointid);

    }
    if( typeof(sapphire.page.request.data.point) == 'undefined' ){

      if (statut != 'Closed')
        parent.navigateTo('rc?command=page&page=EventList&queryid=EquipmentsEvent&param2=Equipment&param1='+ equipmentid);
      if (statut == 'Closed')
        parent.navigateTo('rc?command=page&page=EventList2&queryid=EquipmentsEvent&param2=Equipment&param1='+ equipmentid);

    }

  }

  else{

    if (statut != 'Closed')
      parent.navigateTo('rc?command=page&page=EventList');
    if (statut == 'Closed')
      parent.navigateTo('rc?command=page&page=EventList2');

  }

}