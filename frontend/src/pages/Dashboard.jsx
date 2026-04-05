import { useEffect, useState } from 'react';
import axios from 'axios';

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [optimizing, setOptimizing] = useState(false);

  const date = '2026-03-25';

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = () => {
    axios.get(`http://localhost:8080/api/analytics`, { params: { date } })
      .then(res => setStats(res.data))
      .catch(err => {
        console.error('Error fetching stats:', err);
        setStats(null);
      });
  };

  const optimizeSchedule = async () => {
    setOptimizing(true);
    try {
      await axios.post(`http://localhost:8080/api/optimize`, null, { params: { date } });
      alert('✅ Schedule optimized! Check the Schedule View for the timeline.');
      fetchStats();
    } catch (err) {
      alert('❌ Optimization failed: ' + err.message);
    } finally {
      setOptimizing(false);
    }
  };

  return (
    <div className="space-y-6">
      <h2 className="text-3xl font-bold text-gray-800">Hospital OR Scheduler Dashboard</h2>

      {/* Workflow Instructions */}
      <div className="bg-blue-50 border-l-4 border-blue-500 p-4 rounded-lg">
        <h3 className="font-bold text-blue-900 mb-2">📋 Workflow:</h3>
        <ol className="text-sm text-blue-800 space-y-1">
          <li><strong>1. Case Entry:</strong> Click "Generate 30 Cases" to create test surgery cases</li>
          <li><strong>2. Optimize:</strong> Click "Optimize Schedule" below to run the OptiPlanner solver</li>
          <li><strong>3. View:</strong> Go to "Schedule View" to see the professional timeline</li>
          <li><strong>4. Analytics:</strong> Return here to see updated utilization metrics</li>
        </ol>
      </div>

      {/* Key Metrics */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="p-6 bg-white rounded-lg shadow-md border-t-4 border-green-500">
          <div className="text-sm text-gray-600 font-semibold">OR Utilization Rate</div>
          <div className="text-3xl font-bold text-green-600 mt-2">
            {stats ? (stats.orUtilizationRate || 0).toFixed(1) + '%' : '—'}
          </div>
          <p className="text-xs text-gray-500 mt-2">Target: 75-85%</p>
        </div>

        <div className="p-6 bg-white rounded-lg shadow-md border-t-4 border-blue-500">
          <div className="text-sm text-gray-600 font-semibold">Cases Scheduled</div>
          <div className="text-3xl font-bold text-blue-600 mt-2">
            {stats ? (stats.scheduledCases || 0) : '—'}
          </div>
          <p className="text-xs text-gray-500 mt-2">For {date}</p>
        </div>

        <div className="p-6 bg-white rounded-lg shadow-md border-t-4 border-purple-500">
          <div className="text-sm text-gray-600 font-semibold">Total OR Minutes</div>
          <div className="text-3xl font-bold text-purple-600 mt-2">
            {stats ? (stats.totalSurgeryMinutes || 0).toFixed(0) : '—'}
          </div>
          <p className="text-xs text-gray-500 mt-2">Cumulative</p>
        </div>
      </div>

      {/* Optimize Button */}
      <div className="bg-gradient-to-r from-indigo-50 to-purple-50 p-6 rounded-lg shadow-md">
        <h3 className="font-bold text-lg text-gray-800 mb-4">Schedule Optimization Engine</h3>
        <button
          onClick={optimizeSchedule}
          disabled={optimizing}
          className="bg-indigo-600 hover:bg-indigo-700 disabled:bg-gray-400 text-white font-bold px-8 py-3 rounded-lg transition"
        >
          {optimizing ? '⏳ Optimizing...' : '⚙️ Optimize Schedule for ' + date}
        </button>
        <p className="text-sm text-gray-700 mt-3">
          This runs the OptiPlanner solver to schedule all cases optimally:
        </p>
        <ul className="text-xs text-gray-600 mt-2 space-y-1 ml-4">
          <li>✓ Assign cases to operating rooms</li>
          <li>✓ Schedule surgeons (no double-booking)</li>
          <li>✓ Minimize OR idle time</li>
          <li>✓ Maximize utilization</li>
        </ul>
      </div>

      {/* Emergency Allocation */}
      <div className="bg-red-50 border-l-4 border-red-500 p-6 rounded-lg shadow-md">
        <h3 className="font-bold text-lg text-red-800 mb-4">🚨 Emergency Case Allocation</h3>
        <p className="text-red-700 mb-4">
          For urgent cases that need immediate scheduling. This will reschedule existing cases if needed.
        </p>
        <a
          href="/emergency"
          className="bg-red-600 hover:bg-red-700 text-white font-bold px-6 py-3 rounded-lg transition inline-block"
        >
          Allocate Emergency Case
        </a>
      </div>

      {/* Raw Metrics */}
      <div className="bg-slate-100 p-4 rounded-lg">
        <h3 className="font-bold text-sm text-gray-800 mb-2">Raw Analytics Data</h3>
        <pre className="text-xs overflow-auto max-h-40">
          {stats ? JSON.stringify(stats, null, 2) : 'No data yet'}
        </pre>
      </div>
    </div>
  );
}
