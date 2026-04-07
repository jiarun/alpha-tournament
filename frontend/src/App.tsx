import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { AuthProvider, useAuth } from "./hooks/useAuth";
import AdminLayout from "./components/admin/AdminLayout";
import LoginPage from "./pages/admin/LoginPage";
import TournamentsPage from "./pages/admin/TournamentsPage";
import PlayersPage from "./pages/admin/PlayersPage";
import RegistrationsPage from "./pages/admin/RegistrationsPage";
import GroupsPage from "./pages/admin/GroupsPage";
import SchedulingPage from "./pages/admin/SchedulingPage";
import ScoringPage from "./pages/admin/ScoringPage";
import KnockoutPage from "./pages/admin/KnockoutPage";
import PublicStandingsPage from "./pages/public/StandingsPage";
import PublicSchedulePage from "./pages/public/SchedulePage";

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { token } = useAuth();
  return token ? <>{children}</> : <Navigate to="/login" replace />;
}

function AppRoutes() {
  const { token } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={token ? <Navigate to="/admin" replace /> : <LoginPage />} />
      <Route path="/standings" element={<PublicStandingsPage />} />
      <Route path="/schedule" element={<PublicSchedulePage />} />
      <Route path="/admin" element={<ProtectedRoute><AdminLayout /></ProtectedRoute>}>
        <Route index element={<TournamentsPage />} />
        <Route path="players" element={<PlayersPage />} />
        <Route path="registrations" element={<RegistrationsPage />} />
        <Route path="groups" element={<GroupsPage />} />
        <Route path="scheduling" element={<SchedulingPage />} />
        <Route path="scoring" element={<ScoringPage />} />
        <Route path="knockout" element={<KnockoutPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}
