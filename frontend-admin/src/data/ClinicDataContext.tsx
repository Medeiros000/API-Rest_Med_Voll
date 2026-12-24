import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type PropsWithChildren,
} from "react";
import { ApiError, clinicApi } from "../api";
import type {
  Appointment,
  DemoSeedStatus,
  Doctor,
  Patient,
} from "../types";

interface ClinicDataValue {
  doctors: Doctor[];
  patients: Patient[];
  appointments: Appointment[];
  demoStatus: DemoSeedStatus | null;
  demoAvailable: boolean;
  loading: boolean;
  error: string | null;
  demoError: string | null;
  refresh: () => Promise<void>;
}

const ClinicDataContext = createContext<ClinicDataValue | null>(null);

export function ClinicDataProvider({ children }: PropsWithChildren) {
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [patients, setPatients] = useState<Patient[]>([]);
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [demoStatus, setDemoStatus] = useState<DemoSeedStatus | null>(null);
  const [demoAvailable, setDemoAvailable] = useState(true);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [demoError, setDemoError] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [nextDoctors, nextPatients, nextAppointments] = await Promise.all([
        clinicApi.doctors(),
        clinicApi.patients(),
        clinicApi.appointments(),
      ]);
      setDoctors(nextDoctors);
      setPatients(nextPatients);
      setAppointments(nextAppointments);
    } catch (reason) {
      setError(
        reason instanceof Error
          ? reason.message
          : "Não foi possível carregar os dados clínicos.",
      );
    } finally {
      setLoading(false);
    }

    try {
      setDemoStatus(await clinicApi.demoStatus());
      setDemoAvailable(true);
      setDemoError(null);
    } catch (reason) {
      if (reason instanceof ApiError && reason.status === 404) {
        setDemoAvailable(false);
        setDemoStatus(null);
        setDemoError(null);
      } else {
        setDemoError(
          reason instanceof Error
            ? reason.message
            : "Não foi possível consultar os dados de demonstração.",
        );
      }
    }
  }, []);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  const value = useMemo(
    () => ({
      doctors,
      patients,
      appointments,
      demoStatus,
      demoAvailable,
      loading,
      error,
      demoError,
      refresh,
    }),
    [
      doctors,
      patients,
      appointments,
      demoStatus,
      demoAvailable,
      loading,
      error,
      demoError,
      refresh,
    ],
  );

  return (
    <ClinicDataContext.Provider value={value}>
      {children}
    </ClinicDataContext.Provider>
  );
}

export function useClinicData() {
  const context = useContext(ClinicDataContext);
  if (!context) {
    throw new Error("useClinicData deve ser usado dentro de ClinicDataProvider.");
  }
  return context;
}
