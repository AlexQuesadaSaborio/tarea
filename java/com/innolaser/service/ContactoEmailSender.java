package com.innolaser.service;

import com.innolaser.model.ContactoWeb;

public interface ContactoEmailSender {

    void enviarContactoAdmin(ContactoWeb contactoWeb);
}