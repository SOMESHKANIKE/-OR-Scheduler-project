import { useEffect, useState } from 'react';
import axios from 'axios';

export default function ScheduleView() {
  const [schedules, setSchedules] = useState([]);
  const [loading, setLoading] = useState(true);
  const [groupedByOR, setGroupedByOR] = useState({});

  useEffect(() => {
    async function load() {
      try {
        const res = await axios.get('http://localhost:8080/api/schedule');
        setSchedules(res.data);
        
        // Group schedules by OR room
        const grouped = {};
        res.data.forEach(schedule => {
          const orId = schedule.orId || 'Unknown';
          if (!grouped[orId]) {
            grouped[orId] = [];
          }
          grouped[orId].push(schedule);
        });
        
        // Sort by start time
        Object.keys(grouped).forEach(orId => {
          grouped[orId].sort((a, b) => new Date(a.startTime) - new Date(b.startTime));
        });
        
        setGroupedByOR(grouped);
      } catch (error) {
        console.error('Error loading schedule:', error);
      } finally {
        setLoading(false);
      }
    }
    load();
  }, []);

  const formatTime = (dateString) => {
    if (!dateString) return '—';
    return new Date(dateString).toLocaleTimeString('en-US', { 
      hour: '2-digit', 
      minute: '2-digit',
      hour12: false
    });
  };

  const calculateDuration = (startTime, endTime) => {
    if (!startTime || !endTime) return 0;
    const start = new Date(startTime);
    const end = new Date(endTime);
    return Math.round((end - start) / (1000 * 60)); // minutes
  };

  return (
    <div className="p-6 bg-gradient-to-br from-blue-50 to-gray-50 min-h-screen">
      <h2 className="text-3xl font-bold text-gray-800 mb-6">Operating Room Timeline</h2>
      
      {loading ? (
        <div className="text-center py-8">
          <p className="text-gray-600 text-lg">Loading schedule...</p>
        </div>
      ) : schedules.length === 0 ? (
        <div className="bg-yellow-50 border-l-4 border-yellow-400 p-4">
          <p className="text-yellow-800">
            No scheduled surgeries. Run <strong>POST /api/generate-cases</strong> then <strong>POST /api/optimize?date=2026-03-25</strong> to generate a schedule.
          </p>
        </div>
      ) : (
        <div className="space-y-6">
          {Object.keys(groupedByOR).sort().map((orId) => (
            <div key={orId} className="bg-white rounded-lg shadow-md overflow-hidden">
              <div className="bg-blue-600 text-white px-6 py-3 font-bold">
                Operating Room {orId}
              </div>
              
              <div className="divide-y">
                {groupedByOR[orId].length === 0 ? (
                  <div className="px-6 py-4 text-gray-500 italic">
                    No surgeries scheduled
                  </div>
                ) : (
                  groupedByOR[orId].map((schedule, idx) => {
                    const startTime = schedule.startTime;
                    const endTime = schedule.endTime;
                    const duration = calculateDuration(startTime, endTime);
                    
                    return (
                      <div key={schedule.scheduleId || idx} className="px-6 py-4 hover:bg-blue-50 transition">
                        <div className="flex items-start justify-between">
                          <div className="flex-1">
                            <div className="flex items-center gap-3 mb-2">
                              <span className="inline-block bg-green-100 text-green-800 px-3 py-1 rounded-full text-sm font-semibold">
                                Case {schedule.caseId}
                              </span>
                              <span className="text-gray-600 font-mono">
                                {formatTime(startTime)} → {formatTime(endTime)}
                              </span>
                            </div>
                            <p className="text-sm text-gray-600">
                              Duration: <strong>{duration} min</strong>
                            </p>
                            {schedule.assignedStaff && schedule.assignedStaff.length > 0 && (
                              <p className="text-sm text-gray-600 mt-1">
                                Staff: {schedule.assignedStaff.join(', ')}
                              </p>
                            )}
                            {schedule.equipmentAllocated && schedule.equipmentAllocated.length > 0 && (
                              <p className="text-sm text-gray-600 mt-1">
                                Equipment: {schedule.equipmentAllocated.join(', ')}
                              </p>
                            )}
                          </div>
                        </div>
                      </div>
                    );
                  })
                )}
              </div>
            </div>
          ))}
        </div>
      )}
      
      <div className="mt-8 bg-blue-100 border-l-4 border-blue-500 p-4 rounded">
        <p className="text-blue-900 text-sm">
          <strong>💡 Tip:</strong> To generate a full schedule, use the endpoints:<br/>
          1. POST <code className="bg-blue-200 px-2 py-1 rounded">/api/generate-cases</code> (creates 30 surgery cases)<br/>
          2. POST <code className="bg-blue-200 px-2 py-1 rounded">/api/optimize?date=2026-03-25</code> (optimizes schedule)<br/>
          3. Refresh this page to view the timeline
        </p>
      </div>
    </div>
  );
}
