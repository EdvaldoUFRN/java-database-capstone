1. Design de Banco de Dados Relacional (MySQL)
O modelo relacional garante a consistência para operações críticas, como o agendamento de consultas e o gerenciamento de perfis de usuários.

Tabelas e Estrutura
SQL

-- Tabela de Médicos: Armazena informações profissionais
CREATE TABLE doctors (
    doctor_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialty VARCHAR(50) NOT NULL,
    crm VARCHAR(20) UNIQUE NOT NULL, -- Identificador único profissional
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20)
);

-- Tabela de Pacientes: Informações de contato e registro básico
CREATE TABLE patients (
    patient_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    dob DATE NOT NULL, -- Data de nascimento para cálculo de idade
    cpf CHAR(11) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20) NOT NULL
);

-- Tabela de Administradores: Controle de acesso ao sistema
CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL, -- Segurança: nunca salvar em texto plano
    last_login DATETIME
);

-- Tabela de Consultas: Relaciona pacientes e médicos (N:M reduzida a 1:N)
CREATE TABLE appointments (
    appointment_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATETIME NOT NULL,
    status ENUM('scheduled', 'completed', 'cancelled') DEFAULT 'scheduled',
    CONSTRAINT fk_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
    CONSTRAINT fk_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE CASCADE
);
2. Design de Coleção de Documentos (MongoDB)
Para as Prescrições, optamos por um modelo NoSQL. O motivo é que as prescrições podem variar drasticamente entre especialidades (ex: uma receita oftalmológica vs. uma psiquiátrica), exigindo uma estrutura de dados aninhada e flexível.

Coleção: prescriptions
Este documento armazena o histórico clínico detalhado de uma consulta, incluindo uma lista de medicamentos e instruções de retorno.

Exemplo de Documento JSON:

JSON

{
  "_id": "64f1a2b3c4d5e6f7a8b9c0d1",
  "appointment_id": 1025, // Referência ao ID do MySQL
  "patient_id": 45,
  "doctor_info": {
    "name": "Dra. Ana Souza",
    "crm": "12345-SP"
  },
  "issue_date": "2023-10-27T14:30:00Z",
  "diagnosis": "Hipertensão Estágio 1",
  "medications": [
    {
      "medicine_name": "Losartana Potássica",
      "dosage": "50mg",
      "frequency": "1 vez ao dia",
      "duration": "Uso contínuo"
    },
    {
      "medicine_name": "Hidroclorotiazida",
      "dosage": "25mg",
      "frequency": "Pela manhã",
      "duration": "30 dias"
    }
  ],
  "observations": "Paciente deve reduzir consumo de sódio e retornar em 3 meses.",
  "vitals_at_time": {
    "blood_pressure": "140/90",
    "weight_kg": 78.5
  }
}
Justificativa do Design
Híbrido (Polyglot Persistence): Usamos MySQL para o que é fixo (quem é o médico, quem é o paciente) para evitar duplicidade de dados. Usamos MongoDB para a parte clínica (prescrições) pois documentos JSON permitem anexar resultados de exames ou listas de medicamentos sem precisar alterar o esquema do banco toda vez.

Segurança: A tabela de admins utiliza password_hash em vez de password para seguir as melhores práticas de OWASP.

Integridade: As chaves estrangeiras (FK) no MySQL garantem que não existam consultas "órfãs" (sem médico ou paciente válido).