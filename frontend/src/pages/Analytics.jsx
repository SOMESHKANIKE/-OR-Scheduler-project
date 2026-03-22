import { useEffect, useState } from 'react';
import axios from 'axios';
import { ResponsiveContainer, BarChart, CartesianGrid, XAxis, YAxis, Tooltip, Bar } from 'recharts';

export default function Analytics() {
  const [data, setData] = useState(null);

  useEffect(() => {
    const date = new Date().toISOString().slice(0, 10);
    axios.get('/api/analytics', { params: { date } }).then(res => {
      setData([{ metric: 'OR Utilization', value: res.data.orUtilizationRate || 0 }, { metric: 'Cases', value: res.data.scheduledCases || 0 }, { metric: 'Minutes', value: res.data.totalSurgeryMinutes || 0 }]);
    }).catch(() => setData([]));
  }, []);

  return (
    <div>
      <h2 className="text-2xl font-bold">Reporting & Analytics Dashboard</h2>
      <div className="mt-4 bg-white p-4 rounded shadow h-96">
        {data && <ResponsiveContainer width="100%" height="100%">
          <BarChart data={data}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="metric" />
            <YAxis />
            <Tooltip />
            <Bar dataKey="value" fill="#6366f1" />
          </BarChart>
        </ResponsiveContainer>}
      </div>
    </div>
  );
}
