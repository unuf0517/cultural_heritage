package com.culturalheritage.service;

import com.culturalheritage.exception.AuthException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** 发送用户端登录邮件。 */
@Service
public class LoginMailer {
    private final ObjectProvider<JavaMailSender> mail;
    private final String host;
    private final String from;

    public LoginMailer(ObjectProvider<JavaMailSender> mail, @Value("${spring.mail.host:}") String host,
                       @Value("${heritage.auth.mail-from}") String from) {
        this.mail = mail;
        this.host = host;
        this.from = from;
    }

    public void requireConfigured() {
        if (host.isBlank() || from.isBlank() || mail.getIfAvailable() == null) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "邮件登录服务尚未配置");
        }
    }

    public void send(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("非遗文化管理平台登录验证码");
        message.setText("你的登录验证码为 " + code + "，5 分钟内有效。");
        try {
            mail.getObject().send(message);
        } catch (MailException exception) {
            throw new AuthException(HttpStatus.SERVICE_UNAVAILABLE, "邮件暂时无法发送，请稍后再试");
        }
    }
}
