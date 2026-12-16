package com.example.tayloriancampushub.models;

public class Job {
    private final int jobId,boothId,eventId,vacanciesCount;
    private final double hourlyRate;
    private final String jobTitle,status,description,workingHours,workingDays,requirements;
    public Job(int jobId,int boothId,int eventId,String jobTitle,int vacanciesCount,double hourlyRate,String status){this(jobId,boothId,eventId,jobTitle,vacanciesCount,hourlyRate,status,"","","","");}
    public Job(int jobId,int boothId,int eventId,String jobTitle,int vacanciesCount,double hourlyRate,String status,String description,String workingHours,String workingDays,String requirements){this.jobId=jobId;this.boothId=boothId;this.eventId=eventId;this.jobTitle=jobTitle;this.vacanciesCount=vacanciesCount;this.hourlyRate=hourlyRate;this.status=status;this.description=description;this.workingHours=workingHours;this.workingDays=workingDays;this.requirements=requirements;}
    public int getJobId(){return jobId;} public int getBoothId(){return boothId;} public int getEventId(){return eventId;} public String getJobTitle(){return jobTitle;} public int getVacanciesCount(){return vacanciesCount;} public double getHourlyRate(){return hourlyRate;} public String getStatus(){return status;} public String getDescription(){return description;} public String getWorkingHours(){return workingHours;} public String getWorkingDays(){return workingDays;} public String getRequirements(){return requirements;}
}


