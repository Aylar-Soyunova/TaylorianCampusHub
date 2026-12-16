package com.example.tayloriancampushub.models;

public class JobApplication {
    private final int applicationId,jobId,studentId;
    private final String studentName,course,contact,resumeUri,status,jobTitle,eventTitle;
    private final boolean taylorStudent;
    public JobApplication(int applicationId,int jobId,int studentId,String studentName,String course,String contact,boolean taylorStudent,String resumeUri,String status,String jobTitle,String eventTitle){this.applicationId=applicationId;this.jobId=jobId;this.studentId=studentId;this.studentName=studentName;this.course=course;this.contact=contact;this.taylorStudent=taylorStudent;this.resumeUri=resumeUri;this.status=status;this.jobTitle=jobTitle;this.eventTitle=eventTitle;}
    public int getApplicationId(){return applicationId;} public int getJobId(){return jobId;} public int getStudentId(){return studentId;} public String getStudentName(){return studentName;} public String getCourse(){return course;} public String getContact(){return contact;} public boolean isTaylorStudent(){return taylorStudent;} public String getResumeUri(){return resumeUri;} public String getStatus(){return status;} public String getJobTitle(){return jobTitle;} public String getEventTitle(){return eventTitle;}
}


