/* header.js */

/**
 * 1. Define a função renderHeader responsável por renderizar o cabeçalho
 * dinamicamente baseado no estado da sessão do usuário.
 */
function renderHeader() {
    // 2. Seleciona a Div do cabeçalho
    const headerDiv = document.getElementById("header");
    if (!headerDiv) return;

    // 3. Verifica se a página atual é a página raiz (Home)
    // Se for "/", limpamos os dados de sessão para garantir um estado limpo.
    if (window.location.pathname.endsWith("/") || window.location.pathname === "/index.html") {
        localStorage.removeItem("userRole");
        localStorage.removeItem("token");
        headerDiv.innerHTML = `
      <header class="header">
        <div class="logo-section">
          <img src="../assets/images/logo/Logo.png" alt="Hospital CMS Logo" class="logo-img">
          <span class="logo-title">Hospital CMS</span>
        </div>
      </header>`;
        return;
    }

    // 4. Recupera o Papel e o Token do LocalStorage
    const role = localStorage.getItem("userRole");
    const token = localStorage.getItem("token");

    // 6. Manipula Expiração de Sessão ou Login Inválido
    // Se houver um papel logado mas não houver token, redirecionamos para o início.
    if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {
        localStorage.removeItem("userRole");
        alert("Sessão expirada ou login inválido. Por favor, faça login novamente.");
        window.location.href = "/";
        return;
    }

    // 5. Inicializa o Conteúdo do Cabeçalho
    let headerContent = `
    <header class="header">
      <div class="logo-section">
        <img src="../assets/images/logo/Logo.png" alt="Hospital CMS Logo" class="logo-img">
        <span class="logo-title">Hospital CMS</span>
      </div>
      <nav class="nav-section">`;

    // 7. Adiciona Conteúdo Específico baseado no Papel do Usuário
    if (role === "admin") {
        headerContent += `
        <button id="addDocBtn" class="adminBtn">Adicionar Médico</button>
        <a href="#" id="logoutBtn" class="nav-link">Logout</a>`;
    } else if (role === "doctor") {
        headerContent += `
        <button class="adminBtn" id="homeBtn">Início</button>
        <a href="#" id="logoutBtn" class="nav-link">Logout</a>`;
    } else if (role === "patient") {
        headerContent += `
        <button id="patientLogin" class="adminBtn">Login</button>
        <button id="patientSignup" class="adminBtn">Inscrever-se</button>`;
    } else if (role === "loggedPatient") {
        headerContent += `
        <button class="adminBtn" onclick="window.location.href='/pages/loggedPatientDashboard.html'">Início</button>
        <button class="adminBtn" onclick="window.location.href='/pages/patientAppointments.html'">Consultas</button>
        <a href="#" id="logoutPatientBtn" class="nav-link">Logout</a>`;
    }

    headerContent += `</nav></header>`;

    // 10. Renderiza o conteúdo no HTML
    headerDiv.innerHTML = headerContent;

    // 11. Anexa os Listeners de Evento
    attachHeaderButtonListeners();
}

/**
 * 13. Anexa Listeners de Evento aos botões criados dinamicamente.
 */
function attachHeaderButtonListeners() {
    const role = localStorage.getItem("userRole");

    // Botão de Logout Comum
    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) logoutBtn.addEventListener("click", logout);

    // Botão de Logout Paciente
    const logoutPatientBtn = document.getElementById("logoutPatientBtn");
    if (logoutPatientBtn) logoutPatientBtn.addEventListener("click", logoutPatient);

    // Botão Adicionar Médico (Admin)
    const addDocBtn = document.getElementById("addDocBtn");
    if (addDocBtn) {
        addDocBtn.addEventListener("click", () => {
            if (typeof openModal === "function") openModal('addDoctor');
        });
    }

    // Botões de Login/Inscrição do Paciente
    const loginBtn = document.getElementById("patientLogin");
    if (loginBtn) {
        loginBtn.addEventListener("click", () => {
            if (typeof openModal === "function") openModal('login');
        });
    }
}

/**
 * 14. Função de Logout Geral
 */
function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("userRole");
    window.location.href = "/";
}

/**
 * 15. Função de Logout Específica do Paciente
 */
function logoutPatient() {
    localStorage.removeItem("token");
    localStorage.setItem("userRole", "patient"); // Retorna ao estado de visitante
    window.location.href = "/pages/patientDashboard.html";
}

// 16. Inicializa a renderização ao carregar o script
document.addEventListener("DOMContentLoaded", renderHeader);