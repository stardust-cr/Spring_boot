package com.luisnavarro.notesdemo.dto;

public class NoteStatsDTO {
    private long totalNotes;
    private double averageContentLength;
    private String longestTitleNote;
    // Constructor, Getters y Setters
    public NoteStatsDTO(long totalNotes, double averageContentLength, String longestTitleNote) {
        this.totalNotes = totalNotes;
        this.averageContentLength = averageContentLength;
        this.longestTitleNote= longestTitleNote;
    }
    public long getTotalNotes() {
        return totalNotes;
    }

    public double getAverageContentLength(){
        return averageContentLength;
    }

    public String getLongestTitleNote(){
        return longestTitleNote;
    }


}
