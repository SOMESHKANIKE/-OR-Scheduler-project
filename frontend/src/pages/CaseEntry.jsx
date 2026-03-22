import { useState } from 'react';
import axios from 'axios';

export default function CaseEntry() {
  const [form, setForm] = useState({ patientName: '', procedureType: 'general', priority: 'elective', surgeonId: 1, patientAge: 45, comorbidities: 'none', complexityLevel: 2, plannedDate: new Date().toISOString().slice(0,10)});
  const [result, setResult] = useState(null);
  const [generating, setGenerating] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    try {
      const res = await axios.post('http://localhost:8080/api/case', form);
      setResult(res.data);
    } catch (err) {
      setResult({ error: err.message });
    }
  };

  const generateCases = async () => {
    setGenerating(true);
    try {
      const res = await axios.post('http://localhost:8080/api/generate-cases');
      setResult({ success: res.data });
      alert('✅ 30 surgery cases generated! Now optimize the schedule for 2026-03-25.');
    } catch (err) {
      setResult({ error: err.message });
    } finally {
      setGenerating(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Quick Generate Section */}
      <div className="bg-gradient-to-r from-green-50 to-emerald-50 p-6 rounded-lg shadow border-l-4 border-green-600">
        <h2 className="text-xl font-bold text-green-900 mb-3">⚡ Quick Start: Auto-Generate 30 Cases</h2>
        <p className="text-green-800 text-sm mb-4">
          Instead of manually adding cases one by one, click below to generate 30 realistic surgery cases instantly.
        </p>
        <button 
          onClick={generateCases}
          disabled={generating}
          className="bg-green-600 hover:bg-green-700 disabled:bg-gray-400 text-white px-6 py-3 rounded-lg font-bold transition"
        >
          {generating ? 'Generating...' : '🚀 Generate 30 Cases'}
        </button>
        <p className="text-green-700 text-xs mt-3">
          <strong>Next:</strong> Click "Optimize Schedule" on the Dashboard, then view the timeline in Schedule View.
        </p>
      </div>

      {/* Manual Case Entry Section */}
      <div className="bg-white p-6 rounded-lg shadow">
        <h2 className="text-xl font-bold mb-4">Or Add Single Case Manually</h2>
        <form onSubmit={submit} className="grid grid-cols-1 gap-3">
          {['patientName','procedureType','priority','surgeonId','patientAge','comorbidities','complexityLevel','plannedDate'].map(field => (
            <div key={field}>
              <label className="block text-sm font-medium text-gray-700">{field}</label>
              <input 
                value={form[field]} 
                onChange={e => setForm({...form, [field]: e.target.value})} 
                className="w-full border border-gray-300 p-2 rounded focus:outline-none focus:ring-2 focus:ring-indigo-500" 
                required
              />
            </div>
          ))}
          <button type="submit" className="bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded font-bold transition">
            ➕ Estimate + Save Case
          </button>
        </form>
      </div>

      {/* Result Display */}
      {result && (
        <div className={`p-4 rounded-lg ${result.error ? 'bg-red-50 border-l-4 border-red-500' : 'bg-blue-50 border-l-4 border-green-500'}`}>
          <pre className="text-xs font-mono">
            {typeof result === 'object' ? JSON.stringify(result, null, 2) : String(result)}
          </pre>
        </div>
      )}
    </div>
  );
}
