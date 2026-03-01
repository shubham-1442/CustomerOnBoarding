package com.banking.kycservice.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    public void sendConfirmationEmail(String toEmail, String subject, String message) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setTo(toEmail); //Who is receiving the mail
        email.setSubject(subject); //Subject Line of the mail
        email.setText(message); //Body Text of the mail
        email.setFrom("ss144021@gmail.com"); 
        mailSender.send(email);
    }

}