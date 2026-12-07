package com.example.tayloriancampushub.models;

public class Job {
    private int jobId;
    private int boothId;
    private int eventId;
    private String jobTitle;
    private int vacanciesCount;
    private double hourlyRate;
    private String status;

    public Job(int jobId, int boothId, int eventId, String jobTitle, int vacanciesCount, double hourlyRate, String status) {
        this.jobId = jobId;
        this.boothId = boothId;
        this.eventId = eventId;
        this.jobTitle = jobTitle;
        this.vacanciesCount = vacanciesCount;
        this.hourlyRate = hourlyRate;
        this.status = status;
    }

    public int getJobId() { return jobId; }
    public int getBoothId() { return boothId; }
    public int getEventId() { return eventId; }
    public String getJobTitle() { return jobTitle; }
    public int getVacanciesCount() { return vacanciesCount; }
    public double getHourlyRate() { return hourlyRate; }
    public String getStatus() { return status; }
}