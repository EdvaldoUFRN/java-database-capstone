/* doctorDashboard.js – Gerenciando Consultas */

// 1. Importe os Módulos Necessários
import { getAllAppointments } from './services/appointmentRecordService.js';
import { createPatientRow } from './components/patientRows.js';

// 2. Inicializar Variáveis Globais
const patientTableBody = document.getElementById("patientTableBody");
let selectedDate = new Date().toISOString().split('T')[0]; // Inicializa com a data de hoje (YYYY-MM-DD)
const token = localStorage.getItem("token"); // Token para autenticação
let patientName = "null"; // Inicializado como string "null" para filtragem de busca

/**
 * 6. Renderização Inicial ao Carregar a Página
 */
document.addEventListener('DOMContentLoaded', () => {
    // Configurar valor inicial do seletor de data na interface
    const datePicker = document.getElementById("datePicker");
    if (datePicker) datePicker.value = selectedDate;

    // Inicializa o conteúdo e carrega consultas
    if (typeof renderContent === "function") renderContent();
    loadAppointments(); //

    // 3. Configurar Funcionalidade da Barra de Busca
    const searchBar = document.getElementById("searchBar");
    if (searchBar) {
        searchBar.addEventListener("input", (e) => {
            const value = e.target.value.trim();
            patientName = value !== "" ? value : "null"; // Atualiza variável global
            loadAppointments(); // Recarrega lista filtrada
        });
    }

    // 4. Vincular Ouvintes de Eventos aos Controles de Filtro
    const todayButton = document.getElementById("todayButton");
    if (todayButton) {
        todayButton.addEventListener("click", () => {
            selectedDate = new Date().toISOString().split('T')[0]; // Redefine para hoje
            if (datePicker) datePicker.value = selectedDate;
            loadAppointments(); //
        });
    }

    if (datePicker) {
        datePicker.addEventListener("change", (e) => {
            selectedDate = e.target.value; // Atualiza com a data selecionada
            loadAppointments(); //
        });
    }
});

/**
 * 5. Definir a Função loadAppointments()
 * Busca e exibe as consultas com base na data e nome selecionados.
 */
async function loadAppointments() {
    try {
        // Busca os dados das consultas usando o serviço
        const appointments = await getAllAppointments(selectedDate, patientName, token);

        // Limpa o conteúdo existente na tabela
        patientTableBody.innerHTML = "";

        // Verifica se existem consultas
        if (!appointments || appointments.length === 0) {
            patientTableBody.innerHTML = `
                <tr>
                    <td colspan="5" class="noPatientRecord">Nenhuma consulta encontrada para esta data.</td>
                </tr>`; // Mensagem de fallback
            return;
        }

        // Itera pelos resultados e cria as linhas da tabela
        appointments.forEach(appointment => {
            // Extrai detalhes do paciente (ajuste conforme a estrutura do seu objeto de retorno)
            const patient = {
                id: appointment.patientId || "N/A",
                name: appointment.patientName || "Desconhecido",
                phone: appointment.phone || "N/A",
                email: appointment.email || "N/A",
                prescription: appointment.prescription || null
            };

            // Usa o componente para criar o elemento <tr>
            const row = createPatientRow(patient, appointment.id);
            patientTableBody.appendChild(row); // Anexa ao corpo da tabela
        });

    } catch (error) {
        console.error("Erro ao carregar consultas:", error);
        patientTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="noPatientRecord" style="color: #A62B1F;">
                    Erro ao carregar consultas. Tente novamente mais tarde.
                </td>
            </tr>`; // Mensagem de erro de fallback
    }
}