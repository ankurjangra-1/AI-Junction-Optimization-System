import { Navigate, Route, Routes } from "react-router-dom";
import AppShell from "./components/AppShell";
import DashboardPage from "./pages/DashboardPage";
import AnalyticsPage from "./pages/AnalyticsPage";
import EmergencyMonitoringPage from "./pages/EmergencyMonitoringPage";
import PredictionsPage from "./pages/PredictionsPage";

export default function App() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/analytics" element={<AnalyticsPage />} />
        <Route path="/emergency" element={<EmergencyMonitoringPage />} />
        <Route path="/predictions" element={<PredictionsPage />} />
      </Route>
    </Routes>
  );
}
