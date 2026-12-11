package dev.mercadolab.store.service;

import dev.mercadolab.store.config.MailConfig;
import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.domain.model.UserRole;
import dev.mercadolab.store.domain.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final MailConfig mailConfig;
    private final UserRepository userRepository;

    @Value("${app.frontend.activation-account-url}")
    private String frontendActivationUrl;
    @Value("${app.frontend.set-password-url}")
    private String frontendSetPasswordUrl;
    @Value("${app.frontend.register-password-url}")
    private String frontendRegisterPasswordUrl;

    @Async
    public void sendActivationEmail(String to, String activationToken) {
        String activationLink = String.format("%s?token=%s", frontendActivationUrl, activationToken);
        Context context = new Context();
        context.setVariable("activationLink", activationLink);
        context.setVariable("appName", mailConfig.getSenderName());

        String html = templateEngine.process("activation-email.html", context);
        sendHtmlEmail(to, "Activa tu cuenta", html);
    }

    @Async
    public void sendSetPasswordEmail(String to, String setPasswordToken) {
        String setPasswordLink = String.format("%s?token=%s", frontendSetPasswordUrl, setPasswordToken);
        Context context = new Context();
        context.setVariable("setPasswordLink", setPasswordLink);
        context.setVariable("appName", mailConfig.getSenderName());

        String html = templateEngine.process("set-password-email.html", context);
        sendHtmlEmail(to, "Restablezca su contraseña", html);
    }

    @Async
    public void sendRegisterPasswordEmail(String to, String role, String registerPasswordToken) {
        String registerPasswordLink = String.format("%s?token=%s", frontendRegisterPasswordUrl, registerPasswordToken);
        String roleRegistered = UserRole.toView(role);
        Context context = new Context();
        context.setVariable("registerPasswordLink", registerPasswordLink);
        context.setVariable("roleRegistered", roleRegistered);
        context.setVariable("appName", mailConfig.getSenderName());

        String html = templateEngine.process("register-password-email.html", context);
        sendHtmlEmail(to, "Registre su contraseña", html);
    }

    @Async
    public void sendCreditTransactionNotification(Transaction transaction) {
        User creditedUser = transaction.getUser();
        List<User> managers = userRepository.findByRole(UserRole.MANAGER.getValue());

        NumberFormat usdFormat = NumberFormat.getCurrencyInstance(Locale.US);
        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("dd 'de' MMMM 'de' yyyy, hh:mm a", new Locale("es", "ES"));

        for (User manager : managers) {
            Context context = new Context();
            context.setVariable("creditedUserName", creditedUser.getFullName());
            context.setVariable("creditedUserEmail", creditedUser.getEmail());
            context.setVariable("amount", usdFormat.format(transaction.getAmount()));
            context.setVariable("timestamp", transaction.getTimestamp().format(formatter));
            context.setVariable("appName", mailConfig.getSenderName());

            String html = templateEngine.process("credit-transaction-notification.html", context);

            sendHtmlEmail(manager.getEmail(),"Nueva transacción de crédito", html);
        }
    }

    @Async
    public void sendDebitTransactionNotification(Transaction transaction) {
        User debitedUser = transaction.getUser();

        NumberFormat usdFormat = NumberFormat.getCurrencyInstance(Locale.US);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(
                "dd 'de' MMMM 'de' yyyy, HH:mm", new Locale("es", "ES"));

        Context context = new Context();
        context.setVariable("debitedUserName", debitedUser.getFullName());
        context.setVariable("amount", usdFormat.format(transaction.getAmount()));
        context.setVariable("timestamp", transaction.getTimestamp().format(dateFormatter));
        context.setVariable("appName", mailConfig.getSenderName());

        if (transaction.getBeneficiary() != null) {
            context.setVariable("beneficiaryName", transaction.getBeneficiary().getFullName());
        } else {
            context.setVariable("beneficiaryName", "N/A");
        }

        String html = templateEngine.process("debit-transaction-notification.html", context);

        sendHtmlEmail(debitedUser.getEmail(),"Notificación de transacción de débito", html);
    }

    @Async
    public void sendRefundNotification(Transaction transaction) {
        User refundedUser = transaction.getUser();

        NumberFormat usdFormat = NumberFormat.getCurrencyInstance(Locale.US);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(
                "dd 'de' MMMM 'de' yyyy, HH:mm", new Locale("es", "ES"));

        String formattedAmount = usdFormat.format(transaction.getAmount());
        String formattedDate = transaction.getTimestamp().format(dateFormatter);

        Context userContext = new Context();
        userContext.setVariable("userName", refundedUser.getFullName());
        userContext.setVariable("amount", formattedAmount);
        userContext.setVariable("timestamp", formattedDate);
        userContext.setVariable("appName", mailConfig.getSenderName());

        String userHtml = templateEngine.process("refund-user-notification.html", userContext);

        sendHtmlEmail(refundedUser.getEmail(),"Confirmación de reembolso", userHtml);

        List<User> managers = userRepository.findByRole("MANAGER");

        for (User manager : managers) {
            Context managerContext = new Context();
            managerContext.setVariable("managerName", manager.getFullName());
            managerContext.setVariable("refundedUserName", refundedUser.getFullName());
            managerContext.setVariable("amount", formattedAmount);
            managerContext.setVariable("timestamp", formattedDate);
            managerContext.setVariable("appName", mailConfig.getSenderName());

            String managerHtml = templateEngine.process("refund-manager-notification.html", managerContext);

            sendHtmlEmail(manager.getEmail(),"Notificación de reembolso realizado", managerHtml);
        }
    }


    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(mailConfig.getFrom(), mailConfig.getSenderName());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Error sending email", e);
        } catch (Exception e) {
            throw new RuntimeException("General error processing email", e);
        }
    }
}

