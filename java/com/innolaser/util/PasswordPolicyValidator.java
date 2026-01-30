package com.innolaser.util;

import org.springframework.stereotype.Component;

@Component
public class PasswordPolicyValidator {

    public boolean esVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public boolean esPasswordSegura(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean tieneMayus = false;
        boolean tieneMinus = false;
        boolean tieneNumero = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) tieneMayus = true;
            else if (Character.isLowerCase(c)) tieneMinus = true;
            else if (Character.isDigit(c)) tieneNumero = true;
        }

        return tieneMayus && tieneMinus && tieneNumero;
    }
}