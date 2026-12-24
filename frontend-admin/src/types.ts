export interface ApiPage<T> {
  content: T[];
}

export interface Address {
  logradouro: string;
  bairro: string;
  cep: string;
  numero: string | null;
  complemento: string | null;
  cidade: string;
  uf: string;
}

export interface Doctor {
  id: number;
  nome: string;
  email: string;
  telefone: string;
  crm: string;
  especialidade: string;
  endereco: Address;
  demonstracao: boolean;
}

export interface Patient {
  id: number;
  nome: string;
  telefone: string;
  email: string;
  cpf: string;
  endereco: Address;
  demonstracao: boolean;
}

export type AppointmentStatus =
  | "Agendada"
  | "Realizada"
  | "Cancelada"
  | "Remarcada";

export interface Appointment {
  id: number;
  data: string;
  hora: string;
  andamento: AppointmentStatus;
  nomeMedico: string;
  especialidade: string;
  crm: string;
  uf: string;
  nomePaciente: string;
  tipoPaciente: string;
  observacoes: string;
  demonstracao: boolean;
}

export interface OperationalAppointment {
  id: number;
  data: string;
  hora: string;
  andamento: string;
  medicoId: number;
  nomeMedico: string;
  especialidade: string;
  nomePaciente: string;
  observacoes: string | null;
  prioritario: boolean;
  motivoPrioridade: string | null;
  tipoAtendimento: string;
}

export interface OperationalDashboard {
  data: string;
  consultas: number;
  agendadas: number;
  emAtendimento: number;
  aguardandoRetorno: number;
  concluidas: number;
  canceladas: number;
  prioritarias: number;
  medicosEmTurno: number;
  medicosAtivos: number;
  pacientesAtivos: number;
}

export interface DemoSeedStatus {
  populated: boolean;
  medicos: number;
  pacientes: number;
  consultas: number;
  usuarios: number;
  message: string;
}
