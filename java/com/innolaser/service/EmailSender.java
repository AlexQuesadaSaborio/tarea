package com.innolaser.service;

public interface EmailSender {

    void enviarRecuperacionPassword(String correoDestino, String nombre, String tokenPlano);
}