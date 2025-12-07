package com.li.file_management_system.util;

import lombok.extern.slf4j.Slf4j;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

@Slf4j
public class EmailSender {
    public static final String EMAIL = "<!DOCTYPE html>\n" +
            "<html lang=\"zh-CN\">\n" +
            "<head>\n" +
            "    <meta charset=\"UTF-8\">\n" +
            "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
            "    <title>验证码邮件</title>\n" +
            "    <style>\n" +
            "        .container { max-width: 600px; margin: 0 auto; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }\n" +
            "        .header { background-color: #2563EB; color: white; padding: 20px; text-align: center; }\n" +
            "        .content { padding: 20px; }\n" +
            "        .code-box { background-color: #E0EDFF; border-radius: 6px; padding: 15px; text-align: center; margin: 20px 0; }\n" +
            "        .code { font-size: 28px; font-weight: bold; color: #2563EB; letter-spacing: 4px; }\n" +
            "        .info { background-color: #FFF6CC; border-radius: 6px; padding: 10px; margin: 20px 0; }\n" +
            "        .footer { background-color: #F3F4F6; padding: 10px; text-align: center; font-size: 12px; color: #6B7280; }\n" +
            "    </style>\n" +
            "</head>\n" +
            "<body style=\"background-color: #F9FAFB; font-family: Arial, sans-serif; padding: 20px;\">\n" +
            "    <div class=\"container\" style=\"background-color: white; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.05);\">\n" +
            "        <div class=\"header\">\n" +
            "            <h2 style=\"margin: 0; font-size: 20px;\">安全验证</h2>\n" +
            "            <p style=\"margin: 5px 0 0 0; font-size: 14px; color: #E0EDFF;\">保护您的账户安全</p >\n" +
            "        </div>\n" +
            "        \n" +
            "        <div class=\"content\">\n" +
            "            <p style=\"margin: 0 0 10px 0;\">尊敬的用户，您好：</p >\n" +
            "            <p style=\"margin: 0 0 20px 0;\">您正在进行身份验证，请使用下方的验证码完成操作。</p >\n" +
            "            \n" +
            "            <div class=\"code-box\">\n" +
            "                <p style=\"margin: 0 0 10px 0; font-size: 14px; color: #3B82F6;\">您的验证码</p >\n" +
            "                <div class=\"code\">%s</div>\n" +
            "            </div>\n" +
            "            \n" +
            "            <div class=\"info\" style=\"display: flex; align-items: start;\">\n" +
            "                <i class=\"fa fa-clock-o\" style=\"margin-right: 10px; color: #F59E0B; margin-top: 2px;\"></i>\n" +
            "                <p style=\"margin: 0; font-size: 14px; color: #6B7280;\">该验证码5分钟内有效，请及时使用。如非本人操作，请忽略此邮件。</p >\n" +
            "            </div>\n" +
            "        </div>\n" +
            "        \n" +
            "        <div class=\"footer\">\n" +
            "            <p style=\"margin: 0;\">© 2025 保留所有权利</p >\n" +
            "            <p style=\"margin: 5px 0 0 0;\">此邮件为系统自动发送，请勿回复</p >\n" +
            "        </div>\n" +
            "    </div>\n" +
            "</body>\n" +
            "</html>";

    public static void main(String[] args) {
        sendEmail("2403528367@qq.com", "测试邮件", "123453");
    }

    public static boolean sendEmail(String receiver, String subject, String code) {
        String codeEmail = String.format(EMAIL, code);
   
        // 发件人邮箱、密码（如果是授权码，则填写授权码）
        String from = "2403528367@qq.com";
        String password = "fgqemlwqoqtpdjef";

        // 邮件服务器配置
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.qq.com"); // SMTP服务器地址
        props.put("mail.smtp.port", "587"); // SMTP服务器端口
        props.put("mail.smtp.auth", "true"); // 是否需要身份验证
        props.put("mail.smtp.starttls.enable", "true"); // 启用TLS加密

        // 创建Session实例
        Session session = Session.getInstance(props, new Authenticator() {
   
   
            protected PasswordAuthentication getPasswordAuthentication() {
   
   
                return new PasswordAuthentication(from, password);
            }
        });

        try {
   
   
            // 创建邮件实例
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(receiver));
            message.setSubject(subject); // 邮件主题
//            message.setText(codeEmail); // 邮件正文
            message.setContent(codeEmail, "text/html;charset=UTF-8");
            // 发送邮件
            Transport.send(message);
//            System.out.println("Email sent successfully!");
            log.info("Email sent successfully!");
        } catch (MessagingException e) {
   
   
            throw new RuntimeException(e);
        }
        return true;
    }


}
