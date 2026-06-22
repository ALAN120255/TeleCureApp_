package com.example.telecure.utils

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        return password.length >= 8
    }

    fun isValidPhone(phone: String): Boolean {
        return phone.length >= 10 && phone.all { it.isDigit() || it == '+' || it == ' ' }
    }

    fun isValidName(name: String): Boolean {
        return name.trim().length >= 2
    }

    fun isNotEmpty(value: String): Boolean {
        return value.trim().isNotEmpty()
    }
}
