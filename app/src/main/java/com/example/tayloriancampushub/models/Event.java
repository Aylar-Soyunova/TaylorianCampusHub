package com.example.tayloriancampushub.models;

public class Event {
    private final int eventId,boothCapacity,organizerId;
    private final String title,description,category,location,startDate,endDate,startTime,endTime,status,bannerUri;
    private final boolean applicationOpen;
    public Event(int eventId,String title,String description,String category,String location,int boothCapacity,int organizerId){this(eventId,title,description,category,location,boothCapacity,organizerId,"","","","","Published",true,null);}
    public Event(int eventId,String title,String description,String category,String location,int boothCapacity,int organizerId,String startDate,String endDate,String startTime,String endTime,String status,boolean applicationOpen){this(eventId,title,description,category,location,boothCapacity,organizerId,startDate,endDate,startTime,endTime,status,applicationOpen,null);}
    public Event(int eventId,String title,String description,String category,String location,int boothCapacity,int organizerId,String startDate,String endDate,String startTime,String endTime,String status,boolean applicationOpen,String bannerUri){
        this.eventId=eventId;this.title=title;this.description=description;this.category=category;this.location=location;this.boothCapacity=boothCapacity;this.organizerId=organizerId;this.startDate=startDate;this.endDate=endDate;this.startTime=startTime;this.endTime=endTime;this.status=status;this.applicationOpen=applicationOpen;this.bannerUri=bannerUri;
    }
    public int getEventId(){return eventId;} public String getTitle(){return title;} public String getDescription(){return description;} public String getCategory(){return category;} public String getLocation(){return location;} public int getBoothCapacity(){return boothCapacity;} public int getOrganizerId(){return organizerId;} public String getStartDate(){return startDate;} public String getEndDate(){return endDate;} public String getStartTime(){return startTime;} public String getEndTime(){return endTime;} public String getStatus(){return status;} public boolean isApplicationOpen(){return applicationOpen;} public String getBannerUri(){return bannerUri;}
}


