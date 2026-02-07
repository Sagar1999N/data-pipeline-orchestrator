package com.ecommerce.orchestrator.model;

import java.time.Instant;

public class ProcessingLog {
    private String processingDate; // e.g., "2018-01-01"
    private String status;         // PENDING, RUNNING, SUCCESS, FAILED
    private Integer retries;
    private Instant startTime;
    private Instant endTime;
    private Long bronzeCount;
    private Long silverCount;
    private Long goldCount;
    private String errorMessage;
	public String getProcessingDate() {
		return processingDate;
	}
	public void setProcessingDate(String processingDate) {
		this.processingDate = processingDate;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Integer getRetries() {
		return retries;
	}
	public void setRetries(Integer retries) {
		this.retries = retries;
	}
	public Instant getStartTime() {
		return startTime;
	}
	public void setStartTime(Instant startTime) {
		this.startTime = startTime;
	}
	public Instant getEndTime() {
		return endTime;
	}
	public void setEndTime(Instant endTime) {
		this.endTime = endTime;
	}
	public Long getBronzeCount() {
		return bronzeCount;
	}
	public void setBronzeCount(Long bronzeCount) {
		this.bronzeCount = bronzeCount;
	}
	public Long getSilverCount() {
		return silverCount;
	}
	public void setSilverCount(Long silverCount) {
		this.silverCount = silverCount;
	}
	public Long getGoldCount() {
		return goldCount;
	}
	public void setGoldCount(Long goldCount) {
		this.goldCount = goldCount;
	}
	public String getErrorMessage() {
		return errorMessage;
	}
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}
	public ProcessingLog(String processingDate, String status, Integer retries, Instant startTime, Instant endTime,
			Long bronzeCount, Long silverCount, Long goldCount, String errorMessage) {
		super();
		this.processingDate = processingDate;
		this.status = status;
		this.retries = retries;
		this.startTime = startTime;
		this.endTime = endTime;
		this.bronzeCount = bronzeCount;
		this.silverCount = silverCount;
		this.goldCount = goldCount;
		this.errorMessage = errorMessage;
	}
	public ProcessingLog() {
		super();
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "ProcessingLog [processingDate=" + processingDate + ", status=" + status + ", retries=" + retries
				+ ", startTime=" + startTime + ", endTime=" + endTime + ", bronzeCount=" + bronzeCount
				+ ", silverCount=" + silverCount + ", goldCount=" + goldCount + ", errorMessage=" + errorMessage + "]";
	}

    // Getters & Setters (use Lombok or generate manually)
    // For brevity, shown without — but include them!
    
}