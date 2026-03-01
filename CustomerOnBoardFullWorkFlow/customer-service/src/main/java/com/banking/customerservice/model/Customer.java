package com.banking.customerservice.model;

import java.time.LocalDate;
import javax.persistence.*;
import javax.validation.constraints.*;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

@Entity

@Table(name = "customer")
@Schema(description = "Represents a customer registering with the bank")
public class Customer {
	

    @Id
    @Column(name = "customer_id")
    @Schema(description = "Unique ID of the customer", hidden = true)
    private String customerId;

    @Column(name = "otp")
    @Schema(description = "One Time Password sent to customer's email", hidden = true)
    private String otp;

    @Column(name = "is_verified")
    @Schema(description = "Whether the customer has verified their OTP", hidden = true)
    private boolean isVerified;

    @NotBlank(message = "Name cannot be blank")
    @Schema(description = "Full name of the customer", example = "Rahul Sharma", required = true)
    @JsonAlias({"name","full_name"})
    private String fullName;

    @NotBlank(message = "Phone cannot be blank")
    @Size(min = 10, max = 10, message = "Phone must be exactly 10 digits")
    @Column(name = "phone")
    @Schema(description = "10-digit mobile phone number", example = "9876543210", required = true)
    private String phone;

    @NotNull(message = "Date of Birth cannot be null")
    @Column(name = "dob")
    @Schema(description = "Date of birth of the customer", example = "2000-01-15", required = true, type = "string", format = "date")
    private LocalDate dob;

    @NotBlank(message = "PAN cannot be blank")
    @Column(name = "pan")
    @Schema(description = "PAN number of the customer", example = "ABCDE1234F", required = true)
    private String pan;

    @NotBlank(message = "Aadhar cannot be blank")
    @Size(min = 12, max = 12, message = "Aadhar must be exactly 12 digits")
    @Column(name = "aadhar")
    @Schema(description = "Aadhar number of the customer", example = "123456789012", required = true)
    private String aadhar;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email cannot be blank")
    @Column(name = "email")
    @Schema(description = "Email address of the customer", example = "Shubham.shukla@example.com", required = true)
    private String email;

    @NotBlank(message = "Address cannot be blank")
    @Column(name = "address")
    @Schema(description = "Residential address of the customer", example = "15/222, Indira Nagar Lucknow", required = true)
    private String address;
    
    private String username;
    public Customer(String username, String password) {
		super();
		this.username = username;
		this.password = password;
	}


	public String getUsername() {
		return username;
	}


	public void setUsername(String username) {
		this.username = username;
	}


	public String getPassword() {
		return password;
	}


	public void setPassword(String password) {
		this.password = password;
	}

	private String password; // Will store encrypted password


    
    public Customer() {}

    
    public Customer(String customerId, String otp, boolean isVerified, String fullName, String phone,
                    LocalDate dob, String pan, String aadhar, String email, String address) {
        this.customerId = customerId;
        this.otp = otp;
        this.isVerified = isVerified;
        this.fullName = fullName;
        this.phone = phone;
        this.dob = dob;
        this.pan = pan;
        this.aadhar = aadhar;
        this.email = email;
        this.address = address;
    }

    // ✅ Getters & Setters

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        this.isVerified = verified;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }
    @JsonProperty("aadhar")
    public String getMaskedAadhar() {
        if (aadhar != null && aadhar.length() >= 4) {
            return "XXXX-XXXX-" + aadhar.substring(aadhar.length() - 4);
        }
        return aadhar;
    }

    public String getAadhar() {
       
        return aadhar;
    }

    public void setAadhar(String aadhar) {
        this.aadhar = aadhar;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
