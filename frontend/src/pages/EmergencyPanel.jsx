import { useState } from 'react';
import axios from 'axios';

export default function EmergencyPanel() {
  const [caseData, setCaseData] = useState({ patientName: 'Emergency Patient', procedureType: 'general', priority: 'emergency', surgeonId: 1, patientAge: 65, comorbidities: 'diabetes', complexityLevel: 5, plannedDate: new Date().toISOString().slice(0,10)});
  const [result, setResult] = useState(null);

  const submit = async e => {
    e.preventDefault();
    const res = await axios.post('/api/emergency', caseData);
    setResult(res.data);
  };

  return (
    <div className="bg-white p-6 rounded shadow">
      <h2 className="text-xl font-semibold mb-4">Emergency Case Panel</h2>
      <button onClick={submit} className="bg-red-600 text-white px-4 py-2 rounded">Insert Emergency Case + Reschedule</button>
      {result && <pre className="mt-4 bg-slate-100 p-2 rounded">{JSON.stringify(result, null, 2)}</pre>}
    </div>
  );
}
