package com.banking.customerservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	@Autowired
	private JavaMailSender mailSender;

	public void sendOtpEmail(String toEmail, String otp) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(toEmail); //Who is receiving the mail
		message.setSubject("OTP Verification - Customer Registration"); //Subject Line of the mail
		message.setText(
				"Your One-Time Password (OTP) for registration is: " + otp + "\n\nDo not share this OTP with anyone.");
		mailSender.send(message); //Body Text of the mail
	}
}
