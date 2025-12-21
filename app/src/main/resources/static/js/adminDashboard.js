/* adminDashboard.js - Gerenciando Médicos */

// 1. Importe os Módulos Necessários
import { openModal, closeModal } from './components/modals.js';
import { getDoctors, filterDoctors, saveDoctor } from './services/doctorServices.js';
import { createDoctorCard } from './components/doctorCard.js';

/**
 * Carregar Cartões de Médicos ao Carregar a Página
 */
document.addEventListener('DOMContentLoaded', () => {
    // Vinculação de Evento para o botão de adicionar
    const addDocBtn = document.getElementById('addDocBtn');
    if (addDocBtn) {
        addDocBtn.addEventListener('click', () => {
            openModal('addDoctor');
        });
    }

    // Ouvintes para busca e filtros
    const searchBar = document.getElementById("searchBar");
    const filterTime = document.getElementById("filterTime");
    const filterSpecialty = document.getElementById("filterSpecialty");

    if (searchBar) searchBar.addEventListener("input", filterDoctorsOnChange);
    if (filterTime) filterTime.addEventListener("change", filterDoctorsOnChange);
    if (filterSpecialty) filterSpecialty.addEventListener("change", filterDoctorsOnChange);

    // Carga inicial
    loadDoctorCards();
});

/**
 * loadDoctorCards(): Busca todos os médicos e os exibe no dashboard.
 */
async function loadDoctorCards() {
    try {
        const doctors = await getDoctors(); // Busca do backend
        renderDoctorCards(doctors);
    } catch (error) {
        console.error("Erro ao carregar médicos:", error);
    }
}

/**
 * filterDoctorsOnChange(): Coleta os valores atuais e filtra os resultados.
 */
async function filterDoctorsOnChange() {
    const name = document.getElementById("searchBar").value;
    const time = document.getElementById("filterTime").value;
    const specialty = document.getElementById("filterSpecialty").value;

    try {
        // Busca resultados filtrados
        const doctors = await filterDoctors(name, time, specialty);

        const contentDiv = document.getElementById("content");
        if (doctors.length === 0) {
            contentDiv.innerHTML = "<p class='no-results'>Nenhum médico encontrado com os filtros aplicados.</p>";
        } else {
            renderDoctorCards(doctors);
        }
    } catch (error) {
        alert("Erro ao filtrar médicos");
    }
}

/**
 * renderDoctorCards(doctors): Função utilitária para renderizar os cartões.
 */
function renderDoctorCards(doctors) {
    const contentDiv = document.getElementById("content");
    contentDiv.innerHTML = ""; // Limpa o conteúdo existente

    doctors.forEach(doctor => {
        const card = createDoctorCard(doctor); // Injeta usando o componente
        contentDiv.appendChild(card);
    });
}

/**
 * adminAddDoctor(): Coleta dados do formulário modal e salva o médico.
 * Esta função deve ser chamada pelo botão "Salvar" dentro do modal 'addDoctor'.
 */
window.adminAddDoctor = async function() {
    const token = localStorage.getItem("token");
    if (!token) {
        alert("Sessão expirada. Faça login novamente.");
        window.location.href = "/";
        return;
    }

    // Coleta dados dos inputs
    const doctor = {
        name: document.getElementById('docName').value,
        specialization: document.getElementById('docSpecialty').value,
        email: document.getElementById('docEmail').value,
        password: document.getElementById('docPassword').value,
        phone: document.getElementById('docPhone').value,
        availability: Array.from(document.querySelectorAll('input[name="availability"]:checked'))
            .map(cb => cb.value) // Coleta checkboxes
    };

    try {
        const result = await saveDoctor(doctor, token); // Envia solicitação POST

        if (result.success) {
            alert("Médico adicionado com sucesso!");
            closeModal();
            loadDoctorCards(); // Atualiza a lista sem recarregar a página
        } else {
            alert("Erro: " + result.message);
        }
    } catch (error) {
        console.error("Falha ao salvar médico:", error);
        alert("Erro ao tentar salvar o médico.");
    }
};