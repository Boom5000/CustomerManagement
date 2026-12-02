package com.example.customermanagement

data class customer(var id: Int, val name: String, val email: String, val mobile: String) {
    override fun toString(): String {
        return "($id) $name: $email, $mobile"
    }
}