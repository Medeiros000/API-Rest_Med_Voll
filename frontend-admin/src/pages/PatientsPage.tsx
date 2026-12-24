import { Search, UserRound, UsersRound } from "lucide-react";
import { useMemo, useState } from "react";
import { ErrorState, LoadingState } from "../components/PageFeedback";
import { useClinicData } from "../data/ClinicDataContext";

function maskCpf(cpf: string) {
  return cpf.length === 11
    ? `${cpf.slice(0, 3)}.***.***-${cpf.slice(-2)}`
    : cpf;
}

export default function PatientsPage() {
  const { patients, loading, error, refresh } = useClinicData();
  const [search, setSearch] = useState("");
  const filteredPatients = useMemo(() => {
    const term = search.trim().toLocaleLowerCase("pt-BR");
    if (!term) return patients;
    return patients.filter((patient) =>
      [patient.nome, patient.email, patient.cpf, patient.telefone]
        .join(" ")
        .toLocaleLowerCase("pt-BR")
        .includes(term),
    );
  }, [patients, search]);

  return (
    <div className="page-stack">
      <div className="page-intro-row">
        <div>
          <p className="eyebrow">CUIDADO CENTRADO NA PESSOA</p>
          <h2>Pacientes</h2>
          <p className="welcome-subtitle">Consulte os cadastros e mantenha a continuidade do cuidado.</p>
        </div>
        <div className="record-count">
          <UsersRound size={17} /> {patients.length} registros
        </div>
      </div>

      {error && <ErrorState message={error} onRetry={() => void refresh()} />}
      {loading && patients.length === 0 ? (
        <LoadingState label="Carregando pacientes..." />
      ) : (
        <section className="content-card">
          <div className="table-toolbar">
            <div>
              <h3>Lista de pacientes</h3>
              <p>Informações pessoais são exibidas com identificadores parcialmente protegidos.</p>
            </div>
            <label className="search-field">
              <Search size={17} aria-hidden="true" />
              <input
                type="search"
                placeholder="Buscar paciente..."
                value={search}
                onChange={(event) => setSearch(event.target.value)}
                aria-label="Buscar paciente por nome, e-mail, CPF ou telefone"
              />
            </label>
          </div>
          {filteredPatients.length === 0 ? (
            <div className="empty-state">
              <UserRound size={22} />
              <strong>{patients.length ? "Nenhum resultado" : "Nenhum paciente cadastrado"}</strong>
              <span>{patients.length ? "Tente outro termo de busca." : "Carregue dados de demonstração nas configurações para explorar a interface."}</span>
            </div>
          ) : (
            <div className="table-scroll">
              <table className="data-table">
                <thead>
                  <tr><th>Paciente</th><th>CPF</th><th>Telefone</th><th>Localidade</th><th>Origem</th></tr>
                </thead>
                <tbody>
                  {filteredPatients.map((patient) => (
                    <tr key={patient.id}>
                      <td>
                        <div className="person-cell">
                          <div className="person-avatar">{patient.nome.slice(0, 1)}</div>
                          <div>
                            <div className="cell-primary">{patient.nome}</div>
                            <div className="cell-secondary">{patient.email}</div>
                          </div>
                        </div>
                      </td>
                      <td className="mono-cell">{maskCpf(patient.cpf)}</td>
                      <td>{patient.telefone}</td>
                      <td>{patient.endereco?.cidade}, {patient.endereco?.uf}</td>
                      <td>
                        {patient.demonstracao
                          ? <span className="demo-tag">Demonstração</span>
                          : <span className="origin-tag">Cadastro</span>}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
          <div className="table-bottom-note">
            Exibindo {filteredPatients.length} de {patients.length} pacientes
          </div>
        </section>
      )}
    </div>
  );
}
