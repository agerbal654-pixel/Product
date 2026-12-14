function ReturnToEventList(){

  var samplepointid = sapphire.page.request.data.point;
  var equipmentid = sapphire.page.request.data.equipment;
  //alert(typeof(sapphire.page.request.data.point) == 'undefined');
  //alert(typeof(sapphire.page.request.data.equipment) == 'undefined');

  if ( typeof(sapphire.page.request.data.point) != 'undefined' )
      parent.navigateTo('rc?command=page&page=EventList&queryid=SamplePointsEvents&param2=SamplePoint&param1='+ samplepointid);
  else if( typeof(sapphire.page.request.data.equipment) != 'undefined' )
      parent.navigateTo('rc?command=page&page=EventList&queryid=EquipmentsEvent&param2=Equipment&param1='+ equipmentid);
  else
    parent.navigateTo('rc?command=page&page=EventList');

}
