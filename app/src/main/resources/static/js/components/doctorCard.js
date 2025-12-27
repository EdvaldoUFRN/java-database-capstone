/* doctorCard.js */

// Importação de funções de serviço que serão implementadas nos próximos laboratórios
import { deleteDoctor } from "../services/doctorServices.js";
import { getPatientData } from "../services/patientServices.js";


/**
 * Cria e retorna um elemento DOM para um cartão individual de médico.
 * @param {Object} doctor - Objeto contendo os dados do médico.
 */
export function createDoctorCard(doctor, onBookClick) {
    // 1. Cria o contêiner principal do cartão
    const card = document.createElement("div");
    card.classList.add("doctor-card");

    // 2. Busca o Papel do Usuário no localStorage
    const role = localStorage.getItem("userRole");

    // 3. Cria a Seção de Informações do Médico
    const infoDiv = document.createElement("div");
    infoDiv.classList.add("doctor-info");

    const name = document.createElement("h3");
    name.textContent = doctor.name;

    const specialization = document.createElement("p");
    specialization.innerHTML = `<strong>Especialidade:</strong> ${doctor.specialization}`;

    const email = document.createElement("p");
    email.innerHTML = `<strong>Email:</strong> ${doctor.email}`;

    const availability = document.createElement("p");
    // Une o array de horários com uma vírgula para exibição
    const times = doctor.availableTimes ? doctor.availableTimes.join(", ") : "Nenhum horário disponível";
    availability.innerHTML = `<strong>Disponibilidade:</strong> ${times}`;
    // Anexa as informações ao contêiner de info
    infoDiv.appendChild(name);
    infoDiv.appendChild(specialization);
    infoDiv.appendChild(email);
    infoDiv.appendChild(availability);

    // 4. Criar Contêiner de Botões de Ação
    const actionsDiv = document.createElement("div");
    actionsDiv.classList.add("card-actions");

    // 5. Adicionar Botões Condicionalmente com Base no Papel

    // --- AÇÕES DO ADMINISTRADOR ---
    if (role === "admin") {
        const removeBtn = document.createElement("button");
        removeBtn.textContent = "Delete";
        removeBtn.classList.add("delete-btn");

        removeBtn.addEventListener("click", async () => {
            if (confirm(`Deseja realmente excluir o(a) Dr(a). ${doctor.name}?`)) {
                const token = localStorage.getItem("token");
                try {
                    const success = await deleteDoctor(doctor.id, token);
                    if (success) {
                        card.remove(); // Remove o cartão do DOM em caso de sucesso
                        alert("Médico excluído com sucesso.");
                    }
                } catch (error) {
                    console.error("Erro ao excluir médico:", error);
                }
            }
        });
        actionsDiv.appendChild(removeBtn);
    }

    // --- AÇÕES DO PACIENTE (NÃO LOGADO) ---
    else if (role === "patient") {
        const bookNow = document.createElement("button");
        bookNow.textContent = "Book Now";
        bookNow.addEventListener("click", () => {
            alert("Patient needs to login first."); // Alerta que login é necessário
        });
        actionsDiv.appendChild(bookNow);
    }

    // --- AÇÕES DO PACIENTE CONECTADO ---
    else if (role === "loggedPatient") {
        const bookNow = document.createElement("button");
        bookNow.textContent = "Book Seu cu no DoctorCard";
        bookNow.addEventListener("click", async (e) => {
            const token = localStorage.getItem("token");
            if (!token) {
                alert("Sessão expirada. Por favor, faça login novamente.");
                window.location.href = "/";
                return;
            }
            try {
                // Busca os dados do paciente antes de abrir o agendamento
                const patientData = await getPatientData(token);
                // Função que será importada do módulo de agendamento (Ex: patientDashboard.js)
                if (typeof onBookClick === "function") {
                    onBookClick(e, doctor, patientData);
                } else {
                    console.error("Função onBookClick não encontrada.");
                }
            } catch (error) {
                console.error("Erro ao buscar dados do paciente:", error);
            }
        });
        actionsDiv.appendChild(bookNow);
    }

    // 6. Montagem Final e Retorno
    card.appendChild(infoDiv);
    card.appendChild(actionsDiv);

    return card;
}
