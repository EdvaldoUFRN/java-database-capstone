/* index.js - Manipulação de Login Baseada em Funções */

// Importar Módulos Necessários
import { openModal } from '../components/modals.js';
import { API_BASE_URL } from '../config/config.js';

// Definição dos Endpoints da API
const ADMIN_API = API_BASE_URL + '/admin';
const DOCTOR_API = API_BASE_URL + '/doctor/login';

// Configurar Escutadores de Eventos ao carregar a janela
window.onload = function () {
    const adminBtn = document.getElementById('adminLogin');
    const doctorBtn = document.getElementById('doctorLogin');

    if (adminBtn) {
        adminBtn.addEventListener('click', () => {
            openModal('adminLogin');
        });
    }

    if (doctorBtn) {
        doctorBtn.addEventListener('click', () => {
            openModal('doctorLogin');
        });
    }
};

/**
 * Implementar Manipulador de Login do Admin
 * Torna a função acessível globalmente para ser chamada pelo botão do modal.
 */
window.adminLoginHandler = async function () {
    const usernameInput = document.getElementById('adminUsername');
    const passwordInput = document.getElementById('adminPassword');

    if (!usernameInput || !passwordInput) return;

    const username = usernameInput.value;
    const password = passwordInput.value;

    const admin = { username, password };

    try {
        const response = await fetch(ADMIN_API, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(admin)
        });

        if (response.ok) {
            const data = await response.json();
            localStorage.setItem('token', data.token);
            // Função auxiliar para definir o papel e redirecionar
            selectRole('admin');
        } else {
            alert("Credenciais inválidas!");
        }
    } catch (error) {
        console.error("Erro no login do admin:", error);
        alert("Ocorreu um erro inesperado ao tentar fazer login.");
    }
};

/**
 * Implementar Manipulador de Login do Médico
 */
window.doctorLoginHandler = async function () {
    const emailInput = document.getElementById('doctorEmail');
    const passwordInput = document.getElementById('doctorPassword');

    if (!emailInput || !passwordInput) return;

    const email = emailInput.value;
    const password = passwordInput.value;

    const doctor = { email, password };

    try {
        const response = await fetch(DOCTOR_API, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(doctor)
        });

        if (response.ok) {
            const data = await response.json();
            localStorage.setItem('token', data.token);
            selectRole('doctor');
        } else {
            alert("Credenciais inválidas!");
        }
    } catch (error) {
        console.error("Erro no login do médico:", error);
        alert("Ocorreu um erro inesperado ao tentar fazer login.");
    }
};