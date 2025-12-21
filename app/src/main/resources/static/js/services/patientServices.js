/* patientServices.js - Gerenciamento de interações da API para Pacientes */

import { API_BASE_URL } from "../config/config.js";

// Endpoint Base para solicitações relacionadas ao paciente
const PATIENT_API = API_BASE_URL + '/patient';

/**
 * Função: patientSignup
 * Objetivo: Cadastrar um novo paciente no banco de dados.
 */
export async function patientSignup(data) {
    try {
        // Envia os detalhes do paciente como JSON via POST
        const response = await fetch(`${PATIENT_API}`, {
            method: "POST",
            headers: {
                "Content-type": "application/json"
            },
            body: JSON.stringify(data)
        });

        const result = await response.json();

        // Se a resposta não for positiva, lança um erro com a mensagem do servidor
        if (!response.ok) {
            throw new Error(result.message);
        }

        // Retorna objeto estruturado com sucesso e mensagem
        return { success: response.ok, message: result.message };
    }
    catch (error) {
        console.error("Error :: patientSignup :: ", error);
        return { success: false, message: error.message };
    }
}

/**
 * Função: patientLogin
 * Objetivo: Autenticar o paciente e permitir acesso ao sistema.
 */
export async function patientLogin(data) {
    // Retorna a promessa do fetch para que o frontend lide com o token
    return await fetch(`${PATIENT_API}/login`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(data)
    });
}

/**
 * Função: getPatientData
 * Objetivo: Buscar dados do paciente logado (nome, id) usando o token.
 */
export async function getPatientData(token) {
    try {
        const response = await fetch(`${PATIENT_API}/${token}`);
        const data = await response.json();

        // Retorna o objeto do paciente se a requisição for bem-sucedida
        if (response.ok) return data.patient;
        return null;
    } catch (error) {
        console.error("Error fetching patient details:", error);
        return null;
    }
}

/**
 * Função: getPatientAppointments
 * Objetivo: Buscar consultas. Funciona para painéis de médico e paciente de forma dinâmica.
 */
export async function getPatientAppointments(id, token, user) {
    try {
        // Constrói a URL dinâmica baseada em quem solicita (patient ou doctor)
        const response = await fetch(`${PATIENT_API}/${id}/${user}/${token}`);
        const data = await response.json();

        if (response.ok) {
            return data.appointments;
        }
        return null;
    }
    catch (error) {
        console.error("Error fetching patient appointments:", error);
        return null;
    }
}

/**
 * Função: filterAppointments
 * Objetivo: Filtrar consultas por condição (pendente/concluída) e nome.
 */
export async function filterAppointments(condition, name, token) {
    try {
        const response = await fetch(`${PATIENT_API}/filter/${condition}/${name}/${token}`, {
            method: "GET",
            headers: {
                "Content-Type": "application/json",
            },
        });

        if (response.ok) {
            const data = await response.json();
            return data; // Retorna a lista filtrada
        } else {
            console.error("Failed to fetch appointments:", response.statusText);
            return { appointments: [] };
        }
    } catch (error) {
        console.error("Error in filterAppointments:", error);
        alert("Algo deu errado ao filtrar as consultas!");
        return { appointments: [] };
    }
}