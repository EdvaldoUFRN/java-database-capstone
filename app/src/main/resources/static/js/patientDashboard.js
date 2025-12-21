/* patientDashboard.js – Visualizando & Filtrando Médicos */

// Importe os Módulos Necessários
import { createDoctorCard } from './components/doctorCard.js';
import { openModal } from './components/modals.js';
import { getDoctors, filterDoctors } from './services/doctorServices.js';
import { patientSignup, patientLogin } from './services/patientServices.js';

// Centraliza todos os ouvintes de eventos e carregamento inicial
document.addEventListener("DOMContentLoaded", () => {
    // Carregar Cartões de Médicos inicialmente
    loadDoctorCards();

    // Vincular Gatilhos de Modal para Login e Cadastro
    const signupBtn = document.getElementById("patientSignup");
    if (signupBtn) signupBtn.addEventListener("click", () => openModal("patientSignup"));

    const loginBtn = document.getElementById("patientLogin");
    if (loginBtn) loginBtn.addEventListener("click", () => openModal("patientLogin"));

    // Lógica de Busca e Filtro
    const searchBar = document.getElementById("searchBar");
    const filterTime = document.getElementById("filterTime");
    const filterSpecialty = document.getElementById("filterSpecialty");

    if (searchBar) searchBar.addEventListener("input", filterDoctorsOnChange);
    if (filterTime) filterTime.addEventListener("change", filterDoctorsOnChange);
    if (filterSpecialty) filterSpecialty.addEventListener("change", filterDoctorsOnChange);
});

/**
 * Função: loadDoctorCards
 * Busca todos os médicos e os renderiza na tela.
 */
async function loadDoctorCards() {
    try {
        const doctors = await getDoctors();
        renderDoctorCards(doctors);
    } catch (error) {
        console.error("Failed to load doctors:", error);
    }
}

/**
 * Função: filterDoctorsOnChange
 * Coleta valores dos filtros e atualiza a lista de médicos.
 */
async function filterDoctorsOnChange() {
    const searchBarValue = document.getElementById("searchBar").value.trim();
    const filterTime = document.getElementById("filterTime").value;
    const filterSpecialty = document.getElementById("filterSpecialty").value;

    const name = searchBarValue.length > 0 ? searchBarValue : null;
    const time = filterTime.length > 0 ? filterTime : null;
    const specialty = filterSpecialty.length > 0 ? filterSpecialty : null;

    try {
        const response = await filterDoctors(name, time, specialty);
        // O backend geralmente retorna { doctors: [...] }
        const doctors = response.doctors || response;
        renderDoctorCards(doctors);
    } catch (error) {
        console.error("Failed to filter doctors:", error);
        alert("❌ Ocorreu um erro ao filtrar os médicos.");
    }
}

/**
 * Utilitário de Renderização
 * Limpa o container e adiciona os novos cartões.
 */
function renderDoctorCards(doctors) {
    const contentDiv = document.getElementById("content");
    contentDiv.innerHTML = "";

    if (doctors && doctors.length > 0) {
        doctors.forEach(doctor => {
            const card = createDoctorCard(doctor);
            contentDiv.appendChild(card);
        });
    } else {
        contentDiv.innerHTML = "<p>Nenhum médico encontrado com os filtros aplicados.</p>";
    }
}

/**
 * Gerenciar Cadastro de Pacientes
 */
window.signupPatient = async function () {
    try {
        const data = {
            name: document.getElementById("name").value,
            email: document.getElementById("email").value,
            password: document.getElementById("password").value,
            phone: document.getElementById("phone").value,
            address: document.getElementById("address").value
        };

        const { success, message } = await patientSignup(data);
        if (success) {
            alert(message);
            document.getElementById("modal").style.display = "none";
            window.location.reload();
        } else {
            alert(message);
        }
    } catch (error) {
        console.error("Signup failed:", error);
        alert("❌ Erro ao realizar cadastro.");
    }
};

/**
 * Gerenciar Login do Paciente
 */
window.loginPatient = async function () {
    try {
        const data = {
            email: document.getElementById("email").value,
            password: document.getElementById("password").value
        };

        const response = await patientLogin(data);

        if (response.ok) {
            const result = await response.json();
            // Define o papel como 'loggedPatient' para o header/navegação
            if (typeof selectRole === 'function') selectRole('loggedPatient');

            localStorage.setItem('token', result.token);
            window.location.href = '/pages/loggedPatientDashboard.html';
        } else {
            alert('❌ Credenciais inválidas!');
        }
    } catch (error) {
        console.error("Login failed:", error);
        alert("❌ Erro ao tentar logar.");
    }
};