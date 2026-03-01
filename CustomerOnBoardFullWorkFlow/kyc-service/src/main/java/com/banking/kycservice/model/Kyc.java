package com.banking.kycservice.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.persistence.*;
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Kyc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerId;
    private String documentType;
    private String status;
    public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getCustomerId() {
		return customerId;
	}
	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}
	public String getDocumentType() {
		return documentType;
	}
	public void setDocumentType(String documentType) {
		this.documentType = documentType;
	}
	
	
	public boolean isVerified() {
		return verified;
	}
	public void setVerified(boolean verified) {
		this.verified = verified;
	}
	public String getAadharImageBase64() {
		return aadharImageBase64;
	}
	public void setAadharImageBase64(String aadharImageBase64) {
		this.aadharImageBase64 = aadharImageBase64;
	}
	public String getPanImageBase64() {
		return panImageBase64;
	}
	public void setPanImageBase64(String panImageBase64) {
		this.panImageBase64 = panImageBase64;
	}
	public String getPersonalImageBase64() {
		return personalImageBase64;
	}
	public void setPersonalImageBase64(String personalImageBase64) {
		this.personalImageBase64 = personalImageBase64;
	}
	
    private boolean verified;
    @Lob
    private String aadharImageBase64;
    @Lob
    private String panImageBase64;
    @Lob
    private String personalImageBase64;
}
