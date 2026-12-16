package com.example.tayloriancampushub.models;

public class BoothApplication {
    private final int boothId,eventId,applicantId;
    private final String applicantType,brandName,category,size,description,fileUri,status,eventTitle,applicantName;
    public BoothApplication(int boothId,int eventId,int applicantId,String applicantType,String brandName,String category,String size,String description,String fileUri,String status,String eventTitle,String applicantName){this.boothId=boothId;this.eventId=eventId;this.applicantId=applicantId;this.applicantType=applicantType;this.brandName=brandName;this.category=category;this.size=size;this.description=description;this.fileUri=fileUri;this.status=status;this.eventTitle=eventTitle;this.applicantName=applicantName;}
    public int getBoothId(){return boothId;} public int getEventId(){return eventId;} public int getApplicantId(){return applicantId;} public String getApplicantType(){return applicantType;} public String getBrandName(){return brandName;} public String getCategory(){return category;} public String getSize(){return size;} public String getDescription(){return description;} public String getFileUri(){return fileUri;} public String getStatus(){return status;} public String getEventTitle(){return eventTitle;} public String getApplicantName(){return applicantName;}
}


