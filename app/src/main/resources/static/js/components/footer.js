/* footer.js */

/**
 * Define a função reutilizável para renderizar o conteúdo do rodapé na página.
 */
function renderFooter() {
    // Localiza o elemento DOM <div> com id="footer" onde o conteúdo será injetado.
    const footer = document.getElementById("footer");

    // Verifica se o contêiner existe na página antes de tentar injetar o HTML.
    if (footer) {
        // Substitui o conteúdo do contêiner por uma string de modelo HTML.
        footer.innerHTML = `
            <footer class="footer">
                <div class="footer-container">
                    <div class="footer-logo">
                        <img src="../assets/images/logo/Logo.png" alt="Hospital CMS Logo">
                        <p>© Copyright 2025. All Rights Reserved by Hospital CMS.</p>
                    </div>

                    <div class="footer-links">
                        <div class="footer-column">
                            <h4>Company</h4>
                            <a href="#">About</a>
                            <a href="#">Careers</a>
                            <a href="#">Press</a>
                        </div>

                        <div class="footer-column">
                            <h4>Support</h4>
                            <a href="#">Account</a>
                            <a href="#">Help Center</a>
                            <a href="#">Contact Us</a>
                        </div>

                        <div class="footer-column">
                            <h4>Legals</h4>
                            <a href="#">Terms & Conditions</a>
                            <a href="#">Privacy Policy</a>
                            <a href="#">Licensing</a>
                        </div>
                    </div>
                </div>
            </footer>
        `;
    }
}

/**
 * Chama a função renderFooter no final do arquivo para que ela seja executada
 * assim que o script for carregado pelo navegador.
 */
renderFooter();