package com.upt.lp.perdidosachados.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Envia por SMTP o código de levantamento gerado no depósito.
 */
@Component
public class NotificacaoLocky {

    private final JavaMailSender mailSender;

    /**
     * cria notificacao locky
     *
     * @param mailSender mail sender
     */
    public NotificacaoLocky(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envia a mensagem após a confirmação da transação que guardou o código.
     *
     * @param evento destinatário e código a enviar
     */
    @TransactionalEventListener
    public void enviar(CodigoGerado evento) {
        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setFrom("perdidos-achados@example.test");
        mensagem.setTo(evento.email());
        mensagem.setSubject("Código de levantamento Locky");
        mensagem.setText("O teu código de levantamento é " + evento.codigo() + ".");
        mailSender.send(mensagem);
    }

    /**
     * representa codigo gerado
     *
     * @param email email
     * @param codigo codigo de acesso ao cacifo
     */
    public record CodigoGerado(String email, String codigo) {
    }
}