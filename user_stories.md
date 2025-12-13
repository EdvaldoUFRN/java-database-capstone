# User Story Template

**Title:**
_As a [user role], I want [feature/goal], so that [reason]._

**Acceptance Criteria:**
1. [Criteria 1]
2. [Criteria 2]
3. [Criteria 3]

**Priority:** [High/Medium/Low]
**Story Points:** [Estimated Effort in Points]
**Notes:**
- [Additional information or edge cases]

Exercício 2: User Stories do Administrador (Admin)
1 - Como um Admin, eu quero fazer login no portal com nome de usuário e senha, para que eu possa gerenciar a plataforma com segurança.
    Critérios de Aceitação
1. O sistema deve validar o nome de usuário e a senha.
2. O Admin deve ser redirecionado para o painel de gerenciamento após o login bem-sucedido.
3. Uma mensagem de erro apropriada deve ser exibida para credenciais inválidas.

2 - Como um Admin, eu quero fazer logout do portal, para que eu possa proteger o acesso ao sistema.
    Critérios de Aceitação
1. O Admin deve ser desconectado da sessão ao clicar no botão "Logout".
2. O Admin deve ser redirecionado para a tela de login.
3. O acesso a todas as páginas de gerenciamento deve ser bloqueado após o logout.

3 - Como um Admin, eu quero adicionar novos doutores ao portal, para que eu possa aumentar a equipe de profissionais disponíveis.
    Critérios de Aceitação
1. Deve haver um formulário para inserir os detalhes do doutor (nome, e-mail, especialização, etc.).
2. O sistema deve criar um perfil de doutor válido após o envio do formulário.
3. Uma notificação de sucesso deve aparecer após a criação do perfil.

4 - Como um Admin, eu quero excluir o perfil de um doutor do portal, para que eu possa remover usuários inativos ou incorretos.
    Critérios de Aceitação
1. Deve haver uma opção de exclusão visível apenas para o Admin.
2. Um prompt de confirmação deve aparecer antes da exclusão.
3. O perfil do doutor e seus dados associados devem ser removidos permanentemente do sistema.

5 - Como um Admin, eu quero executar uma stored procedure para obter o número de agendamentos por mês, para que eu possa rastrear estatísticas de uso e identificar tendências.
    Critérios de Aceitação
1. O Admin deve conseguir acessar a interface de comando ou ferramenta de relatórios.
2. A stored procedure deve retornar o número total de agendamentos para cada mês do período selecionado.
3. Os dados retornados devem ser precisos e prontos para análise.

Exercício 3: User Stories do Paciente (Patient)

1 - Como um Paciente (não logado), eu quero visualizar uma lista de doutores, para que eu possa explorar as opções antes de me registrar.
    Critérios de Aceitação
1. A lista de doutores deve estar acessível na página inicial ou em uma página dedicada sem exigir login.
2. Cada item da lista deve exibir o nome e a especialização do doutor.
3. O usuário deve ser solicitado a fazer login ou se inscrever se tentar realizar uma ação restrita (como agendar).

2 - Como um Paciente, eu quero me inscrever usando meu e-mail e senha, para que eu possa reservar agendamentos.
    Critérios de Aceitação
1. Deve haver um formulário de inscrição para novos usuários.
2. O sistema deve validar que o e-mail não está em uso e que a senha atende aos requisitos de segurança.
3. O Paciente deve ser logado automaticamente ou redirecionado para a página de login após o registro bem-sucedido.

3 - Como um Paciente, eu quero fazer login no portal, para que eu possa gerenciar minhas reservas.
    Critérios de Aceitação
1. O Paciente deve conseguir entrar no portal com e-mail/usuário e senha.
2. O login bem-sucedido deve levar à área de gerenciamento do paciente.

4 - Como um Paciente, eu quero fazer logout do portal, para que eu possa proteger minha conta.
    Critérios de Aceitação
1. O Paciente deve ser desconectado ao clicar em "Sair".
2. A próxima página exibida deve ser a tela de login ou a página inicial (pública).

5 - Como um Paciente, eu quero agendar um consulta de uma hora, para que eu possa consultar um doutor.
    Critérios de Aceitação
1. Deve haver um fluxo de agendamento que permita selecionar o doutor, data e um horário de uma hora.
2. O sistema deve confirmar o agendamento e enviar uma notificação ao paciente.
3. O horário agendado deve ser marcado como indisponível no calendário do doutor.

6 - Como um Paciente, eu quero visualizar meus próximos agendamentos, para que eu possa me preparar adequadamente.
    Critérios de Aceitação
1. Deve haver uma seção ou painel que exiba claramente uma lista de todos os agendamentos futuros.
2. Cada agendamento deve mostrar a data, hora, nome do doutor e especialização.

Exercício 4: User Stories do Doutor (Doctor)

1 - Como um Doutor, eu quero fazer login no portal, para que eu possa gerenciar meus agendamentos.
    Critérios de Aceitação
1. O Doutor deve ter uma tela de login dedicada ou o sistema deve reconhecer seu papel após a autenticação.
2. O login deve levar ao painel de controle do doutor.

2 - Como um Doutor, eu quero fazer logout do portal, para que eu possa proteger meus dados.
    Critérios de Aceitação
1. O Doutor deve ser desconectado e os dados da sessão apagados após o logout.
2. O acesso às páginas restritas deve ser negado.

3 - Como um Doutor, eu quero visualizar meu calendário de agendamentos, para que eu possa me manter organizado.
    Critérios de Aceitação
1. Deve haver uma visualização de calendário que mostre todos os agendamentos confirmados (diária, semanal ou mensal).
2. Os agendamentos devem ser exibidos com o nome do paciente e o horário.

4 - Como um Doutor, eu quero marcar minha indisponibilidade, para que eu possa informar os pacientes apenas sobre os horários disponíveis.
    Critérios de Aceitação
1. Deve haver uma interface para bloquear blocos de tempo no calendário (ex: férias, reuniões).
2. Os pacientes não devem ser capazes de agendar consultas nos horários marcados como indisponíveis.

5 - Como um Doutor, eu quero atualizar meu perfil com especialização e informações de contato, para que os pacientes tenham informações atualizadas.
    Critérios de Aceitação
1. Deve haver uma seção de "Configurações de Perfil" onde eu possa editar as informações.
2. As alterações salvas devem ser imediatamente refletidas na minha página de perfil visível para os pacientes.

6 - Como um Doutor, eu quero visualizar os detalhes do paciente para os próximos agendamentos, para que eu possa estar preparado.
    Critérios de Aceitação
1. Ao clicar em um agendamento, deve ser exibido o nome completo do paciente e qualquer nota relevante que ele possa ter fornecido.
2. A visualização deve estar acessível antes do horário da consulta.