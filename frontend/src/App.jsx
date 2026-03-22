import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import CaseEntry from './pages/CaseEntry';
import ScheduleView from './pages/ScheduleView';
import EmergencyPanel from './pages/EmergencyPanel';
import Analytics from './pages/Analytics';

function App() {
  return (
    <BrowserRouter>
      <div className="min-h-screen bg-slate-100">
        <header className="bg-indigo-700 text-white p-4">
          <h1 className="text-lg font-bold">Intelligent OR Scheduling Optimizer</h1>
          <nav className="flex gap-4 mt-2 text-sm">
            <Link to="/" className="hover:underline">Admin Dashboard</Link>
            <Link to="/entry" className="hover:underline">Surgery Entry</Link>
            <Link to="/schedule" className="hover:underline">OR Calendar</Link>
            <Link to="/emergency" className="hover:underline">Emergency</Link>
            <Link to="/analytics" className="hover:underline">Analytics</Link>
          </nav>
        </header>
        <main className="p-6">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/entry" element={<CaseEntry />} />
            <Route path="/schedule" element={<ScheduleView />} />
            <Route path="/emergency" element={<EmergencyPanel />} />
            <Route path="/analytics" element={<Analytics />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}

export default App;
