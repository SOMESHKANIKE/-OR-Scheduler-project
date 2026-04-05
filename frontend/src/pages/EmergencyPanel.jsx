import { useState } from 'react';
import axios from 'axios';

export default function EmergencyPanel() {
  const [form, setForm] = useState({
    patientName: '',
    procedureType: 'cardiac',
    priority: 'emergency',
    surgeonId: 1,
    patientAge: 60,
    comorbidities: 'hypertension',
    complexityLevel: 4,
    plannedDate: new Date().toISOString().slice(0, 10)
  });
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await axios.post('/api/emergency', form);
      setResult(res.data);
    } catch (err) {
      setResult({ error: err.message });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white p-6 rounded shadow max-w-2xl mx-auto">
      <h2 className="text-xl font-semibold mb-4">Emergency Case Allocation</h2>
      <form onSubmit={submit} className="grid grid-cols-1 gap-4">
        <div>
          <label className="block text-sm font-medium">Patient Name</label>
          <input
            type="text"
            value={form.patientName}
            onChange={(e) => setForm({ ...form, patientName: e.target.value })}
            className="w-full border p-2 rounded"
            required
          />
        </div>
        <div>
          <label className="block text-sm font-medium">Procedure Type</label>
          <select
            value={form.procedureType}
            onChange={(e) => setForm({ ...form, procedureType: e.target.value })}
            className="w-full border p-2 rounded"
          >
            <option value="cardiac">Cardiac</option>
            <option value="neuro">Neuro</option>
            <option value="ortho">Ortho</option>
            <option value="general">General</option>
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium">Surgeon ID</label>
          <input
            type="number"
            value={form.surgeonId}
            onChange={(e) => setForm({ ...form, surgeonId: parseInt(e.target.value) })}
            className="w-full border p-2 rounded"
            min="1"
            max="12"
            required
          />
        </div>
        <div>
          <label className="block text-sm font-medium">Patient Age</label>
          <input
            type="number"
            value={form.patientAge}
            onChange={(e) => setForm({ ...form, patientAge: parseInt(e.target.value) })}
            className="w-full border p-2 rounded"
            min="1"
            required
          />
        </div>
        <div>
          <label className="block text-sm font-medium">Comorbidities</label>
          <input
            type="text"
            value={form.comorbidities}
            onChange={(e) => setForm({ ...form, comorbidities: e.target.value })}
            className="w-full border p-2 rounded"
          />
        </div>
        <div>
          <label className="block text-sm font-medium">Complexity Level (1-5)</label>
          <input
            type="number"
            value={form.complexityLevel}
            onChange={(e) => setForm({ ...form, complexityLevel: parseInt(e.target.value) })}
            className="w-full border p-2 rounded"
            min="1"
            max="5"
            required
          />
        </div>
        <div>
          <label className="block text-sm font-medium">Planned Date</label>
          <input
            type="date"
            value={form.plannedDate}
            onChange={(e) => setForm({ ...form, plannedDate: e.target.value })}
            className="w-full border p-2 rounded"
            required
          />
        </div>
        <button
          type="submit"
          disabled={loading}
          className="bg-red-600 text-white px-4 py-2 rounded disabled:opacity-50"
        >
          {loading ? 'Allocating...' : 'Allocate Emergency Case'}
        </button>
      </form>
      {result && (
        <div className="mt-4 p-4 bg-gray-100 rounded">
          <h3 className="font-semibold">Allocation Result:</h3>
          <pre className="text-sm">{JSON.stringify(result, null, 2)}</pre>
        </div>
      )}
    </div>
  );
}

