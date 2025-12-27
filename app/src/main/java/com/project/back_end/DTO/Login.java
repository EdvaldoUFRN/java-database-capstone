package com.project.back_end.DTO;

/**
 * Classe DTO para capturar as credenciais de login enviadas pelo frontend.
 */
public class Login {

    // 1. 'email' field:
    // Representa o endereço de e-mail usado para login no sistema.
    private String email;

    // 2. 'password' field:
    // Representa a senha associada ao e-mail para verificação de identidade.
    private String password;

    // 3. Constructor:
    // O Java fornecerá o construtor padrão (sem argumentos) automaticamente,
    // permitindo a inicialização via setters ou reflexão (Jackson/JSON).

    // 4. Getters and Setters:

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}