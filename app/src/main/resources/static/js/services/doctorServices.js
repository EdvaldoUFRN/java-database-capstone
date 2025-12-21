/* doctorServices.js - Gerenciamento de interações da API para Médicos */

// Importar URL Base da API do arquivo de configuração centralizado
import { API_BASE_URL } from "../config/config.js";

// Definir o Endpoint base para ações relacionadas a médicos
const DOCTOR_API = API_BASE_URL + '/doctor';

/**
 * Função: getDoctors
 * Objetivo: Buscar a lista de todos os médicos cadastrados.
 */
export async function getDoctors() {
    try {
        const response = await fetch(DOCTOR_API);
        const data = await response.json();
        // Retorna a lista de médicos ou uma lista vazia se não houver dados
        return data.doctors || [];
    } catch (error) {
        console.error("Erro ao buscar médicos:", error);
        return []; // Retorna lista vazia para evitar quebra no frontend
    }
}

/**
 * Função: deleteDoctor
 * Objetivo: Remover um médico específico usando ID e token de autenticação.
 */
export async function deleteDoctor(id, token) {
    try {
        // Constrói a URL com ID e token conforme os parâmetros de rota
        const response = await fetch(`${DOCTOR_API}/delete/${id}/${token}`, {
            method: 'DELETE'
        });
        const data = await response.json();
        return {
            success: response.ok,
            message: data.message || "Operação finalizada."
        };
    } catch (error) {
        console.error("Erro ao deletar médico:", error);
        return { success: false, message: "Erro de rede ao tentar deletar." };
    }
}

/**
 * Função: saveDoctor
 * Objetivo: Adicionar um novo médico ao sistema via POST.
 */
export async function saveDoctor(doctor, token) {
    try {
        const response = await fetch(`${DOCTOR_API}/save/${token}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(doctor)
        });
        const data = await response.json();
        return {
            success: response.ok,
            message: data.message || "Médico salvo com sucesso."
        };
    } catch (error) {
        console.error("Erro ao salvar médico:", error);
        return { success: false, message: "Falha na comunicação com o servidor." };
    }
}

/**
 * Função: filterDoctors
 * Objetivo: Buscar médicos com base em filtros de nome, horário e especialidade.
 */
export async function filterDoctors(name, time, specialty) {
    try {
        // Garante que valores vazios sejam tratados como strings para a rota
        const searchName = name || "";
        const searchTime = time || "";
        const searchSpecialty = specialty || "";

        const response = await fetch(`${DOCTOR_API}/filter/${searchName}/${searchTime}/${searchSpecialty}`);

        if (response.ok) {
            const data = await response.json();
            return data.doctors || [];
        } else {
            console.error("Erro na resposta do filtro");
            return [];
        }
    } catch (error) {
        console.error("Erro ao filtrar médicos:", error);
        alert("Erro ao realizar a busca. Tente novamente.");
        return [];
    }
}