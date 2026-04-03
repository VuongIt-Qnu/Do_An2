package com.hotel.service;

import com.hotel.entity.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.reset-password.url:http://localhost:8080/api/auth/reset-password?token=}")
    private String resetPasswordUrl;
    
    @Value("${app.hotel-name:Hotel Management System}")
    private String hotelName;
    
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    
    /**
     * Gửi email reset password
     */
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Đặt lại mật khẩu - " + hotelName);
            
            String resetLink = resetPasswordUrl + resetToken;
            String emailBody = "Xin chào,\n\n" +
                    "Bạn đã yêu cầu đặt lại mật khẩu cho tài khoản của mình.\n\n" +
                    "Vui lòng click vào link sau để đặt lại mật khẩu:\n" +
                    resetLink + "\n\n" +
                    "Link này sẽ hết hạn sau 1 giờ.\n\n" +
                    "Nếu bạn không yêu cầu đặt lại mật khẩu, vui lòng bỏ qua email này.\n\n" +
                    "Trân trọng,\n" +
                    hotelName;
            
            message.setText(emailBody);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending password reset email: " + e.getMessage());
        }
    }

    /**
     * Gửi email xác nhận booking
     */
    public void sendBookingConfirmationEmail(String toEmail, Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Xác nhận đặt phòng - " + hotelName);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String checkInDate = booking.getCheckIn().format(formatter);
            String checkOutDate = booking.getCheckOut().format(formatter);

            String emailBody = "Xin chào " + booking.getCustomerName() + ",\n\n" +
                    "Cảm ơn bạn đã đặt phòng tại " + hotelName + "!\n\n" +
                    "═══════════════════════════════════════\n" +
                    "Chi tiết đặt phòng\n" +
                    "═══════════════════════════════════════\n" +
                    "Mã đơn: #" + booking.getId() + "\n" +
                    "Phòng: " + booking.getRoom().getName() + " (" + booking.getRoom().getRoomType() + ")\n" +
                    "Check-in: " + checkInDate + "\n" +
                    "Check-out: " + checkOutDate + "\n" +
                    "Số khách: " + booking.getGuests() + "\n" +
                    "Tổng tiền: " + String.format("%.0f VNĐ", booking.getTotalPrice()) + "\n" +
                    "Trạng thái: " + booking.getStatus() + "\n" +
                    "═══════════════════════════════════════\n\n" +
                    "Vui lòng cập nhật lịch trình của bạn. Nếu cần hủy, vui lòng liên hệ với chúng tôi ít nhất 24 giờ trước.\n\n" +
                    "Nếu bạn có bất kỳ câu hỏi nào, vui lòng liên hệ:\n" +
                    "Điện thoại: 1900-xxxx\n" +
                    "Email: support@hotel.com\n\n" +
                    "Trân trọng,\n" +
                    hotelName;

            message.setText(emailBody);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending booking confirmation email: " + e.getMessage());
        }
    }

    /**
     * Gửi email nhắc nhở check-in
     */
    public void sendCheckInReminderEmail(String toEmail, Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Nhắc nhở check-in - " + hotelName);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String checkInDateTime = booking.getCheckIn().atTime(14, 0).format(formatter);

            String emailBody = "Xin chào " + booking.getCustomerName() + ",\n\n" +
                    "Nhắc nhở: Bạn sắp check-in tại " + hotelName + "!\n\n" +
                    "Thời gian check-in: " + checkInDateTime + "\n" +
                    "Phòng: " + booking.getRoom().getName() + "\n\n" +
                    "Vui lòng chuẩn bị các giấy tờ cần thiết và đến đúng giờ.\n\n" +
                    "Nếu bạn sẽ muộn, vui lòng liên hệ với chúng tôi sớm nhất có thể.\n\n" +
                    "Trân trọng,\n" +
                    hotelName;

            message.setText(emailBody);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending check-in reminder email: " + e.getMessage());
        }
    }

    /**
     * Gửi email đánh giá sau khi checkout
     */
    public void sendRatingRequestEmail(String toEmail, Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Đánh giá dịch vụ của chúng tôi - " + hotelName);

            String emailBody = "Xin chào " + booking.getCustomerName() + ",\n\n" +
                    "Cảm ơn bạn đã lưu trú tại " + hotelName + "!\n\n" +
                    "Chúng tôi rất mong nhận được feedback từ bạn về trải nghiệm của mình.\n" +
                    "Vui lòng dành chút thời gian để đánh giá phòng và dịch vụ của chúng tôi.\n\n" +
                    "Đánh giá của bạn sẽ giúp chúng tôi cải thiện dịch vụ.\n\n" +
                    "Trân trọng,\n" +
                    hotelName;

            message.setText(emailBody);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending rating request email: " + e.getMessage());
        }
    }

    /**
     * Gửi email thông báo hủy booking
     */
    public void sendCancellationEmail(String toEmail, Booking booking) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Xác nhận hủy đặt phòng - " + hotelName);

            String emailBody = "Xin chào " + booking.getCustomerName() + ",\n\n" +
                    "Đơn đặt phòng #" + booking.getId() + " của bạn đã được hủy.\n\n" +
                    "Phòng: " + booking.getRoom().getName() + "\n" +
                    "Tổng tiền: " + String.format("%.0f VNĐ", booking.getTotalPrice()) + "\n\n" +
                    "Tiền hoàn lại sẽ được xử lý trong 3-5 ngày làm việc.\n\n" +
                    "Nếu bạn muốn đặt phòng lại, vui lòng liên hệ với chúng tôi.\n\n" +
                    "Trân trọng,\n" +
                    hotelName;

            message.setText(emailBody);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Error sending cancellation email: " + e.getMessage());
        }
    }
}

