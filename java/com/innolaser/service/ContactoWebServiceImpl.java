package com.innolaser.service;

import com.innolaser.model.ContactoWeb;
import com.innolaser.repository.ContactoWebRepository;
import com.innolaser.util.WhatsAppLinkBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ContactoWebServiceImpl implements ContactoWebService {

    private final ContactoWebRepository contactoWebRepository;
    private final ContactoEmailSender contactoEmailSender;

    @Value("${innolaser.whatsapp.phone}")
    private String whatsappPhone;

    public ContactoWebServiceImpl(ContactoWebRepository contactoWebRepository,
                                  ContactoEmailSender contactoEmailSender) {
        this.contactoWebRepository = contactoWebRepository;
        this.contactoEmailSender = contactoEmailSender;
    }

    @Override
    public String procesarContacto(ContactoWeb contactoWeb) {
        ContactoWeb guardado = contactoWebRepository.save(contactoWeb);
        contactoEmailSender.enviarContactoAdmin(guardado);

        String textoWhatsapp = """
                Hola, soy %s.
                Tipo de consulta: %s
                Teléfono: %s
                Correo: %s

                Mensaje: %s
                """.formatted(
                guardado.getNombre(),
                guardado.getTipoConsulta(),
                guardado.getTelefono(),
                guardado.getCorreo(),
                guardado.getMensaje()
        );

        return WhatsAppLinkBuilder.build(whatsappPhone, textoWhatsapp);
    }
}